package com.lv.aggregator.test;

import com.lv.aggregator.domain.Ticker;
import com.lv.aggregator.domain.TradeAction;
import com.lv.aggregator.dto.TradeRequest;
import org.junit.jupiter.api.Test;
import org.mockserver.model.HttpRequest;
import org.mockserver.model.HttpResponse;
import org.mockserver.model.MediaType;
import org.mockserver.model.RegexBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.Objects;

class CustomerTradeTest extends AbstractIntegrationTest {
    private static final Logger log = LoggerFactory.getLogger(CustomerTradeTest.class);

    @Test
    void tradeSuccess() {
        // Arrange
        //mock stock-price, then customer-trade:
        mockCustomerTrade("customer-svc/customer-trade-200.json", 200);

        //Validate:
        TradeRequest tradeRequest = new TradeRequest(Ticker.GOOGLE, TradeAction.BUY, 2);
        postTrade(tradeRequest, HttpStatus.OK)
                .jsonPath("$.price").isEqualTo(140)
                .jsonPath("$.quantity").isEqualTo(2)
                .jsonPath("$.balance").isEqualTo(9720);
    }

    @Test
    void tradeFailure() {
        // Arrange
        //mock stock-price, then customer-trade:
        mockCustomerTrade("customer-svc/customer-trade-400.json", 400);

        //Validate:
        TradeRequest tradeRequest = new TradeRequest(Ticker.GOOGLE, TradeAction.BUY, 2);
        postTrade(tradeRequest, HttpStatus.BAD_REQUEST)
                //.detail is the only field that is extracted from the  exception thrown by customer-svc, other fields are managed by this aggregator
                .jsonPath("$.detail").isEqualTo("Customer [id=1] does not have enough balance to fulfill the transaction");
    }


    @Test
    void inputValidation() {
        // Input validations performed by aggregator-svc:
        TradeRequest missingTicker = new TradeRequest(null, TradeAction.BUY, 2);
        postTrade(missingTicker, HttpStatus.BAD_REQUEST)
                .jsonPath("$.detail").isEqualTo("Ticker is required")
                .jsonPath("$.title").isEqualTo("Invalid Trade Request")
                .jsonPath("$.status").isEqualTo(400);

        TradeRequest missingTradeAction = new TradeRequest(Ticker.GOOGLE, null, 2);
        postTrade(missingTradeAction, HttpStatus.BAD_REQUEST)
                .jsonPath("$.detail").isEqualTo("Trade action is required")
                .jsonPath("$.title").isEqualTo("Invalid Trade Request")
                .jsonPath("$.status").isEqualTo(400);

        TradeRequest invalidQuantity = new TradeRequest(Ticker.GOOGLE, TradeAction.BUY, 0);
        postTrade(invalidQuantity, HttpStatus.BAD_REQUEST)
                .jsonPath("$.detail").isEqualTo("Quantity should be > 0")
                .jsonPath("$.title").isEqualTo("Invalid Trade Request")
                .jsonPath("$.status").isEqualTo(400);


    }

    private void mockCustomerTrade(String relativePath, int statusCode) {
        String stockPriceResponseBody = this.resourcesToString("stock-svc/stock-price-200.json");
        // mock stock-service price response, jar service or docker service
        this.mockServerClient
                //check endpoint on StockServiceClient (jar or docker svc)
                .when(HttpRequest.request("/stock/GOOGLE"))
                .respond(
                        HttpResponse.response(stockPriceResponseBody)
                                .withStatusCode(200)
                                .withContentType(MediaType.APPLICATION_JSON)
                );

        // When stock-service(jar or docker svc) responds,
        // then customer(customer-svc module) service will respond like:
        String customerTradeResponseBody = this.resourcesToString(relativePath);
        this.mockServerClient
                .when(
                        // check endpoint on CustomerServiceClient (customer-svc module)
                        HttpRequest.request("/rx/customers/1/trade")
                                .withMethod("POST")
                                // in the body at least there is a "price":140
                                .withBody(RegexBody.regex(".*\"price\":140.*"))
                )
                .respond(
                        HttpResponse.response(customerTradeResponseBody)
                                .withStatusCode(statusCode)
                                .withContentType(MediaType.APPLICATION_JSON)
                );

    }

    private WebTestClient.BodyContentSpec postTrade(TradeRequest tradeRequest, HttpStatus httpStatus) {
        return this.webTestClient.post()
                .uri("/rx/customers-portfolio/1/trade")
                .bodyValue(tradeRequest)
                .exchange()
                .expectStatus().isEqualTo(httpStatus)
                .expectBody()
                .consumeWith(response ->
                        log.info("{}", new String(Objects.requireNonNull(response.getResponseBody()))));
    }
}