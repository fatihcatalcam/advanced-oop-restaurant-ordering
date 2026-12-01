package com.restaurant.payment;

import com.restaurant.exception.ExpiredCardException;
import com.restaurant.exception.InvalidPaymentException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreditCardPaymentTest {

    private static final String CARD_NUMBER = "4111111111111111";
    private static final YearMonth EXPIRY = YearMonth.of(2027, 3);
    private static final BigDecimal AMOUNT = new BigDecimal("155.50");

    private final CreditCardPayment card = new CreditCardPayment(CARD_NUMBER, EXPIRY);

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"1234", "41111111111111112", "4111-1111-1111-11", "411111111111111a"})
    void create_withMalformedCardNumber_throwsInvalidPaymentException(String cardNumber) {
        assertThrows(InvalidPaymentException.class, () -> new CreditCardPayment(cardNumber, EXPIRY));
    }

    @Test
    void create_withNullExpiry_throwsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new CreditCardPayment(CARD_NUMBER, null));
    }

    @Test
    void pay_beforeExpiryMonth_returnsZeroChange() {
        assertEquals(new BigDecimal("0.00"), card.pay(AMOUNT, LocalDate.of(2026, 11, 30)));
    }

    @Test
    void pay_onLastDayOfExpiryMonth_returnsZeroChange() {
        assertEquals(new BigDecimal("0.00"), card.pay(AMOUNT, LocalDate.of(2027, 3, 31)));
    }

    @Test
    void pay_afterExpiryMonth_throwsExpiredCardException() {
        assertThrows(ExpiredCardException.class, () -> card.pay(AMOUNT, LocalDate.of(2027, 4, 1)));
    }

    @Test
    void pay_nonPositiveAmount_throwsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class,
                () -> card.pay(BigDecimal.ZERO, LocalDate.of(2026, 11, 30)));
    }

    @Test
    void getMaskedNumber_showsOnlyLastFourDigits() {
        assertEquals("**** **** **** 1111", card.getMaskedNumber());
    }

    @Test
    void getDescription_showsMaskedCardNumber() {
        assertEquals("Credit card **** **** **** 1111", card.getDescription());
    }
}
