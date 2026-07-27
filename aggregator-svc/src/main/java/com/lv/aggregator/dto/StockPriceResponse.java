package com.lv.aggregator.dto;

import com.lv.aggregator.domain.Ticker;

public record StockPriceResponse(Ticker ticker,
                                 Integer price) {
}
