package com.carworld.identity.exception;

public class InvalidResetTokenException extends RuntimeException {
    public InvalidResetTokenException() {
        super("Password reset token is invalid or expired");
    }
}
