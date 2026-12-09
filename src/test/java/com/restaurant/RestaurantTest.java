package com.restaurant;

import com.restaurant.customer.Customer;
import com.restaurant.exception.IllegalOrderStateException;
import com.restaurant.exception.InsufficientCashException;
import com.restaurant.exception.InvalidMenuItemException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.MenuItemNotFoundException;
import com.restaurant.exception.OrderItemNotFoundException;
import com.restaurant.exception.OrderNotFoundException;
import com.restaurant.menu.Drink;
import com.restaurant.menu.Food;
import com.restaurant.menu.MenuItemFactory;
import com.restaurant.order.Order;
import com.restaurant.order.OrderItem;
import com.restaurant.order.OrderStatus;
import com.restaurant.order.Receipt;
import com.restaurant.payment.CashPayment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the Restaurant facade: callers work with order and menu item ids, and the
 * restaurant finds the objects and passes the call on.
 */
class RestaurantTest {

    private static final LocalDate PAY_DATE = LocalDate.of(2026, 12, 2);
    private static final Customer CUSTOMER = new Customer("C1", "Ayşe Yılmaz");

    private final MenuItemFactory factory = new MenuItemFactory();
    private final Food burger = factory.createFood("Burger", new BigDecimal("120.00"), false);
    private final Drink lemonade = factory.createDrink("Lemonade", new BigDecimal("35.50"), 330);

    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.addMenuItem(burger);
        restaurant.addMenuItem(lemonade);
    }

    @Test
    void addMenuItem_duplicateItem_throwsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class, () -> restaurant.addMenuItem(burger));
    }

    @Test
    void addMenuItem_null_throwsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class, () -> restaurant.addMenuItem(null));
    }

    @Test
    void getMenu_returnsItemsInAddedOrder() {
        assertEquals(List.of(burger, lemonade), restaurant.getMenu());
    }

    @Test
    void getMenu_returnedList_cannotBeModified() {
        assertThrows(UnsupportedOperationException.class, () -> restaurant.getMenu().add(burger));
    }

    @Test
    void getOrderTotal_sumsOrderLines() {
        String orderId = restaurant.openOrder(CUSTOMER).getId();
        restaurant.addToOrder(orderId, burger.getId(), 1);
        restaurant.addToOrder(orderId, lemonade.getId(), 2);

        assertEquals(new BigDecimal("191.00"), restaurant.getOrderTotal(orderId));
    }

    @Test
    void getOrderTotal_unknownOrder_throwsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class, () -> restaurant.getOrderTotal("ORDER-99"));
    }

    @Test
    void openOrder_givesOrderIdsInSequence() {
        Order first = restaurant.openOrder(CUSTOMER);
        Order second = restaurant.openOrder(CUSTOMER);

        assertEquals(List.of("ORDER-1", "ORDER-2"), List.of(first.getId(), second.getId()));
    }

    @Test
    void openOrder_returnsOrderForCustomer() {
        Order order = restaurant.openOrder(CUSTOMER);

        assertEquals(CUSTOMER, order.getCustomer());
    }

    @Test
    void openOrder_nullCustomer_throwsInvalidOrderException() {
        assertThrows(InvalidOrderException.class, () -> restaurant.openOrder(null));
    }

    @Test
    void openOrder_nullCustomer_doesNotUseUpOrderNumber() {
        assertThrows(InvalidOrderException.class, () -> restaurant.openOrder(null));

        assertEquals("ORDER-1", restaurant.openOrder(CUSTOMER).getId());
    }

    @Test
    void findOrder_returnsOpenedOrder() {
        Order order = restaurant.openOrder(CUSTOMER);

        assertSame(order, restaurant.findOrder("ORDER-1"));
    }

    @Test
    void findOrder_unknownId_throwsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class, () -> restaurant.findOrder("ORDER-99"));
    }

    @Test
    void findOrder_null_throwsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class, () -> restaurant.findOrder(null));
    }

    @Test
    void addToOrder_cancelledOrder_throwsIllegalOrderStateException() {
        String orderId = restaurant.openOrder(CUSTOMER).getId();
        restaurant.cancelOrder(orderId);

        assertThrows(IllegalOrderStateException.class,
                () -> restaurant.addToOrder(orderId, burger.getId(), 1));
    }

    @Test
    void addToOrder_addsMenuItemToOrder() {
        String orderId = restaurant.openOrder(CUSTOMER).getId();

        restaurant.addToOrder(orderId, burger.getId(), 2);

        assertEquals(List.of(new OrderItem(burger, 2)), restaurant.findOrder(orderId).getItems());
    }

    @Test
    void addToOrder_unknownOrder_throwsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class,
                () -> restaurant.addToOrder("ORDER-99", burger.getId(), 1));
    }

    @Test
    void addToOrder_unknownMenuItem_throwsMenuItemNotFoundException() {
        String orderId = restaurant.openOrder(CUSTOMER).getId();

        assertThrows(MenuItemNotFoundException.class,
                () -> restaurant.addToOrder(orderId, "FOOD-99", 1));
    }

    @Test
    void removeFromOrder_reducesQuantity() {
        String orderId = restaurant.openOrder(CUSTOMER).getId();
        restaurant.addToOrder(orderId, burger.getId(), 3);

        restaurant.removeFromOrder(orderId, burger.getId(), 1);

        assertEquals(List.of(new OrderItem(burger, 2)), restaurant.findOrder(orderId).getItems());
    }

    @Test
    void removeFromOrder_unknownOrder_throwsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class,
                () -> restaurant.removeFromOrder("ORDER-99", burger.getId(), 1));
    }

    @Test
    void removeFromOrder_itemNotInOrder_throwsOrderItemNotFoundException() {
        String orderId = restaurant.openOrder(CUSTOMER).getId();

        assertThrows(OrderItemNotFoundException.class,
                () -> restaurant.removeFromOrder(orderId, lemonade.getId(), 1));
    }

    @Test
    void cancelOrder_marksOrderCancelled() {
        String orderId = restaurant.openOrder(CUSTOMER).getId();

        restaurant.cancelOrder(orderId);

        assertEquals(OrderStatus.CANCELLED, restaurant.findOrder(orderId).getStatus());
    }

    @Test
    void cancelOrder_unknownOrder_throwsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class, () -> restaurant.cancelOrder("ORDER-99"));
    }

    @Test
    void cancelOrder_paidOrder_throwsIllegalOrderStateException() {
        String orderId = restaurant.openOrder(CUSTOMER).getId();
        restaurant.addToOrder(orderId, burger.getId(), 1);
        restaurant.pay(orderId, new CashPayment(new BigDecimal("200.00")), PAY_DATE);

        assertThrows(IllegalOrderStateException.class, () -> restaurant.cancelOrder(orderId));
    }

    @Test
    void pay_returnsReceiptWithOrderTotal() {
        String orderId = restaurant.openOrder(CUSTOMER).getId();
        restaurant.addToOrder(orderId, burger.getId(), 1);
        restaurant.addToOrder(orderId, lemonade.getId(), 2);

        Receipt receipt = restaurant.pay(orderId, new CashPayment(new BigDecimal("200.00")), PAY_DATE);

        assertEquals(new BigDecimal("191.00"), receipt.total());
    }

    @Test
    void pay_unknownOrder_throwsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class,
                () -> restaurant.pay("ORDER-99", new CashPayment(new BigDecimal("200.00")), PAY_DATE));
    }

    @Test
    void addOrderListener_hearsAboutOrdersOpenedLater() {
        List<String> events = new ArrayList<>();
        restaurant.addOrderListener((order, status) -> events.add(order.getId() + " " + status));

        restaurant.cancelOrder(restaurant.openOrder(CUSTOMER).getId());

        assertEquals(List.of("ORDER-1 CANCELLED"), events);
    }

    @Test
    void addOrderListener_hearsAboutOrdersOpenedBefore() {
        String orderId = restaurant.openOrder(CUSTOMER).getId();
        List<String> events = new ArrayList<>();
        restaurant.addOrderListener((order, status) -> events.add(order.getId() + " " + status));

        restaurant.cancelOrder(orderId);

        assertEquals(List.of("ORDER-1 CANCELLED"), events);
    }

    @Test
    void addOrderListener_null_throwsInvalidOrderException() {
        assertThrows(InvalidOrderException.class, () -> restaurant.addOrderListener(null));
    }

    @Test
    void pay_withInsufficientCash_throwsInsufficientCashException() {
        String orderId = restaurant.openOrder(CUSTOMER).getId();
        restaurant.addToOrder(orderId, burger.getId(), 1);

        assertThrows(InsufficientCashException.class,
                () -> restaurant.pay(orderId, new CashPayment(new BigDecimal("50.00")), PAY_DATE));
    }
}
