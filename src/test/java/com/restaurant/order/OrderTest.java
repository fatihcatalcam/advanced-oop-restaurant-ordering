package com.restaurant.order;

import com.restaurant.customer.Customer;
import com.restaurant.exception.InvalidMenuItemException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.InvalidQuantityException;
import com.restaurant.exception.OrderItemNotFoundException;
import com.restaurant.menu.Drink;
import com.restaurant.menu.Food;
import com.restaurant.menu.MenuItemFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderTest {

    private static final Customer CUSTOMER = new Customer("C1", "Ayşe Yılmaz");

    private final MenuItemFactory factory = new MenuItemFactory();
    private final Food burger = factory.createFood("Burger", new BigDecimal("120.00"), false);
    private final Drink lemonade = factory.createDrink("Lemonade", new BigDecimal("35.50"), 330);

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order("ORDER-1", CUSTOMER);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void create_withBlankId_throwsInvalidOrderException(String id) {
        assertThrows(InvalidOrderException.class, () -> new Order(id, CUSTOMER));
    }

    @Test
    void create_withNullCustomer_throwsInvalidOrderException() {
        assertThrows(InvalidOrderException.class, () -> new Order("ORDER-1", null));
    }

    @Test
    void addItem_newItem_addsLineToOrder() {
        order.addItem(burger, 2);

        assertEquals(List.of(new OrderItem(burger, 2)), order.getItems());
    }

    @Test
    void addItem_sameItemTwice_increasesQuantity() {
        order.addItem(burger, 1);
        order.addItem(burger, 2);

        assertEquals(List.of(new OrderItem(burger, 3)), order.getItems());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -2})
    void addItem_withNonPositiveQuantity_throwsInvalidQuantityException(int quantity) {
        assertThrows(InvalidQuantityException.class, () -> order.addItem(burger, quantity));
    }

    @Test
    void addItem_nullItem_throwsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class, () -> order.addItem(null, 1));
    }

    @Test
    void removeItem_partOfQuantity_decreasesQuantity() {
        order.addItem(burger, 3);

        order.removeItem(burger, 1);

        assertEquals(List.of(new OrderItem(burger, 2)), order.getItems());
    }

    @Test
    void removeItem_wholeQuantity_removesLineFromOrder() {
        order.addItem(burger, 2);
        order.addItem(lemonade, 1);

        order.removeItem(burger, 2);

        assertEquals(List.of(new OrderItem(lemonade, 1)), order.getItems());
    }

    @Test
    void removeItem_itemNotInOrder_throwsOrderItemNotFoundException() {
        order.addItem(burger, 1);

        assertThrows(OrderItemNotFoundException.class, () -> order.removeItem(lemonade, 1));
    }

    @Test
    void removeItem_moreThanOrdered_throwsInvalidQuantityException() {
        order.addItem(burger, 2);

        assertThrows(InvalidQuantityException.class, () -> order.removeItem(burger, 3));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void removeItem_withNonPositiveQuantity_throwsInvalidQuantityException(int quantity) {
        order.addItem(burger, 2);

        assertThrows(InvalidQuantityException.class, () -> order.removeItem(burger, quantity));
    }

    @Test
    void getTotal_emptyOrder_isZero() {
        assertEquals(new BigDecimal("0.00"), order.getTotal());
    }

    @Test
    void getTotal_sumsAllLineTotals() {
        order.addItem(burger, 2);
        order.addItem(lemonade, 3);

        assertEquals(new BigDecimal("346.50"), order.getTotal());
    }

    @Test
    void getItems_returnedList_cannotBeModified() {
        List<OrderItem> items = order.getItems();

        assertThrows(UnsupportedOperationException.class, () -> items.add(new OrderItem(burger, 1)));
    }

    @Test
    void isEmpty_afterLastItemRemoved_isTrue() {
        order.addItem(burger, 1);

        order.removeItem(burger, 1);

        assertTrue(order.isEmpty());
    }

    @Test
    void isEmpty_newOrder_isTrue() {
        assertTrue(order.isEmpty());
    }

    @Test
    void isEmpty_withItems_isFalse() {
        order.addItem(burger, 1);

        assertFalse(order.isEmpty());
    }

    @Test
    void create_keepsIdAndCustomer() {
        assertEquals(List.of("ORDER-1", CUSTOMER), List.of(order.getId(), order.getCustomer()));
    }
}
