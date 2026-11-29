package com.restaurant.order;

/**
 * The life cycle of an order: it starts OPEN and ends either PAID or CANCELLED.
 */
public enum OrderStatus {
    OPEN,
    PAID,
    CANCELLED
}
