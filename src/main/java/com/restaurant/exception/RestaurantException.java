package com.restaurant.exception;

/**
 * Base type of every exception thrown by the restaurant domain.
 *
 * <p>It is unchecked because each subclass signals a broken business rule
 * (for example paying an empty order), not a recoverable I/O problem.
 * It is abstract so that code always throws a specific subclass.
 */
public abstract class RestaurantException extends RuntimeException {

    protected RestaurantException(String message) {
        super(message);
    }
}
