package com.restaurant.order;

/**
 * A cancelled order is final: it cannot be changed, paid or cancelled again.
 */
final class CancelledState implements OrderState {

    static final CancelledState INSTANCE = new CancelledState();

    private CancelledState() {
    }

    @Override
    public OrderStatus status() {
        return OrderStatus.CANCELLED;
    }
}
