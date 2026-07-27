package com.lv.aggregator.test;

import com.lv.aggregator.dto.PriceUpdate;
import org.junit.jupiter.api.Test;
import org.mockserver.model.HttpRequest;
import org.mockserver.model.HttpResponse;
import org.mockserver.model.MediaType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StockPriceStreamTest extends AbstractIntegrationTest {
    private static final Logger log = LoggerFactory.getLogger(StockPriceStreamTest.class);

    @Test
    void testCustomerInformation() {
        // mock stock-stream (external-service):
        String responseBodyCustomerService = this.resourcesToString("stock-svc/stock-price-stream-200.jsonl");
        this.mockServerClient
                //check StockServiceClient -> external jar service or docker svc
                .when(HttpRequest.request("/stock/price-stream"))
                .respond(
                        HttpResponse.response(responseBodyCustomerService)
                                .withStatusCode(200)
                                .withContentType(MediaType.parse("application/x-ndjson"))
                );

        // check streaming response on aggregator-service
        this.webTestClient.get()
                .uri("/rx/stock/price-stream")
                .accept(org.springframework.http.MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().is2xxSuccessful()
                .returnResult(PriceUpdate.class)
                .getResponseBody()
                .doOnNext(priceUpdate -> log.info("priceUpdate: {}", priceUpdate))
                .as(StepVerifier::create)
                .assertNext(priceUpdate -> assertEquals(52, priceUpdate.price()))
                .assertNext(priceUpdate -> assertEquals(53, priceUpdate.price()))
                .assertNext(priceUpdate -> assertEquals(54, priceUpdate.price()))
                .assertNext(priceUpdate -> assertEquals(50, priceUpdate.price()))
                .assertNext(priceUpdate -> assertEquals(51, priceUpdate.price()))
                .expectComplete()
                .verify();
    }

}