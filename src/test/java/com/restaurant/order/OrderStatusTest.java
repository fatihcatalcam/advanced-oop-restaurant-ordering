package com.restaurant.order;

import com.restaurant.customer.Customer;
import com.restaurant.exception.IllegalOrderStateException;
import com.restaurant.menu.Food;
import com.restaurant.menu.MenuItemFactory;
import com.restaurant.payment.CashPayment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests which operations each order status allows.
 */
class OrderStatusTest {

    private final Food burger = new MenuItemFactory().createFood("Burger", new BigDecimal("120.00"), false);

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order("ORDER-1", new Customer("C1", "Ayşe Yılmaz"));
        order.addItem(burger, 1);
    }

    @Test
    void newOrder_isOpen() {
        assertEquals(OrderStatus.OPEN, order.getStatus());
    }

    @Test
    void cancel_openOrder_becomesCancelled() {
        order.cancel();

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void pay_openOrder_becomesPaid() {
        payInCash();

        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    @Test
    void addItem_cancelledOrder_throwsIllegalOrderStateException() {
        order.cancel();

        assertThrows(IllegalOrderStateException.class, () -> order.addItem(burger, 1));
    }

    @Test
    void addItem_cancelledOrder_leavesItemsUnchanged() {
        order.cancel();

        assertThrows(IllegalOrderStateException.class, () -> order.addItem(burger, 1));
        assertEquals(List.of(new OrderItem(burger, 1)), order.getItems());
    }

    @Test
    void removeItem_cancelledOrder_throwsIllegalOrderStateException() {
        order.cancel();

        assertThrows(IllegalOrderStateException.class, () -> order.removeItem(burger, 1));
    }

    @Test
    void cancel_cancelledOrder_throwsIllegalOrderStateException() {
        order.cancel();

        assertThrows(IllegalOrderStateException.class, () -> order.cancel());
    }

    @Test
    void pay_cancelledOrder_throwsIllegalOrderStateException() {
        order.cancel();

        assertThrows(IllegalOrderStateException.class, () -> payInCash());
    }

    @Test
    void addItem_paidOrder_throwsIllegalOrderStateException() {
        payInCash();

        assertThrows(IllegalOrderStateException.class, () -> order.addItem(burger, 1));
    }

    @Test
    void removeItem_paidOrder_throwsIllegalOrderStateException() {
        payInCash();

        assertThrows(IllegalOrderStateException.class, () -> order.removeItem(burger, 1));
    }

    @Test
    void cancel_paidOrder_throwsIllegalOrderStateException() {
        payInCash();

        assertThrows(IllegalOrderStateException.class, () -> order.cancel());
    }

    @Test
    void pay_paidOrder_throwsIllegalOrderStateException() {
        payInCash();

        assertThrows(IllegalOrderStateException.class, () -> payInCash());
    }

    private void payInCash() {
        order.pay(new CashPayment(new BigDecimal("500.00")), LocalDate.of(2026, 12, 1));
    }
}
