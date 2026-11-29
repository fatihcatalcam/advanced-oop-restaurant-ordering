package com.restaurant.order;

import com.restaurant.menu.MenuItem;

/**
 * An order that is still being taken: items can change, and it can be paid or cancelled.
 */
final class OpenState implements OrderState {

    static final OpenState INSTANCE = new OpenState();

    private OpenState() {
    }

    @Override
    public OrderStatus status() {
        return OrderStatus.OPEN;
    }

    @Override
    public void addItem(Order order, MenuItem item, int quantity) {
        order.putItem(item, quantity);
    }

    @Override
    public void removeItem(Order order, MenuItem item, int quantity) {
        order.takeItem(item, quantity);
    }

    @Override
    public void cancel(Order order) {
        order.changeState(CancelledState.INSTANCE);
    }

    @Override
    public void markPaid(Order order) {
        order.changeState(PaidState.INSTANCE);
    }
}
