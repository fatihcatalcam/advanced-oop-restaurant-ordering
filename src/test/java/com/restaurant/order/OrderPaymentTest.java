package com.restaurant.order;

import com.restaurant.customer.Customer;
import com.restaurant.exception.EmptyOrderException;
import com.restaurant.exception.ExpiredCardException;
import com.restaurant.exception.IllegalOrderStateException;
import com.restaurant.exception.InsufficientCashException;
import com.restaurant.exception.InvalidPaymentException;
import com.restaurant.menu.Drink;
import com.restaurant.menu.Food;
import com.restaurant.menu.MenuItemFactory;
import com.restaurant.payment.CashPayment;
import com.restaurant.payment.CreditCardPayment;
import com.restaurant.payment.PaymentMethod;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests paying for an order: the order total is charged with a payment method,
 * the order becomes PAID and a receipt is returned.
 */
class OrderPaymentTest {

    private static final LocalDate PAY_DATE = LocalDate.of(2026, 12, 1);
    private static final Customer CUSTOMER = new Customer("C1", "Ayşe Yılmaz");

    private final MenuItemFactory factory = new MenuItemFactory();
    private final Food burger = factory.createFood("Burger", new BigDecimal("120.00"), false);
    private final Drink lemonade = factory.createDrink("Lemonade", new BigDecimal("35.50"), 330);

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order("ORDER-1", CUSTOMER);
        order.addItem(burger, 1);
        order.addItem(lemonade, 1);
    }

    @Test
    void pay_withEnoughCash_marksOrderPaid() {
        order.pay(new CashPayment(new BigDecimal("200.00")), PAY_DATE);

        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    @Test
    void pay_withEnoughCash_receiptShowsChange() {
        Receipt receipt = order.pay(new CashPayment(new BigDecimal("200.00")), PAY_DATE);

        assertEquals(new BigDecimal("44.50"), receipt.change());
    }

    @Test
    void pay_receiptCopiesOrderDetails() {
        Receipt receipt = order.pay(new CashPayment(new BigDecimal("200.00")), PAY_DATE);

        assertEquals(new Receipt("ORDER-1", CUSTOMER,
                        List.of(new OrderItem(burger, 1), new OrderItem(lemonade, 1)),
                        new BigDecimal("155.50"), new BigDecimal("44.50"), "Cash", PAY_DATE),
                receipt);
    }

    @Test
    void pay_receiptItems_cannotBeModified() {
        Receipt receipt = order.pay(new CashPayment(new BigDecimal("200.00")), PAY_DATE);

        assertThrows(UnsupportedOperationException.class,
                () -> receipt.items().add(new OrderItem(burger, 1)));
    }

    @Test
    void pay_withExactCash_receiptShowsZeroChange() {
        Receipt receipt = order.pay(new CashPayment(new BigDecimal("155.50")), PAY_DATE);

        assertEquals(new BigDecimal("0.00"), receipt.change());
    }

    @Test
    void pay_byCard_receiptShowsMaskedCardNumber() {
        CreditCardPayment card = new CreditCardPayment("4111111111111111", YearMonth.of(2027, 3));

        Receipt receipt = order.pay(card, PAY_DATE);

        assertEquals("Credit card **** **** **** 1111", receipt.paymentDescription());
    }

    @Test
    void pay_emptyOrder_throwsEmptyOrderException() {
        Order empty = new Order("ORDER-2", CUSTOMER);

        assertThrows(EmptyOrderException.class,
                () -> empty.pay(new CashPayment(new BigDecimal("200.00")), PAY_DATE));
    }

    @Test
    void pay_emptyOrder_leavesOrderOpen() {
        Order empty = new Order("ORDER-2", CUSTOMER);

        assertThrows(EmptyOrderException.class,
                () -> empty.pay(new CashPayment(new BigDecimal("200.00")), PAY_DATE));
        assertEquals(OrderStatus.OPEN, empty.getStatus());
    }

    @Test
    void pay_withInsufficientCash_throwsInsufficientCashException() {
        assertThrows(InsufficientCashException.class,
                () -> order.pay(new CashPayment(new BigDecimal("100.00")), PAY_DATE));
    }

    @Test
    void pay_withInsufficientCash_leavesOrderOpen() {
        assertThrows(InsufficientCashException.class,
                () -> order.pay(new CashPayment(new BigDecimal("100.00")), PAY_DATE));
        assertEquals(OrderStatus.OPEN, order.getStatus());
    }

    @Test
    void pay_withExpiredCard_leavesOrderOpen() {
        CreditCardPayment expired = new CreditCardPayment("4111111111111111", YearMonth.of(2026, 11));

        assertThrows(ExpiredCardException.class, () -> order.pay(expired, PAY_DATE));
        assertEquals(OrderStatus.OPEN, order.getStatus());
    }

    @Test
    void pay_nullPaymentMethod_throwsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> order.pay(null, PAY_DATE));
    }

    @Test
    void pay_cancelledOrder_doesNotChargePaymentMethod() {
        CountingPaymentMethod method = new CountingPaymentMethod();
        order.cancel();

        assertThrows(IllegalOrderStateException.class, () -> order.pay(method, PAY_DATE));
        assertEquals(0, method.charges);
    }

    /**
     * A hand-written test double that only counts how often it was charged.
     */
    private static class CountingPaymentMethod implements PaymentMethod {

        private int charges;

        @Override
        public BigDecimal pay(BigDecimal amount, LocalDate paymentDate) {
            charges++;
            return BigDecimal.ZERO;
        }

        @Override
        public String getDescription() {
            return "Counting";
        }
    }
}
