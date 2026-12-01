package com.restaurant.payment;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Strategy pattern: a way of paying for an order. Each payment method applies its
 * own rules; the order only knows this interface.
 */
public interface PaymentMethod {

    /**
     * Pays the given amount on the given date and returns the change to give back
     * to the customer. The date is passed in so the rules never depend on the system clock.
     */
    BigDecimal pay(BigDecimal amount, LocalDate paymentDate);

    /**
     * Returns how the payment is shown on a receipt, for example "Cash".
     */
    String getDescription();
}
