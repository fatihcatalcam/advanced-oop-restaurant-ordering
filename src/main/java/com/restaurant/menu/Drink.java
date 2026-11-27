package com.restaurant.menu;

import com.restaurant.exception.InvalidMenuItemException;

import java.math.BigDecimal;

/**
 * A drink served in a given volume.
 */
public class Drink extends MenuItem {

    private final int volumeMl;

    public Drink(String id, String name, BigDecimal price, int volumeMl) {
        super(id, name, price);
        if (volumeMl <= 0) {
            throw new InvalidMenuItemException("Drink volume must be greater than zero, but was " + volumeMl);
        }
        this.volumeMl = volumeMl;
    }

    @Override
    public MenuCategory getCategory() {
        return MenuCategory.DRINK;
    }

    public int getVolumeMl() {
        return volumeMl;
    }
}
