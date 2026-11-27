package com.restaurant.menu;

import java.math.BigDecimal;

/**
 * A main dish or starter.
 */
public class Food extends MenuItem {

    private final boolean vegetarian;

    public Food(String id, String name, BigDecimal price, boolean vegetarian) {
        super(id, name, price);
        this.vegetarian = vegetarian;
    }

    @Override
    public MenuCategory getCategory() {
        return MenuCategory.FOOD;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }
}
