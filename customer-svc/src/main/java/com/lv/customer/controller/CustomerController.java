package com.lv.customer.controller;

import com.lv.customer.dto.CustomerInformation;
import com.lv.customer.dto.StockTradeRequest;
import com.lv.customer.dto.StockTradeResponse;
import com.lv.customer.service.CustomerService;
import com.lv.customer.service.TradeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/rx/customers")
public class CustomerController {
    private final CustomerService customerService;
    private final TradeService tradeService;

    public CustomerController(CustomerService customerService, TradeService tradeService) {
        this.customerService = customerService;
        this.tradeService = tradeService;
    }

    @GetMapping("/{customerId}")
    public Mono<CustomerInformation> getcustomerInformation(@PathVariable Integer customerId) {
        return this.customerService.getCustomerInformation(customerId);
    }

    @PostMapping("/{customerId}/trade")
    public Mono<StockTradeResponse> trade(@PathVariable Integer customerId,
                                          @RequestBody Mono<StockTradeRequest> stockTradeRequestMono) {
        return stockTradeRequestMono.flatMap(stockTradeRequest ->
                this.tradeService.trade(customerId, stockTradeRequest));
    }
}
