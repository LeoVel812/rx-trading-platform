package com.lv.customer.dto;

import com.lv.customer.domain.Ticker;

public record Holding(Ticker ticker,
                      Integer quantity) {
}
