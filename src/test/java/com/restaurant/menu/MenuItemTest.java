package com.restaurant.menu;

import com.restaurant.exception.InvalidMenuItemException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the rules shared by every menu item. MenuItem is abstract, so the
 * tests use Food as a concrete item.
 */
class MenuItemTest {

    private static final BigDecimal PRICE = new BigDecimal("120.00");

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void create_withBlankId_throwsInvalidMenuItemException(String id) {
        assertThrows(InvalidMenuItemException.class,
                () -> new Food(id, "Burger", PRICE, false));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void create_withBlankName_throwsInvalidMenuItemException(String name) {
        assertThrows(InvalidMenuItemException.class,
                () -> new Food("F1", name, PRICE, false));
    }

    @Test
    void create_withNullPrice_throwsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class,
                () -> new Food("F1", "Burger", null, false));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "-0.01", "-15"})
    void create_withNonPositivePrice_throwsInvalidMenuItemException(String price) {
        assertThrows(InvalidMenuItemException.class,
                () -> new Food("F1", "Burger", new BigDecimal(price), false));
    }

    @Test
    void equals_itemsWithSameId_areEqual() {
        MenuItem first = new Food("F1", "Burger", PRICE, false);
        MenuItem second = new Food("F1", "Cheeseburger", new BigDecimal("140.00"), false);

        assertEquals(first, second);
    }

    @Test
    void equals_itemsWithDifferentIds_areNotEqual() {
        MenuItem first = new Food("F1", "Burger", PRICE, false);
        MenuItem second = new Food("F2", "Burger", PRICE, false);

        assertNotEquals(first, second);
    }

    @Test
    void hashCode_itemsWithSameId_areEqual() {
        MenuItem first = new Food("F1", "Burger", PRICE, false);
        MenuItem second = new Food("F1", "Cheeseburger", new BigDecimal("140.00"), false);

        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void toString_showsNameAndPrice() {
        assertEquals("Burger (120.00)", new Food("F1", "Burger", PRICE, false).toString());
    }

    @Test
    void create_withSmallestPositivePrice_isAllowed() {
        assertEquals(new BigDecimal("0.01"), new Food("F1", "Water", new BigDecimal("0.01"), false).getPrice());
    }
}
