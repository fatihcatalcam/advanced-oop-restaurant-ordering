package com.restaurant.payment;

import com.restaurant.exception.InvalidPaymentException;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Template Method: checks the rules every payment shares (a positive amount and a
 * payment date) and then lets the subclass apply its own rules in {@link #charge}.
 */
public abstract class AbstractPaymentMethod implements PaymentMethod {

    @Override
    public final BigDecimal pay(BigDecimal amount, LocalDate paymentDate) {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidPaymentException("Payment amount must be greater than zero, but was " + amount);
        }
        if (paymentDate == null) {
            throw new InvalidPaymentException("Payment date must not be null");
        }
        return charge(amount, paymentDate);
    }

    /**
     * Applies the rules of this payment method to a valid amount and date and returns the change.
     */
    protected abstract BigDecimal charge(BigDecimal amount, LocalDate paymentDate);
}
