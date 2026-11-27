package com.restaurant.menu;

import com.restaurant.exception.InvalidMenuItemException;
import com.restaurant.exception.MenuItemNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuTest {

    private static final BigDecimal PRICE = new BigDecimal("50.00");

    private final MenuItemFactory factory = new MenuItemFactory();
    private Menu menu;

    @BeforeEach
    void setUp() {
        menu = new Menu();
    }

    @Test
    void add_newItem_canBeFoundById() {
        Food burger = factory.createFood("Burger", PRICE, false);

        menu.add(burger);

        assertEquals(burger, menu.findById(burger.getId()));
    }

    @Test
    void add_null_throwsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class, () -> menu.add(null));
    }

    @Test
    void add_itemWithExistingId_throwsInvalidMenuItemException() {
        menu.add(new Food("FOOD-1", "Burger", PRICE, false));

        assertThrows(InvalidMenuItemException.class,
                () -> menu.add(new Food("FOOD-1", "Pizza", PRICE, false)));
    }

    @Test
    void findById_unknownId_throwsMenuItemNotFoundException() {
        menu.add(factory.createFood("Burger", PRICE, false));

        assertThrows(MenuItemNotFoundException.class, () -> menu.findById("FOOD-99"));
    }

    @Test
    void findById_null_throwsMenuItemNotFoundException() {
        assertThrows(MenuItemNotFoundException.class, () -> menu.findById(null));
    }

    @Test
    void getItems_returnsItemsInAddedOrder() {
        Drink lemonade = factory.createDrink("Lemonade", PRICE, 330);
        Food burger = factory.createFood("Burger", PRICE, false);
        menu.add(lemonade);
        menu.add(burger);

        assertEquals(List.of(lemonade, burger), menu.getItems());
    }

    @Test
    void getItems_returnedList_cannotBeModified() {
        List<MenuItem> items = menu.getItems();

        assertThrows(UnsupportedOperationException.class,
                () -> items.add(factory.createFood("Burger", PRICE, false)));
    }

    @Test
    void getItemsByCategory_returnsOnlyItemsOfThatCategory() {
        Food burger = factory.createFood("Burger", PRICE, false);
        Food pizza = factory.createFood("Pizza", PRICE, false);
        menu.add(burger);
        menu.add(factory.createDrink("Lemonade", PRICE, 330));
        menu.add(pizza);

        assertEquals(List.of(burger, pizza), menu.getItemsByCategory(MenuCategory.FOOD));
    }

    @Test
    void getItemsByCategory_categoryWithoutItems_returnsEmptyList() {
        menu.add(factory.createFood("Burger", PRICE, false));

        assertTrue(menu.getItemsByCategory(MenuCategory.DESSERT).isEmpty());
    }
}
