package com.lv.aggregator.dto;

import com.lv.aggregator.domain.Ticker;
import com.lv.aggregator.domain.TradeAction;

public record TradeRequest(Ticker ticker,
                           TradeAction action,
                           Integer quantity) {
}
