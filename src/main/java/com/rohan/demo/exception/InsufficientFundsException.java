package com.rohan.demo.exception;

/**
 * Exception thrown when there are insufficient funds for withdrawal
 */
public class InsufficientFundsException extends RuntimeException {
    
    public InsufficientFundsException(String message) {
        super(message);
    }
}
