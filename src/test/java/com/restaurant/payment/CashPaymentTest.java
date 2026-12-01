package com.restaurant.payment;

import com.restaurant.exception.InsufficientCashException;
import com.restaurant.exception.InvalidPaymentException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CashPaymentTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 30);

    @Test
    void create_withNullCashGiven_throwsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new CashPayment(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-10.00"})
    void create_withNonPositiveCashGiven_throwsInvalidPaymentException(String cashGiven) {
        assertThrows(InvalidPaymentException.class, () -> new CashPayment(new BigDecimal(cashGiven)));
    }

    @Test
    void pay_exactAmount_returnsZeroChange() {
        CashPayment cash = new CashPayment(new BigDecimal("155.50"));

        assertEquals(new BigDecimal("0.00"), cash.pay(new BigDecimal("155.50"), TODAY));
    }

    @Test
    void pay_moreCashThanAmount_returnsChange() {
        CashPayment cash = new CashPayment(new BigDecimal("200.00"));

        assertEquals(new BigDecimal("44.50"), cash.pay(new BigDecimal("155.50"), TODAY));
    }

    @Test
    void pay_lessCashThanAmount_throwsInsufficientCashException() {
        CashPayment cash = new CashPayment(new BigDecimal("100.00"));

        assertThrows(InsufficientCashException.class, () -> cash.pay(new BigDecimal("155.50"), TODAY));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.00", "-5.00"})
    void pay_nonPositiveAmount_throwsInvalidPaymentException(String amount) {
        CashPayment cash = new CashPayment(new BigDecimal("100.00"));

        assertThrows(InvalidPaymentException.class, () -> cash.pay(new BigDecimal(amount), TODAY));
    }

    @Test
    void pay_nullAmount_throwsInvalidPaymentException() {
        CashPayment cash = new CashPayment(new BigDecimal("100.00"));

        assertThrows(InvalidPaymentException.class, () -> cash.pay(null, TODAY));
    }

    @Test
    void pay_nullDate_throwsInvalidPaymentException() {
        CashPayment cash = new CashPayment(new BigDecimal("100.00"));

        assertThrows(InvalidPaymentException.class, () -> cash.pay(new BigDecimal("50.00"), null));
    }

    @Test
    void getDescription_returnsCash() {
        assertEquals("Cash", new CashPayment(new BigDecimal("100.00")).getDescription());
    }
}
