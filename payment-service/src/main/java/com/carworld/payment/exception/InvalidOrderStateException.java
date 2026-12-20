package com.carworld.payment.exception;

public class InvalidOrderStateException extends RuntimeException {

    public InvalidOrderStateException(String msg) {
        super(msg);
    }

}
