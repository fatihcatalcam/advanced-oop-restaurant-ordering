package com.restaurant.order;

import com.restaurant.customer.Customer;
import com.restaurant.exception.InsufficientCashException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.menu.Food;
import com.restaurant.menu.MenuItemFactory;
import com.restaurant.payment.CashPayment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the Observer part of an order: listeners hear about every status change.
 */
class OrderListenerTest {

    private static final LocalDate PAY_DATE = LocalDate.of(2026, 12, 7);
    private static final Customer CUSTOMER = new Customer("C1", "Ayşe Yılmaz");

    private final MenuItemFactory factory = new MenuItemFactory();
    private final Food burger = factory.createFood("Burger", new BigDecimal("120.00"), false);
    private final List<String> events = new ArrayList<>();

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order("ORDER-1", CUSTOMER);
        order.addItem(burger, 1);
        order.addListener((changed, status) -> events.add(changed.getId() + " " + status));
    }

    @Test
    void cancel_notifiesListenerWithCancelledStatus() {
        order.cancel();

        assertEquals(List.of("ORDER-1 CANCELLED"), events);
    }

    @Test
    void pay_notifiesListenerWithPaidStatus() {
        order.pay(new CashPayment(new BigDecimal("200.00")), PAY_DATE);

        assertEquals(List.of("ORDER-1 PAID"), events);
    }

    @Test
    void addItem_doesNotNotifyListener() {
        order.addItem(burger, 1);

        assertEquals(List.of(), events);
    }

    @Test
    void pay_rejected_doesNotNotifyListener() {
        assertThrows(InsufficientCashException.class,
                () -> order.pay(new CashPayment(new BigDecimal("50.00")), PAY_DATE));

        assertEquals(List.of(), events);
    }

    @Test
    void cancel_notifiesEveryListener() {
        List<OrderStatus> second = new ArrayList<>();
        order.addListener((changed, status) -> second.add(status));

        order.cancel();

        assertEquals(List.of(OrderStatus.CANCELLED), second);
    }

    @Test
    void addListener_null_throwsInvalidOrderException() {
        assertThrows(InvalidOrderException.class, () -> order.addListener(null));
    }
}
