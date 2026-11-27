package com.restaurant.exception;

/**
 * Thrown when a requested order does not exist.
 */
public class OrderNotFoundException extends RestaurantException {

    public OrderNotFoundException(String message) {
        super(message);
    }
}
