package com.lv.customer.dto;

import com.lv.customer.domain.Ticker;
import com.lv.customer.domain.TradeAction;

public record StockTradeRequest(Ticker ticker,
                                Integer price,
                                Integer quantity,
                                TradeAction action) {
    public Integer totalPrice() {
        return price * quantity;
    }
}
