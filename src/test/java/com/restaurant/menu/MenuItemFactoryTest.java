package com.restaurant.menu;

import com.restaurant.exception.InvalidMenuItemException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuItemFactoryTest {

    private static final BigDecimal PRICE = new BigDecimal("50.00");

    private MenuItemFactory factory;

    @BeforeEach
    void setUp() {
        factory = new MenuItemFactory();
    }

    @Test
    void createFood_firstFood_getsIdFood1() {
        Food food = factory.createFood("Burger", PRICE, false);

        assertEquals("FOOD-1", food.getId());
    }

    @Test
    void createFood_keepsGivenValues() {
        Food food = factory.createFood("Salad", PRICE, true);

        assertEquals("Salad", food.getName());
        assertEquals(PRICE, food.getPrice());
        assertTrue(food.isVegetarian());
    }

    @Test
    void createDrink_keepsGivenVolume() {
        Drink drink = factory.createDrink("Lemonade", PRICE, 330);

        assertEquals(330, drink.getVolumeMl());
    }

    @Test
    void createDessert_keepsGivenCalories() {
        Dessert dessert = factory.createDessert("Baklava", PRICE, 450);

        assertEquals(450, dessert.getCalories());
    }

    @Test
    void create_sameCategoryTwice_assignsIncreasingIds() {
        factory.createDrink("Lemonade", PRICE, 330);
        Drink second = factory.createDrink("Ayran", PRICE, 250);

        assertEquals("DRINK-2", second.getId());
    }

    @Test
    void create_differentCategories_numberIdsSeparately() {
        factory.createFood("Burger", PRICE, false);
        factory.createFood("Pizza", PRICE, false);
        Dessert dessert = factory.createDessert("Baklava", PRICE, 450);

        assertEquals("DESSERT-1", dessert.getId());
    }

    @Test
    void createFood_withInvalidPrice_throwsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class,
                () -> factory.createFood("Burger", BigDecimal.ZERO, false));
    }

    @Test
    void createDrink_withNonPositiveVolume_throwsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class,
                () -> factory.createDrink("Lemonade", PRICE, 0));
    }

    @Test
    void create_afterRejectedItem_doesNotSkipId() {
        assertThrows(InvalidMenuItemException.class,
                () -> factory.createDessert("Baklava", PRICE, -1));

        Dessert dessert = factory.createDessert("Baklava", PRICE, 450);

        assertEquals("DESSERT-1", dessert.getId());
    }

    @Test
    void createDessert_withNegativeCalories_throwsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class,
                () -> factory.createDessert("Baklava", PRICE, -1));
    }

    @Test
    void createDessert_withZeroCalories_isAllowed() {
        assertEquals(0, factory.createDessert("Sugar-free jelly", PRICE, 0).getCalories());
    }

    @Test
    void createDrink_withSmallestVolume_isAllowed() {
        assertEquals(1, factory.createDrink("Espresso shot", PRICE, 1).getVolumeMl());
    }
}
