package com.restaurant.order;

import com.restaurant.exception.InvalidMenuItemException;
import com.restaurant.exception.InvalidQuantityException;
import com.restaurant.menu.MenuItem;

import java.math.BigDecimal;

/**
 * One line of an order: a menu item and how many of it were ordered. Immutable.
 */
public record OrderItem(MenuItem menuItem, int quantity) {

    public OrderItem {
        if (menuItem == null) {
            throw new InvalidMenuItemException("Order line needs a menu item");
        }
        if (quantity <= 0) {
            throw new InvalidQuantityException("Quantity must be greater than zero, but was " + quantity);
        }
    }

    /**
     * Returns the item price multiplied by the quantity.
     */
    public BigDecimal getLineTotal() {
        return menuItem.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
