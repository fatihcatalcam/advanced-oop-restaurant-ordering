package com.restaurant.exception;

/**
 * Thrown when an item quantity is zero, negative, or larger than the amount in the order.
 */
public class InvalidQuantityException extends RestaurantException {

    public InvalidQuantityException(String message) {
        super(message);
    }
}
