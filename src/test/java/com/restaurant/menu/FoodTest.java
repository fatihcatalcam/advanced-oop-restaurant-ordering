package com.restaurant.menu;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FoodTest {

    @Test
    void getCategory_returnsFood() {
        Food food = new Food("F1", "Burger", new BigDecimal("120.00"), false);

        assertEquals(MenuCategory.FOOD, food.getCategory());
    }
}
