package com.restaurant.exception;

/**
 * Thrown when an item that is not in the order is removed from it.
 */
public class OrderItemNotFoundException extends RestaurantException {

    public OrderItemNotFoundException(String message) {
        super(message);
    }
}
