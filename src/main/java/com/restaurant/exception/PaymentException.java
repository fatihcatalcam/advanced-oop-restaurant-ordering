package com.restaurant.exception;

/**
 * Base type of the exceptions thrown when a payment method rejects a payment.
 * Each payment method throws its own subclass.
 */
public abstract class PaymentException extends RestaurantException {

    protected PaymentException(String message) {
        super(message);
    }
}
