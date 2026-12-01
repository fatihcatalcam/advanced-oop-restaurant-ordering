package com.restaurant.payment;

import com.restaurant.exception.InsufficientCashException;
import com.restaurant.exception.InvalidPaymentException;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Payment in cash. The customer hands over some cash; it must cover the amount,
 * and the difference is given back as change.
 */
public class CashPayment extends AbstractPaymentMethod {

    private final BigDecimal cashGiven;

    public CashPayment(BigDecimal cashGiven) {
        if (cashGiven == null || cashGiven.signum() <= 0) {
            throw new InvalidPaymentException("Cash given must be greater than zero, but was " + cashGiven);
        }
        this.cashGiven = cashGiven;
    }

    @Override
    protected BigDecimal charge(BigDecimal amount, LocalDate paymentDate) {
        if (cashGiven.compareTo(amount) < 0) {
            throw new InsufficientCashException("Cash given " + cashGiven + " does not cover " + amount);
        }
        return cashGiven.subtract(amount);
    }

    @Override
    public String getDescription() {
        return "Cash";
    }
}
