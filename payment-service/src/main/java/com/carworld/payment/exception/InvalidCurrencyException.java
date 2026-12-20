package com.carworld.payment.exception;

public class InvalidCurrencyException extends RuntimeException {

    public InvalidCurrencyException(String msg) {
        super(msg);
    }

}
