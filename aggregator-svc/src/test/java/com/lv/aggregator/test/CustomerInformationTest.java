package com.lv.aggregator.test;

import org.junit.jupiter.api.Test;
import org.mockserver.model.HttpRequest;
import org.mockserver.model.HttpResponse;
import org.mockserver.model.MediaType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.Objects;

class CustomerInformationTest extends AbstractIntegrationTest {
    private static final Logger log = LoggerFactory.getLogger(CustomerInformationTest.class);

    @Test
    void testCustomerInformation() {
        // mock customer service (external service)
        mockExternalServiceCustomerInformation("customer-svc/customer-information-200.json", 200);

        // make request to this service's controller
        getCustomerInformation(HttpStatus.OK, 1)
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.name").isEqualTo("LeonV")
                .jsonPath("$.balance").isEqualTo(10_000)
                .jsonPath("$.holdings").isNotEmpty()
                .jsonPath("$.holdings[0].ticker").isEqualTo("GOOGLE")
                .jsonPath("$.holdings[0].quantity").isEqualTo(7)
                .jsonPath("$.holdings[1].ticker").isEqualTo("AMAZON")
                .jsonPath("$.holdings[1].quantity").isEqualTo(3);
    }

    @Test
    void testCustomerInformationNotFound() {
        // mock customer service (external service)
        mockExternalServiceCustomerInformation("customer-svc/customer-information-404.json", 404);

        // make request to this service's controller
        getCustomerInformation(HttpStatus.NOT_FOUND, 2)
                .jsonPath("$.detail").isEqualTo("Customer [id=2] not found")
                .jsonPath("$.instance").isEqualTo("/rx/customers-portfolio/2")
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.title").isEqualTo("Customer Not Found")
                .jsonPath("$.type").isEqualTo("http://leovel.mx/problems/customer-not-found");
    }

    private void mockExternalServiceCustomerInformation(String relativePath, int statusCode) {
//        String responseBodyCustomerService = """
//                {
//                "name":"LeonV"
//                }
//                """;
        String responseBodyCustomerService = this.resourcesToString(relativePath);
        this.mockServerClient
                //check endpoint of (customer-svc module)
                .when(HttpRequest.request("/rx/customers/1"))
                .respond(
                        HttpResponse.response(responseBodyCustomerService)
                                .withStatusCode(statusCode)
                                .withContentType(MediaType.APPLICATION_JSON)
                );
    }

    private WebTestClient.BodyContentSpec getCustomerInformation(HttpStatus httpStatus, int customerId) {
        return this.webTestClient.get()
                .uri("/rx/customers-portfolio/" + customerId)
                .exchange()
                .expectStatus().isEqualTo(httpStatus)
                .expectBody()
                .consumeWith(response ->
                        log.info("{}", new String(Objects.requireNonNull(response.getResponseBody()))));
    }
}