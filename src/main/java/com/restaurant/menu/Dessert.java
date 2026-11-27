package com.restaurant.menu;

import com.restaurant.exception.InvalidMenuItemException;

import java.math.BigDecimal;

/**
 * A dessert with its energy value.
 */
public class Dessert extends MenuItem {

    private final int calories;

    public Dessert(String id, String name, BigDecimal price, int calories) {
        super(id, name, price);
        if (calories < 0) {
            throw new InvalidMenuItemException("Dessert calories must not be negative, but was " + calories);
        }
        this.calories = calories;
    }

    @Override
    public MenuCategory getCategory() {
        return MenuCategory.DESSERT;
    }

    public int getCalories() {
        return calories;
    }
}
