package com.lv.aggregator.controller;

import com.lv.aggregator.dto.CustomerInformation;
import com.lv.aggregator.dto.StockTradeResponse;
import com.lv.aggregator.dto.TradeRequest;
import com.lv.aggregator.service.CustomerPortfolioService;
import com.lv.aggregator.validator.RequestValidator;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/rx/customers-portfolio")
public class CustomerPortfolioController {
    private final CustomerPortfolioService customerPortfolioService;

    public CustomerPortfolioController(CustomerPortfolioService customerPortfolioService) {
        this.customerPortfolioService = customerPortfolioService;
    }

    @GetMapping("/{customerId}")
    public Mono<CustomerInformation> getCustomerInformation(@PathVariable Integer customerId) {
        return this.customerPortfolioService.getCustomerInformation(customerId);
    }

    @PostMapping("/{customerId}/trade")
    public Mono<StockTradeResponse> trade(@PathVariable Integer customerId, @RequestBody Mono<TradeRequest> tradeRequestMono) {
        return tradeRequestMono.transform(RequestValidator.validate())
                .flatMap(tradeRequest -> this.customerPortfolioService.trade(customerId, tradeRequest));
    }
}
