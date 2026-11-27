package com.restaurant.exception;

/**
 * Thrown when an operation is not allowed in the current state of an order, such as adding an item to a paid order.
 */
public class IllegalOrderStateException extends RestaurantException {

    public IllegalOrderStateException(String message) {
        super(message);
    }
}
