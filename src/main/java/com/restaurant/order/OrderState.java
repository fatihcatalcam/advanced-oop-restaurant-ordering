package com.restaurant.order;

import com.restaurant.exception.IllegalOrderStateException;
import com.restaurant.menu.MenuItem;
import com.restaurant.payment.PaymentMethod;

import java.time.LocalDate;

/**
 * State pattern: what an order is allowed to do depends on its current state.
 * Every operation is rejected by default, so each state only overrides the
 * operations it allows.
 */
interface OrderState {

    OrderStatus status();

    default void addItem(Order order, MenuItem item, int quantity) {
        throw rejected("add items to");
    }

    default void removeItem(Order order, MenuItem item, int quantity) {
        throw rejected("remove items from");
    }

    default void cancel(Order order) {
        throw rejected("cancel");
    }

    default Receipt pay(Order order, PaymentMethod method, LocalDate paymentDate) {
        throw rejected("pay");
    }

    private IllegalOrderStateException rejected(String action) {
        return new IllegalOrderStateException("Cannot " + action + " an order that is " + status());
    }
}
