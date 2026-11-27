package com.restaurant.menu;

import com.restaurant.exception.InvalidMenuItemException;
import com.restaurant.exception.MenuItemNotFoundException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The restaurant's menu. Items keep the order in which they were added, and each id
 * appears at most once.
 */
public class Menu {

    private final Map<String, MenuItem> itemsById = new LinkedHashMap<>();

    public void add(MenuItem item) {
        if (item == null) {
            throw new InvalidMenuItemException("Menu item must not be null");
        }
        if (itemsById.containsKey(item.getId())) {
            throw new InvalidMenuItemException("Menu already has an item with id " + item.getId());
        }
        itemsById.put(item.getId(), item);
    }

    public MenuItem findById(String id) {
        MenuItem item = itemsById.get(id);
        if (item == null) {
            throw new MenuItemNotFoundException("No menu item with id " + id);
        }
        return item;
    }

    /**
     * Returns all items as a read-only list.
     */
    public List<MenuItem> getItems() {
        return List.copyOf(itemsById.values());
    }

    /**
     * Returns the items of one category as a read-only list, empty if there are none.
     */
    public List<MenuItem> getItemsByCategory(MenuCategory category) {
        return itemsById.values().stream()
                .filter(item -> item.getCategory() == category)
                .toList();
    }
}
