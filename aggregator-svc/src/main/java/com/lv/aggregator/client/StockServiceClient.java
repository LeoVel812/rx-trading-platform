package com.lv.aggregator.client;

import com.lv.aggregator.domain.Ticker;
import com.lv.aggregator.dto.PriceUpdate;
import com.lv.aggregator.dto.StockPriceResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.Objects;

public class StockServiceClient {
    private static final Logger log = LoggerFactory.getLogger(StockServiceClient.class);
    private final WebClient webClient;
    private Flux<PriceUpdate> priceUpdatesFlux;

    public StockServiceClient(WebClient webClient) {
        this.webClient = webClient;
    }

    public Mono<StockPriceResponse> getStockPrice(Ticker ticker) {
        return this.webClient.get()
                .uri("/stock/{ticker}", ticker)
                .retrieve()
                .bodyToMono(StockPriceResponse.class);
    }

    //Created only once
    public Flux<PriceUpdate> priceUpdatesStream() {
        if (Objects.isNull(priceUpdatesFlux)) this.priceUpdatesFlux = getPriceUpdates();
        return this.priceUpdatesFlux;
    }

    //Hot publisher, created only once
    private Flux<PriceUpdate> getPriceUpdates() {
        return this.webClient.get()
                .uri("/stock/price-stream")
                .accept(MediaType.APPLICATION_NDJSON)
                .retrieve()
                .bodyToFlux(PriceUpdate.class)
                .retryWhen(retry())
                .cache(1); //hot publisher history
    }

    private Retry retry() {
        return Retry.fixedDelay(100, Duration.ofSeconds(1))
                .doBeforeRetry(retrySignal ->
                        log.error("Stock service price stream call failed, retrying: {}", retrySignal.failure().getMessage()));
    }
}
