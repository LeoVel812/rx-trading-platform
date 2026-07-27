package com.lv.customer.test;

import com.lv.customer.domain.Ticker;
import com.lv.customer.domain.TradeAction;
import com.lv.customer.dto.StockTradeRequest;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.Objects;

@SpringBootTest
@AutoConfigureWebTestClient
class CustomerServiceApplicationTests {
    private static final Logger log = LoggerFactory.getLogger(CustomerServiceApplicationTests.class);
    @Autowired
    private WebTestClient webTestClient;

    @Test
    void customerInformation() {
        getCustomer(1, HttpStatus.OK)
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.name").isEqualTo("LeonV")
                .jsonPath("$.balance").isEqualTo(10_000)
                .jsonPath("$.holdings").isEmpty();
    }

    @Test
    void stockTradeRequest() {
        // Customer2 buys  2 holdings
        StockTradeRequest buyRequest1 = new StockTradeRequest(Ticker.AMAZON, 100, 7, TradeAction.BUY);
        trade(2, buyRequest1, HttpStatus.OK)
                .jsonPath("$.balance").isEqualTo(9_300)
                .jsonPath("$.totalPrice").isEqualTo(700);
        StockTradeRequest buyRequest2 = new StockTradeRequest(Ticker.GOOGLE, 200, 3, TradeAction.BUY);
        trade(2, buyRequest2, HttpStatus.OK)
                .jsonPath("$.balance").isEqualTo(8700)
                .jsonPath("$.totalPrice").isEqualTo(600);

        // Validate customer2 has 2 holdings and final balance
        getCustomer(2, HttpStatus.OK)
                .jsonPath("$.id").isEqualTo(2)
                .jsonPath("$.name").isEqualTo("Pepe")
                .jsonPath("$.balance").isEqualTo(8700)
                .jsonPath("$.holdings").isNotEmpty()
                .jsonPath("$.holdings.length()").isEqualTo(2)
                .jsonPath("$.holdings[0].ticker").isEqualTo("AMAZON")
                .jsonPath("$.holdings[0].quantity").isEqualTo(7)
                .jsonPath("$.holdings[1].ticker").isEqualTo("GOOGLE")
                .jsonPath("$.holdings[1].quantity").isEqualTo(3);

        // sell holdings
        StockTradeRequest sellRequest1 = new StockTradeRequest(Ticker.GOOGLE, 150, 2, TradeAction.SELL);
        trade(2, sellRequest1, HttpStatus.OK)
                .jsonPath("$.customerId").isEqualTo(2)
                .jsonPath("$.ticker").isEqualTo("GOOGLE")
                .jsonPath("$.price").isEqualTo(150)
                .jsonPath("$.quantity").isEqualTo(2)
                .jsonPath("$.balance").isEqualTo(9_000)
                .jsonPath("$.totalPrice").isEqualTo(300);
        StockTradeRequest sellRequest2 = new StockTradeRequest(Ticker.AMAZON, 225, 5, TradeAction.SELL);
        trade(2, sellRequest2, HttpStatus.OK)
                .jsonPath("$.customerId").isEqualTo(2)
                .jsonPath("$.ticker").isEqualTo("AMAZON")
                .jsonPath("$.price").isEqualTo(225)
                .jsonPath("$.quantity").isEqualTo(5)
                .jsonPath("$.balance").isEqualTo(10_125)
                .jsonPath("$.totalPrice").isEqualTo(1125);

        // Validate customer2 has 2 holdings and final balance
        getCustomer(2, HttpStatus.OK)
                .jsonPath("$.id").isEqualTo(2)
                .jsonPath("$.name").isEqualTo("Pepe")
                .jsonPath("$.balance").isEqualTo(10125)
                .jsonPath("$.holdings").isNotEmpty()
                .jsonPath("$.holdings.length()").isEqualTo(2)
                .jsonPath("$.holdings[0].ticker").isEqualTo("AMAZON")
                .jsonPath("$.holdings[0].quantity").isEqualTo(2)
                .jsonPath("$.holdings[1].ticker").isEqualTo("GOOGLE")
                .jsonPath("$.holdings[1].quantity").isEqualTo(1);
    }

    @Test
    void customerNotFound() {
        // When getting customer, or when trading(buying or selling shares), a user will always be searched
        int customerId = 100;
        getCustomer(customerId, HttpStatus.NOT_FOUND)
                .jsonPath("$.detail").isEqualTo("Customer [id=100] not found")
                .jsonPath("title").isEqualTo("Customer Not Found")
                .jsonPath("status").isEqualTo("404");

        StockTradeRequest sellRequest1 = new StockTradeRequest(Ticker.GOOGLE, 150, 2, TradeAction.SELL);
        trade(customerId, sellRequest1, HttpStatus.NOT_FOUND)
                .jsonPath("$.detail").isEqualTo("Customer [id=100] not found")
                .jsonPath("title").isEqualTo("Customer Not Found")
                .jsonPath("status").isEqualTo("404");
    }

    @Test
    void insufficientBalance() {
        // When trying to buy shares, and buyer doesn't have enough balance:
        StockTradeRequest buyRequest1 = new StockTradeRequest(Ticker.AMAZON, 1000, 11, TradeAction.BUY);
        trade(2, buyRequest1, HttpStatus.BAD_REQUEST)
                .jsonPath("$.detail").isEqualTo("Customer [id=2] does not have enough balance to fulfill the transaction")
                .jsonPath("title").isEqualTo("Insufficient Balance")
                .jsonPath("status").isEqualTo("400");
    }

    @Test
    void insufficientShares() {
        //When trying to sell shares, and seller doesn't have enough
        StockTradeRequest sellRequest1 = new StockTradeRequest(Ticker.GOOGLE, 150, 1, TradeAction.SELL);
        trade(2, sellRequest1, HttpStatus.BAD_REQUEST)
                .jsonPath("$.detail").isEqualTo("Customer [id=2] does not have enough shares to fulfill the transaction")
                .jsonPath("title").isEqualTo("Insufficient Shares")
                .jsonPath("status").isEqualTo("400");
    }

    private WebTestClient.BodyContentSpec getCustomer(int customerId, HttpStatus expectedStatus) {
        return this.webTestClient.get()
                .uri("/rx/customers/{customerId}", customerId)
                .exchange()
                .expectStatus().isEqualTo(expectedStatus)
                .expectBody()
                .consumeWith(response ->
                        log.info("response: {}", new String(Objects.requireNonNull(response.getResponseBody()))));
    }

    private WebTestClient.BodyContentSpec trade(int customerId, StockTradeRequest stockTradeRequest, HttpStatus expectedStatus) {
        return this.webTestClient.post()
                .uri("/rx/customers/{customerId}/trade", customerId)
                .bodyValue(stockTradeRequest)
                .exchange()
                .expectStatus().isEqualTo(expectedStatus)
                .expectBody()
                .consumeWith(response ->
                        log.info("response: {}", new String(Objects.requireNonNull(response.getResponseBody()))));
    }
}
