package com.ns.server.exception;

/**
 * Custom exception for order processing errors
 */
public class OrderException extends RuntimeException {
    private final String errorCode;
    
    public OrderException(String message) {
        super(message);
        this.errorCode = "ORDER_ERROR";
    }
    
    public OrderException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public OrderException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "ORDER_ERROR";
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}
