package com.restaurant.exception;

/**
 * Thrown when a credit card has expired on the payment date.
 */
public class ExpiredCardException extends PaymentException {

    public ExpiredCardException(String message) {
        super(message);
    }
}
