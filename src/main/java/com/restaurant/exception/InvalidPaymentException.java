package com.restaurant.exception;

/**
 * Thrown when payment details are missing or wrong, such as a non-positive amount,
 * a missing payment date or a malformed card number.
 */
public class InvalidPaymentException extends PaymentException {

    public InvalidPaymentException(String message) {
        super(message);
    }
}
