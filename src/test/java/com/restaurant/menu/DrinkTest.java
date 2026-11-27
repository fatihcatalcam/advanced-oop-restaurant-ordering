package com.restaurant.menu;

import com.restaurant.exception.InvalidMenuItemException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DrinkTest {

    private static final BigDecimal PRICE = new BigDecimal("35.00");

    @Test
    void getCategory_returnsDrink() {
        Drink drink = new Drink("D1", "Lemonade", PRICE, 330);

        assertEquals(MenuCategory.DRINK, drink.getCategory());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -330})
    void create_withNonPositiveVolume_throwsInvalidMenuItemException(int volumeMl) {
        assertThrows(InvalidMenuItemException.class,
                () -> new Drink("D1", "Lemonade", PRICE, volumeMl));
    }
}
