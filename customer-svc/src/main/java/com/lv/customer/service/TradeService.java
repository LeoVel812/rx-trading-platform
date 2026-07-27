package com.lv.customer.service;

import com.lv.customer.dto.StockTradeRequest;
import com.lv.customer.dto.StockTradeResponse;
import com.lv.customer.entity.Customer;
import com.lv.customer.entity.PortfolioItem;
import com.lv.customer.exceptions.ApplicationExceptions;
import com.lv.customer.mapper.EntityDtoMapper;
import com.lv.customer.repository.CustomerRepository;
import com.lv.customer.repository.PortfolioItemRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class TradeService {
    private final CustomerRepository customerRepository;
    private final PortfolioItemRepository portfolioItemRepository;

    public TradeService(CustomerRepository customerRepository, PortfolioItemRepository portfolioItemRepository) {
        this.customerRepository = customerRepository;
        this.portfolioItemRepository = portfolioItemRepository;
    }

    public Mono<StockTradeResponse> trade(Integer customerId, StockTradeRequest stockTradeRequest) {
        return switch (stockTradeRequest.action()) {
            case BUY -> this.buyStock(customerId, stockTradeRequest);
            case SELL -> this.sellStock(customerId, stockTradeRequest);
        };
    }

    private Mono<StockTradeResponse> buyStock(Integer customerId, StockTradeRequest stockTradeRequest) {
        Mono<Customer> customerMono = this.customerRepository.findById(customerId)
                .switchIfEmpty(ApplicationExceptions.customerNotFound(customerId))
                .filter(foundCustomer -> foundCustomer.getBalance() >= stockTradeRequest.totalPrice())
                .switchIfEmpty(ApplicationExceptions.insufficientBalance(customerId));

        Mono<PortfolioItem> portfolioItemMono = this.portfolioItemRepository.findByCustomerIdAndTicker(customerId, stockTradeRequest.ticker())
                .defaultIfEmpty(EntityDtoMapper.toPortfolioItemEntity(customerId, stockTradeRequest.ticker()));

        return customerMono.zipWhen(customer -> portfolioItemMono)
                .flatMap(t -> this.executeBuy(t.getT1(), t.getT2(), stockTradeRequest));
    }

    private Mono<StockTradeResponse> executeBuy(Customer customer, PortfolioItem portfolioItem, StockTradeRequest stockTradeRequest) {
        customer.setBalance(customer.getBalance() - stockTradeRequest.totalPrice());
        portfolioItem.setQuantity(portfolioItem.getQuantity() + stockTradeRequest.quantity());

        return saveAndBuildStockTradeResponse(customer, portfolioItem, stockTradeRequest);
    }

    private Mono<StockTradeResponse> sellStock(Integer customerId, StockTradeRequest stockTradeRequest) {
        Mono<Customer> customerMono = this.customerRepository.findById(customerId)
                .switchIfEmpty(ApplicationExceptions.customerNotFound(customerId));

        Mono<PortfolioItem> portfolioItemMono = this.portfolioItemRepository.findByCustomerIdAndTicker(customerId, stockTradeRequest.ticker())
                .filter(portfolioItem -> portfolioItem.getQuantity() >= stockTradeRequest.quantity())
                .switchIfEmpty(ApplicationExceptions.insufficientShares(customerId));

        return customerMono.zipWhen(customer -> portfolioItemMono)
                .flatMap(t -> this.executeSell(t.getT1(), t.getT2(), stockTradeRequest));

    }

    private Mono<StockTradeResponse> executeSell(Customer customer, PortfolioItem portfolioItem, StockTradeRequest stockTradeRequest) {
        customer.setBalance(customer.getBalance() + stockTradeRequest.totalPrice());
        portfolioItem.setQuantity(portfolioItem.getQuantity() - stockTradeRequest.quantity());

        return saveAndBuildStockTradeResponse(customer, portfolioItem, stockTradeRequest);
    }

    private Mono<StockTradeResponse> saveAndBuildStockTradeResponse(Customer customer, PortfolioItem portfolioItem, StockTradeRequest stockTradeRequest) {
        StockTradeResponse stockTradeResponseDto = EntityDtoMapper.toStockTradeResponseDto(stockTradeRequest, customer.getId(), customer.getBalance());

        return Mono.zip(this.customerRepository.save(customer), this.portfolioItemRepository.save(portfolioItem))
                .thenReturn(stockTradeResponseDto);
    }
}
