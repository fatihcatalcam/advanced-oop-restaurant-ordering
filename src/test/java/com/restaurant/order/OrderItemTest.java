package com.restaurant.order;

import com.restaurant.exception.InvalidMenuItemException;
import com.restaurant.exception.InvalidQuantityException;
import com.restaurant.menu.Food;
import com.restaurant.menu.MenuItemFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderItemTest {

    private final Food burger = new MenuItemFactory().createFood("Burger", new BigDecimal("45.50"), false);

    @Test
    void create_withNullMenuItem_throwsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class, () -> new OrderItem(null, 1));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void create_withNonPositiveQuantity_throwsInvalidQuantityException(int quantity) {
        assertThrows(InvalidQuantityException.class, () -> new OrderItem(burger, quantity));
    }

    @Test
    void getLineTotal_multipliesPriceByQuantity() {
        OrderItem line = new OrderItem(burger, 3);

        assertEquals(new BigDecimal("136.50"), line.getLineTotal());
    }

    @Test
    void create_withQuantityOne_isAllowed() {
        assertEquals(1, new OrderItem(burger, 1).quantity());
    }
}
