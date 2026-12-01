package com.restaurant.payment;

import com.restaurant.exception.ExpiredCardException;
import com.restaurant.exception.InvalidPaymentException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Payment by credit card. The card is valid until the last day of its expiry month;
 * a card payment charges the exact amount, so there is never any change.
 */
public class CreditCardPayment extends AbstractPaymentMethod {

    private static final BigDecimal NO_CHANGE = new BigDecimal("0.00");

    private final String cardNumber;
    private final YearMonth expiry;

    public CreditCardPayment(String cardNumber, YearMonth expiry) {
        if (cardNumber == null || !cardNumber.matches("\\d{16}")) {
            throw new InvalidPaymentException("Card number must be 16 digits");
        }
        if (expiry == null) {
            throw new InvalidPaymentException("Card expiry must not be null");
        }
        this.cardNumber = cardNumber;
        this.expiry = expiry;
    }

    @Override
    protected BigDecimal charge(BigDecimal amount, LocalDate paymentDate) {
        if (paymentDate.isAfter(expiry.atEndOfMonth())) {
            throw new ExpiredCardException("Card " + getMaskedNumber() + " expired in " + expiry
                    + " and cannot be used on " + paymentDate);
        }
        return NO_CHANGE;
    }

    @Override
    public String getDescription() {
        return "Credit card " + getMaskedNumber();
    }

    /**
     * Returns the card number with all but the last four digits hidden, for receipts.
     */
    public String getMaskedNumber() {
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }
}
