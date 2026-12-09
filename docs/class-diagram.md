# Class diagram

GitHub renders the diagrams below. Visibility: `+` public, `#` protected, `~` package-private,
`-` private. Getters are left out where they only return a field.

## Domain model

```mermaid
classDiagram
    direction TB

    class Restaurant {
        -Menu menu
        -Map~String, Order~ ordersById
        -List~OrderListener~ listeners
        -int lastOrderNumber
        +addMenuItem(MenuItem item)
        +getMenu() List~MenuItem~
        +openOrder(Customer customer) Order
        +findOrder(String orderId) Order
        +addToOrder(String orderId, String menuItemId, int quantity)
        +removeFromOrder(String orderId, String menuItemId, int quantity)
        +getOrderTotal(String orderId) BigDecimal
        +addOrderListener(OrderListener listener)
        +cancelOrder(String orderId)
        +pay(String orderId, PaymentMethod method, LocalDate paymentDate) Receipt
    }

    class Menu {
        -Map~String, MenuItem~ itemsById
        +add(MenuItem item)
        +findById(String id) MenuItem
        +getItems() List~MenuItem~
        +getItemsByCategory(MenuCategory category) List~MenuItem~
    }

    class MenuItemFactory {
        -Map~MenuCategory, Integer~ lastNumbers
        +createFood(String name, BigDecimal price, boolean vegetarian) Food
        +createDrink(String name, BigDecimal price, int volumeMl) Drink
        +createDessert(String name, BigDecimal price, int calories) Dessert
    }

    class MenuItem {
        <<abstract>>
        -String id
        -String name
        -BigDecimal price
        +getCategory()* MenuCategory
    }
    class Food {
        -boolean vegetarian
    }
    class Drink {
        -int volumeMl
    }
    class Dessert {
        -int calories
    }
    class MenuCategory {
        <<enumeration>>
        FOOD
        DRINK
        DESSERT
    }

    class Customer {
        -String id
        -String name
    }

    class Order {
        -String id
        -Customer customer
        -Map~MenuItem, OrderItem~ lines
        -OrderState state
        -List~OrderListener~ listeners
        +addItem(MenuItem item, int quantity)
        +removeItem(MenuItem item, int quantity)
        +cancel()
        +pay(PaymentMethod method, LocalDate paymentDate) Receipt
        +addListener(OrderListener listener)
        +getStatus() OrderStatus
        +getItems() List~OrderItem~
        +getTotal() BigDecimal
        +isEmpty() boolean
        ~changeState(OrderState newState)
        ~putItem(MenuItem item, int quantity)
        ~takeItem(MenuItem item, int quantity)
    }

    class OrderItem {
        <<record>>
        +MenuItem menuItem
        +int quantity
        +getLineTotal() BigDecimal
    }

    class Receipt {
        <<record>>
        +String orderId
        +Customer customer
        +List~OrderItem~ items
        +BigDecimal total
        +BigDecimal change
        +String paymentDescription
        +LocalDate paymentDate
    }

    class OrderStatus {
        <<enumeration>>
        OPEN
        PAID
        CANCELLED
    }

    class OrderState {
        <<interface>>
        ~status() OrderStatus
        ~addItem(Order order, MenuItem item, int quantity)
        ~removeItem(Order order, MenuItem item, int quantity)
        ~cancel(Order order)
        ~pay(Order order, PaymentMethod method, LocalDate paymentDate) Receipt
    }
    class OpenState
    class PaidState
    class CancelledState

    class OrderListener {
        <<interface>>
        +onStatusChanged(Order order, OrderStatus newStatus)
    }

    class PaymentMethod {
        <<interface>>
        +pay(BigDecimal amount, LocalDate paymentDate) BigDecimal
        +getDescription() String
    }
    class AbstractPaymentMethod {
        <<abstract>>
        +pay(BigDecimal amount, LocalDate paymentDate) BigDecimal
        #charge(BigDecimal amount, LocalDate paymentDate)* BigDecimal
    }
    class CashPayment {
        -BigDecimal cashGiven
    }
    class CreditCardPayment {
        -String cardNumber
        -YearMonth expiry
        +getMaskedNumber() String
    }

    Restaurant *-- Menu
    Restaurant o-- "0..*" Order
    Restaurant ..> OrderListener
    Menu o-- "0..*" MenuItem
    MenuItemFactory ..> MenuItem : creates
    MenuItem <|-- Food
    MenuItem <|-- Drink
    MenuItem <|-- Dessert
    MenuItem ..> MenuCategory

    Order --> "1" Customer
    Order *-- "0..*" OrderItem
    Order --> "1" OrderState
    Order o-- "0..*" OrderListener
    Order ..> PaymentMethod
    Order ..> Receipt : returns
    OrderItem --> "1" MenuItem
    Receipt --> "1..*" OrderItem

    OrderState <|.. OpenState
    OrderState <|.. PaidState
    OrderState <|.. CancelledState
    OrderState ..> OrderStatus

    PaymentMethod <|.. AbstractPaymentMethod
    AbstractPaymentMethod <|-- CashPayment
    AbstractPaymentMethod <|-- CreditCardPayment
```

## Exceptions

```mermaid
classDiagram
    direction TB

    class RuntimeException
    class RestaurantException {
        <<abstract>>
    }
    class PaymentException {
        <<abstract>>
    }

    RuntimeException <|-- RestaurantException
    RestaurantException <|-- InvalidMenuItemException
    RestaurantException <|-- MenuItemNotFoundException
    RestaurantException <|-- InvalidCustomerException
    RestaurantException <|-- InvalidOrderException
    RestaurantException <|-- OrderNotFoundException
    RestaurantException <|-- InvalidQuantityException
    RestaurantException <|-- OrderItemNotFoundException
    RestaurantException <|-- IllegalOrderStateException
    RestaurantException <|-- EmptyOrderException
    RestaurantException <|-- PaymentException
    PaymentException <|-- InvalidPaymentException
    PaymentException <|-- InsufficientCashException
    PaymentException <|-- ExpiredCardException
```
