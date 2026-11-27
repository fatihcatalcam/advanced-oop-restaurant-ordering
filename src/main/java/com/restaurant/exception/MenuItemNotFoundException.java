package com.restaurant.exception;

/**
 * Thrown when a requested item does not exist on the menu.
 */
public class MenuItemNotFoundException extends RestaurantException {

    public MenuItemNotFoundException(String message) {
        super(message);
    }
}
