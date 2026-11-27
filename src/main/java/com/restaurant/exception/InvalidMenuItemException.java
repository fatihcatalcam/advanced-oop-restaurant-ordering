package com.restaurant.exception;

/**
 * Thrown when a menu item is created with invalid data, such as a blank name or a non-positive price.
 */
public class InvalidMenuItemException extends RestaurantException {

    public InvalidMenuItemException(String message) {
        super(message);
    }
}
