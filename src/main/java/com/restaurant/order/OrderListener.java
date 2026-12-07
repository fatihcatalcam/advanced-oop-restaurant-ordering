package com.restaurant.order;

/**
 * Observer pattern: something that wants to know when an order changes status,
 * for example a kitchen screen or a sales report.
 */
@FunctionalInterface
public interface OrderListener {

    void onStatusChanged(Order order, OrderStatus newStatus);
}
