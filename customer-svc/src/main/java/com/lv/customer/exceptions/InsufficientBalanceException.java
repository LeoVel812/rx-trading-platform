package com.lv.customer.exceptions;

public class InsufficientBalanceException extends RuntimeException {
    private static final String MESSAGE = "Customer [id=%d] does not have enough balance to fulfill the transaction";

    public InsufficientBalanceException(Integer id) {
        super(MESSAGE.formatted(id));
    }

}
