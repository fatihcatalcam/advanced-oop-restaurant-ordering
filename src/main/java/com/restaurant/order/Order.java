package com.restaurant.order;

import com.restaurant.customer.Customer;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.InvalidPaymentException;
import com.restaurant.exception.InvalidQuantityException;
import com.restaurant.exception.OrderItemNotFoundException;
import com.restaurant.menu.MenuItem;
import com.restaurant.payment.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A customer's order. Each menu item appears in at most one line; adding the same
 * item again increases the quantity of that line.
 *
 * <p>The order delegates every change to its current {@link OrderState}, so an order
 * that is paid or cancelled rejects changes with an IllegalOrderStateException.
 * Registered {@link OrderListener}s are told about every status change (Observer).
 */
public class Order {

    private static final BigDecimal ZERO_AMOUNT = new BigDecimal("0.00");

    private final String id;
    private final Customer customer;
    private final Map<MenuItem, OrderItem> lines = new LinkedHashMap<>();
    private OrderState state = OpenState.INSTANCE;
    private final List<OrderListener> listeners = new ArrayList<>();

    public Order(String id, Customer customer) {
        if (id == null || id.isBlank()) {
            throw new InvalidOrderException("Order id must not be blank");
        }
        if (customer == null) {
            throw new InvalidOrderException("Order must have a customer");
        }
        this.id = id;
        this.customer = customer;
    }

    /**
     * Adds the given quantity of an item, or increases it if the item is already ordered.
     */
    public void addItem(MenuItem item, int quantity) {
        state.addItem(this, item, quantity);
    }

    /**
     * Removes the given quantity of an item. The line disappears when its quantity reaches zero.
     */
    public void removeItem(MenuItem item, int quantity) {
        state.removeItem(this, item, quantity);
    }

    /**
     * Cancels an open order.
     */
    public void cancel() {
        state.cancel(this);
    }

    /**
     * Pays the order total with the given payment method and returns the receipt.
     * Only an open order with at least one item can be paid; if the payment method
     * rejects the payment, the order stays open.
     */
    public Receipt pay(PaymentMethod method, LocalDate paymentDate) {
        if (method == null) {
            throw new InvalidPaymentException("Payment method must not be null");
        }
        return state.pay(this, method, paymentDate);
    }

    /**
     * Registers a listener that is told about every later status change of this order.
     */
    public void addListener(OrderListener listener) {
        if (listener == null) {
            throw new InvalidOrderException("Order listener must not be null");
        }
        listeners.add(listener);
    }

    public OrderStatus getStatus() {
        return state.status();
    }

    /**
     * Returns the order lines as a read-only list, in the order the items were first added.
     */
    public List<OrderItem> getItems() {
        return List.copyOf(lines.values());
    }

    public BigDecimal getTotal() {
        return lines.values().stream()
                .map(OrderItem::getLineTotal)
                .reduce(ZERO_AMOUNT, BigDecimal::add);
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    // Called by the states that allow the change.

    void changeState(OrderState newState) {
        state = newState;
        listeners.forEach(listener -> listener.onStatusChanged(this, newState.status()));
    }

    void putItem(MenuItem item, int quantity) {
        OrderItem added = new OrderItem(item, quantity);
        lines.merge(item, added, (current, extra) -> new OrderItem(item, current.quantity() + extra.quantity()));
    }

    void takeItem(MenuItem item, int quantity) {
        OrderItem current = lines.get(item);
        if (current == null) {
            throw new OrderItemNotFoundException("Order " + id + " does not contain " + item);
        }
        if (quantity <= 0 || quantity > current.quantity()) {
            throw new InvalidQuantityException("Cannot remove " + quantity + " of " + item
                    + "; the order has " + current.quantity());
        }
        if (quantity == current.quantity()) {
            lines.remove(item);
        } else {
            lines.put(item, new OrderItem(item, current.quantity() - quantity));
        }
    }
}
