package com.carworld.catalog.exception;

public class CarNotFoundException extends RuntimeException {

    public CarNotFoundException() { }

    public CarNotFoundException(String message) {
        super(message);
    }

    public CarNotFoundException(String mess, String name) {
        super(mess + ": " + name);
    }

}
