package com.restaurant.customer;

import com.restaurant.exception.InvalidCustomerException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void create_withBlankId_throwsInvalidCustomerException(String id) {
        assertThrows(InvalidCustomerException.class, () -> new Customer(id, "Ayşe Yılmaz"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void create_withBlankName_throwsInvalidCustomerException(String name) {
        assertThrows(InvalidCustomerException.class, () -> new Customer("C1", name));
    }

    @Test
    void equals_customersWithSameId_areEqual() {
        assertEquals(new Customer("C1", "Ayşe Yılmaz"), new Customer("C1", "Ayşe Demir"));
    }

    @Test
    void equals_customersWithDifferentIds_areNotEqual() {
        assertNotEquals(new Customer("C1", "Ayşe Yılmaz"), new Customer("C2", "Ayşe Yılmaz"));
    }

    @Test
    void create_keepsIdAndName() {
        Customer customer = new Customer("C1", "Ayşe Yılmaz");

        assertEquals("C1 Ayşe Yılmaz", customer.getId() + " " + customer.getName());
    }

    @Test
    void hashCode_customersWithSameId_areEqual() {
        assertEquals(new Customer("C1", "Ayşe Yılmaz").hashCode(), new Customer("C1", "Ayşe Demir").hashCode());
    }

    @Test
    void toString_returnsName() {
        assertEquals("Ayşe Yılmaz", new Customer("C1", "Ayşe Yılmaz").toString());
    }
}
