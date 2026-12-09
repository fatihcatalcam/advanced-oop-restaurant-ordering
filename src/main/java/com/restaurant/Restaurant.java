package com.restaurant;

import com.restaurant.customer.Customer;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.OrderNotFoundException;
import com.restaurant.menu.Menu;
import com.restaurant.menu.MenuItem;
import com.restaurant.order.Order;
import com.restaurant.order.OrderListener;
import com.restaurant.order.Receipt;
import com.restaurant.payment.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Facade pattern: the single entry point for taking orders. Callers work with order
 * and menu item ids; the restaurant looks up the menu item and the order and passes
 * the call on, so callers never deal with the menu and the orders separately.
 */
public class Restaurant {

    private final Menu menu = new Menu();
    private final Map<String, Order> ordersById = new HashMap<>();
    private final List<OrderListener> listeners = new ArrayList<>();
    private int lastOrderNumber;

    public void addMenuItem(MenuItem item) {
        menu.add(item);
    }

    /**
     * Returns the menu items as a read-only list, in the order they were added.
     */
    public List<MenuItem> getMenu() {
        return menu.getItems();
    }

    public BigDecimal getOrderTotal(String orderId) {
        return findOrder(orderId).getTotal();
    }

    /**
     * Opens a new order with the next free id, such as "ORDER-1". The number is only
     * used up when the order is valid, so a rejected order does not leave a gap.
     */
    public Order openOrder(Customer customer) {
        int next = lastOrderNumber + 1;
        Order order = new Order("ORDER-" + next, customer);
        lastOrderNumber = next;
        listeners.forEach(order::addListener);
        ordersById.put(order.getId(), order);
        return order;
    }

    public Order findOrder(String orderId) {
        Order order = ordersById.get(orderId);
        if (order == null) {
            throw new OrderNotFoundException("No order with id " + orderId);
        }
        return order;
    }

    public void addToOrder(String orderId, String menuItemId, int quantity) {
        Order order = findOrder(orderId);
        order.addItem(menu.findById(menuItemId), quantity);
    }

    public void removeFromOrder(String orderId, String menuItemId, int quantity) {
        Order order = findOrder(orderId);
        order.removeItem(menu.findById(menuItemId), quantity);
    }

    /**
     * Registers a listener on every order: the ones already open and every order
     * opened from now on.
     */
    public void addOrderListener(OrderListener listener) {
        if (listener == null) {
            throw new InvalidOrderException("Order listener must not be null");
        }
        listeners.add(listener);
        ordersById.values().forEach(order -> order.addListener(listener));
    }

    public void cancelOrder(String orderId) {
        findOrder(orderId).cancel();
    }

    public Receipt pay(String orderId, PaymentMethod method, LocalDate paymentDate) {
        return findOrder(orderId).pay(method, paymentDate);
    }
}
