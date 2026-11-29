package com.restaurant.order;

/**
 * A paid order is final: it cannot be changed, paid again or cancelled.
 */
final class PaidState implements OrderState {

    static final PaidState INSTANCE = new PaidState();

    private PaidState() {
    }

    @Override
    public OrderStatus status() {
        return OrderStatus.PAID;
    }
}
