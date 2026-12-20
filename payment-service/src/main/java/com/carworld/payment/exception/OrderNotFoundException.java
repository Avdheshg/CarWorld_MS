package com.carworld.payment.exception;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(String mess) {
        super(mess);
    }

}
