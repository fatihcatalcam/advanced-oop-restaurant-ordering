package com.restaurant.order;

import com.restaurant.customer.Customer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * The record of a paid order: what was ordered, what it cost, how it was paid and
 * the change given back. Immutable, so it cannot be changed after payment.
 */
public record Receipt(String orderId, Customer customer, List<OrderItem> items, BigDecimal total,
                      BigDecimal change, String paymentDescription, LocalDate paymentDate) {

    public Receipt {
        items = List.copyOf(items);
    }
}
