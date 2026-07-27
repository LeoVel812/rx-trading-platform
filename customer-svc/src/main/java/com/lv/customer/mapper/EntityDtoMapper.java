package com.lv.customer.mapper;

import com.lv.customer.domain.Ticker;
import com.lv.customer.dto.CustomerInformation;
import com.lv.customer.dto.Holding;
import com.lv.customer.dto.StockTradeRequest;
import com.lv.customer.dto.StockTradeResponse;
import com.lv.customer.entity.Customer;
import com.lv.customer.entity.PortfolioItem;

import java.util.List;

public class EntityDtoMapper {
    private EntityDtoMapper() {
    }

    public static CustomerInformation toCustomerInformationDto(Customer customer, List<PortfolioItem> portfolioItems) {
        List<Holding> holdings = portfolioItems.stream()
                .map(portfolioItem ->
                        new Holding(portfolioItem.getTicker(), portfolioItem.getQuantity()))
                .toList();

        return new CustomerInformation(
                customer.getId(),
                customer.getName(),
                customer.getBalance(),
                holdings
        );
    }

    public static PortfolioItem toPortfolioItemEntity(Integer customerId, Ticker ticker) {
        PortfolioItem portfolioItemEntity = new PortfolioItem();
        portfolioItemEntity.setCustomerId(customerId);
        portfolioItemEntity.setTicker(ticker);
        portfolioItemEntity.setQuantity(0);
        return portfolioItemEntity;
    }

    public static StockTradeResponse toStockTradeResponseDto(StockTradeRequest stockTradeRequest, Integer customerId, Integer balance) {
        return new StockTradeResponse(
                customerId,
                stockTradeRequest.ticker(),
                stockTradeRequest.price(),
                stockTradeRequest.quantity(),
                stockTradeRequest.action(),
                stockTradeRequest.totalPrice(),
                balance
        );
    }

}
