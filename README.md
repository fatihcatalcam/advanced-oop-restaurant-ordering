# Restaurant Ordering

Advanced OOP final project. A small domain model for managing the orders of a restaurant:
menu items (food, drinks, desserts), customers, orders, payments and receipts.

There is no main method or user interface. The code runs only through its JUnit tests.

## Requirements

- JDK 21
- Maven 3.9+

## Running the tests

```
mvn test
```

## Example

```java
MenuItemFactory factory = new MenuItemFactory();
Food burger = factory.createFood("Burger", new BigDecimal("120.00"), false);   // id FOOD-1
Drink lemonade = factory.createDrink("Lemonade", new BigDecimal("35.50"), 330); // id DRINK-1

Restaurant restaurant = new Restaurant();
restaurant.addMenuItem(burger);
restaurant.addMenuItem(lemonade);
restaurant.addOrderListener((order, status) -> kitchenScreen.show(order, status));

Order order = restaurant.openOrder(new Customer("C1", "Ayşe Yılmaz")); // id ORDER-1
restaurant.addToOrder(order.getId(), "FOOD-1", 1);
restaurant.addToOrder(order.getId(), "DRINK-1", 2);
restaurant.getMenu();                   // [Burger (120.00), Lemonade (35.50)]
restaurant.getOrderTotal(order.getId()); // 191.00

Receipt receipt = restaurant.pay(order.getId(),
        new CashPayment(new BigDecimal("200.00")), LocalDate.of(2026, 12, 9));
// receipt.total() is 191.00, receipt.change() is 9.00, the order is now PAID
```

## Packages

| Package | Contents |
|---|---|
| `com.restaurant` | `Restaurant`, the entry point for taking orders |
| `com.restaurant.menu` | `MenuItem` and its subclasses `Food`, `Drink`, `Dessert`; `MenuItemFactory`; `Menu` |
| `com.restaurant.customer` | `Customer` |
| `com.restaurant.order` | `Order`, `OrderItem`, the order states, `OrderListener`, `Receipt` |
| `com.restaurant.payment` | `PaymentMethod`, `CashPayment`, `CreditCardPayment` |
| `com.restaurant.exception` | The exception hierarchy |

The class diagram is in [docs/class-diagram.md](docs/class-diagram.md).

## Design patterns

| Pattern | Where | Why |
|---|---|---|
| Factory | `MenuItemFactory` | The only way to create menu items from outside the package. It gives every item a unique id per category (`FOOD-1`, `DRINK-1`). |
| State | `OrderState` with `OpenState`, `PaidState`, `CancelledState` | What an order may do depends on its status. Each state allows only its own operations, so there are no status `if`/`switch` chains in `Order`. |
| Strategy | `PaymentMethod` with `CashPayment`, `CreditCardPayment` | `Order` pays through the interface and does not know how each method works. A new payment method needs no change to `Order`. |
| Template Method | `AbstractPaymentMethod` | The final `pay` method checks the rules every payment shares, then calls `charge` for the rules of each method. |
| Facade | `Restaurant` | Callers work with ids; the restaurant looks up the menu item and the order and passes the call on. |
| Observer | `OrderListener` | Listeners hear about every status change of an order, for example a kitchen screen. |

## Exceptions

Every exception extends the abstract `RestaurantException`, which is unchecked: each one signals a
broken business rule (such as paying an empty order), not a recoverable problem like I/O. Methods
never return `null`; they throw a specific exception instead.

```
RestaurantException (abstract, unchecked)
├── InvalidMenuItemException
├── MenuItemNotFoundException
├── InvalidCustomerException
├── InvalidOrderException
├── OrderNotFoundException
├── InvalidQuantityException
├── OrderItemNotFoundException
├── IllegalOrderStateException
├── EmptyOrderException
└── PaymentException (abstract)
    ├── InvalidPaymentException
    ├── InsufficientCashException
    └── ExpiredCardException
```

## SOLID

- **Single responsibility:** `Menu` stores items, `Order` holds the lines, each state decides what is
  allowed, each payment method applies its own rules, and `Restaurant` only finds objects and passes
  calls on.
- **Open/closed:** a new payment method, order state or listener is a new class; existing classes do
  not change.
- **Liskov substitution:** every `PaymentMethod` and every `MenuItem` subclass can be used wherever
  its parent type is expected, and keeps the parent's rules.
- **Interface segregation:** `PaymentMethod` and `OrderListener` are small interfaces with only what
  their callers need.
- **Dependency inversion:** `Order` depends on the `PaymentMethod` and `OrderListener` interfaces, not
  on concrete classes.

## Tests

- Every public method is tested in both a success case and a failure case.
- Every custom exception is thrown in at least one test.
- Each test checks one behavior and is named after it: `method_condition_expectedResult`.
- Methods that depend on a date take it as a parameter and never read the system clock, so the
  tests are repeatable.
- The tests use no mocking library; where a test needs a stand-in, it is a small hand-written class.
