package com.restaurant.customer;

import com.restaurant.exception.InvalidCustomerException;

import java.util.Objects;

/**
 * A customer of the restaurant. Two customers are equal when they have the same id.
 */
public class Customer {

    private final String id;
    private final String name;

    public Customer(String id, String name) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidCustomerException("Customer " + field + " must not be blank");
        }
        return value;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Customer customer)) {
            return false;
        }
        return id.equals(customer.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name;
    }
}
