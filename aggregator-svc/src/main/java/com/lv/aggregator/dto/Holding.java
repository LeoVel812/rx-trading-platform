package com.lv.aggregator.dto;


import com.lv.aggregator.domain.Ticker;

public record Holding(Ticker ticker,
                      Integer quantity) {
}
