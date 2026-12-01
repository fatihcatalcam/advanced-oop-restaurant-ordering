package com.restaurant.order;

import com.restaurant.exception.EmptyOrderException;
import com.restaurant.menu.MenuItem;
import com.restaurant.payment.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;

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

    /**
     * Charges the order total. The order only becomes PAID after the payment method
     * accepted the payment, so a rejected payment leaves the order open.
     */
    @Override
    public Receipt pay(Order order, PaymentMethod method, LocalDate paymentDate) {
        if (order.isEmpty()) {
            throw new EmptyOrderException("Order " + order.getId() + " has no items to pay for");
        }
        BigDecimal total = order.getTotal();
        BigDecimal change = method.pay(total, paymentDate);
        order.changeState(PaidState.INSTANCE);
        return new Receipt(order.getId(), order.getCustomer(), order.getItems(), total,
                change, method.getDescription(), paymentDate);
    }
}
