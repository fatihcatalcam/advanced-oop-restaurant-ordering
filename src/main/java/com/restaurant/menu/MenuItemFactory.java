package com.restaurant.menu;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

/**
 * The only way to create menu items from outside this package. The factory gives
 * every item a unique id such as "FOOD-1" or "DRINK-2", numbered separately for each
 * category, so callers never have to invent ids themselves.
 */
public class MenuItemFactory {

    private final Map<MenuCategory, Integer> lastNumbers = new EnumMap<>(MenuCategory.class);

    public Food createFood(String name, BigDecimal price, boolean vegetarian) {
        return create(MenuCategory.FOOD, id -> new Food(id, name, price, vegetarian));
    }

    public Drink createDrink(String name, BigDecimal price, int volumeMl) {
        return create(MenuCategory.DRINK, id -> new Drink(id, name, price, volumeMl));
    }

    public Dessert createDessert(String name, BigDecimal price, int calories) {
        return create(MenuCategory.DESSERT, id -> new Dessert(id, name, price, calories));
    }

    /**
     * Builds the item with the next free id. The number is only used up when the item
     * is valid, so a rejected item does not leave a gap in the ids.
     */
    private <T extends MenuItem> T create(MenuCategory category, Function<String, T> constructor) {
        int next = lastNumbers.getOrDefault(category, 0) + 1;
        T item = constructor.apply(category.name() + "-" + next);
        lastNumbers.put(category, next);
        return item;
    }
}
