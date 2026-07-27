package com.lv.aggregator.client;

import com.lv.aggregator.dto.CustomerInformation;
import com.lv.aggregator.dto.StockTradeRequest;
import com.lv.aggregator.dto.StockTradeResponse;
import com.lv.aggregator.exceptions.ApplicationExceptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ProblemDetail;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.Objects;

public class CustomerServiceClient {
    private static final Logger log = LoggerFactory.getLogger(CustomerServiceClient.class);
    private final WebClient webClient;

    public CustomerServiceClient(WebClient webClient) {
        this.webClient = webClient;
    }

    public Mono<CustomerInformation> getCustomerInformation(Integer customerId) {
        return this.webClient.get()
                .uri("/rx/customers/{customerId}", customerId)
                .retrieve()
                .bodyToMono(CustomerInformation.class)
                .onErrorResume(WebClientResponseException.NotFound.class,
                        ex -> ApplicationExceptions.customerNotFound(customerId));
    }

    public Mono<StockTradeResponse> trade(Integer customerId, StockTradeRequest stockTradeRequest) {
        return this.webClient.post()
                .uri("/rx/customers/{customerId}/trade", customerId)
                .bodyValue(stockTradeRequest)
                .retrieve()
                .bodyToMono(StockTradeResponse.class)
                .onErrorResume(WebClientResponseException.NotFound.class,
                        ex -> ApplicationExceptions.customerNotFound(customerId))
                .onErrorResume(WebClientResponseException.BadRequest.class,
                        this::handleCustomerBadRequestException);
    }

    private <T> Mono<T> handleCustomerBadRequestException(WebClientResponseException.BadRequest exception) {
        ProblemDetail problemDetail = exception.getResponseBodyAs(ProblemDetail.class);
        String exceptionMessage = Objects.nonNull(problemDetail) ? problemDetail.getDetail() : exception.getMessage();
        log.error("customer-svc exception problem-detail: {}", problemDetail);
        return ApplicationExceptions.invalidTradeRequest(exceptionMessage);
    }
}
