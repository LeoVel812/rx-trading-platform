package com.lv.aggregator.service;

import com.lv.aggregator.client.CustomerServiceClient;
import com.lv.aggregator.client.StockServiceClient;
import com.lv.aggregator.dto.*;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class CustomerPortfolioService {
    private final CustomerServiceClient customerServiceClient;
    private final StockServiceClient stockServiceClient;

    public CustomerPortfolioService(CustomerServiceClient customerServiceClient, StockServiceClient stockServiceClient) {
        this.customerServiceClient = customerServiceClient;
        this.stockServiceClient = stockServiceClient;
    }

    public Mono<CustomerInformation> getCustomerInformation(Integer customerId) {
        return this.customerServiceClient.getCustomerInformation(customerId);
    }

    public Mono<StockTradeResponse> trade(Integer customerId, TradeRequest tradeRequest) {
        return this.stockServiceClient.getStockPrice(tradeRequest.ticker())
                .map(StockPriceResponse::price)
                .map(price -> this.toStockTradeRequest(tradeRequest, price))
                .flatMap(stockTradeRequest ->
                        this.customerServiceClient.trade(customerId, stockTradeRequest));
    }

    private StockTradeRequest toStockTradeRequest(TradeRequest tradeRequest, Integer price) {
        return new StockTradeRequest(
                tradeRequest.ticker(),
                price,
                tradeRequest.quantity(),
                tradeRequest.action()
        );
    }
}
