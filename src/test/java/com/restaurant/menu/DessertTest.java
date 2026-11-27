package com.restaurant.menu;

import com.restaurant.exception.InvalidMenuItemException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DessertTest {

    private static final BigDecimal PRICE = new BigDecimal("80.00");

    @Test
    void getCategory_returnsDessert() {
        Dessert dessert = new Dessert("S1", "Baklava", PRICE, 450);

        assertEquals(MenuCategory.DESSERT, dessert.getCategory());
    }

    @Test
    void create_withNegativeCalories_throwsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class,
                () -> new Dessert("S1", "Baklava", PRICE, -1));
    }
}
