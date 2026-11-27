package com.restaurant.exception;

/**
 * Thrown when the cash given by the customer is less than the amount to pay.
 */
public class InsufficientCashException extends PaymentException {

    public InsufficientCashException(String message) {
        super(message);
    }
}
