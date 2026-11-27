package com.restaurant.menu;

import com.restaurant.exception.InvalidMenuItemException;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * An item that can be ordered from the menu. Two items are equal when they have the same id.
 */
public abstract class MenuItem {

    private final String id;
    private final String name;
    private final BigDecimal price;

    protected MenuItem(String id, String name, BigDecimal price) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        this.price = requirePositive(price);
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidMenuItemException("Menu item " + field + " must not be blank");
        }
        return value;
    }

    private static BigDecimal requirePositive(BigDecimal price) {
        if (price == null || price.signum() <= 0) {
            throw new InvalidMenuItemException("Menu item price must be greater than zero, but was " + price);
        }
        return price;
    }

    public abstract MenuCategory getCategory();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof MenuItem item)) {
            return false;
        }
        return id.equals(item.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name + " (" + price + ")";
    }
}
