package com.lv.customer.exceptions;

public class InsufficientSharesException extends RuntimeException {
    private static final String MESSAGE = "Customer [id=%d] does not have enough shares" +
            " to fulfill the transaction";

    public InsufficientSharesException(Integer id) {
        super(MESSAGE.formatted(id));
    }

}
