package com.restaurant.exception;

/**
 * Thrown when an order is created without an id or without a customer.
 */
public class InvalidOrderException extends RestaurantException {

    public InvalidOrderException(String message) {
        super(message);
    }
}
