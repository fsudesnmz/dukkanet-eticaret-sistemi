# 2. UML Diyagramları (Mermaid)

Bu dokümandaki tüm diyagramlar `com.klu.ecommerce` paketindeki gerçek sınıflar, MySQL tabloları ve çalışma zamanı akışlarıyla birebir tutarlıdır.

---

## 2.1. Use-Case Diagram (Kullanım Senaryosu Diyagramı)

```mermaid
flowchart LR
    Guest["Ziyaretçi"]
    Customer["Müşteri (CUSTOMER)"]
    Admin["Yönetici (ADMIN)"]

    subgraph Sistem["PRJ-5 E-Ticaret ve Sipariş Yönetim Sistemi"]
        UC1(("Ürün Arama ve Filtreleme"))
        UC2(("Ürün Detayı ve Yorumları Görüntüleme"))
        UC3(("Kayıt Olma / Giriş Yapma"))
        UC4(("Profil ve Adres Güncelleme"))
        UC5(("Sepet Yönetimi"))
        UC6(("Sipariş Oluşturma ve Ödeme Simülasyonu"))
        UC7(("Sipariş Takibi ve İptal Etme"))
        UC8(("Ürün Değerlendirme / Yorum Yazma"))
        UC9(("Bildirimleri Görüntüleme"))
        UC10(("Kategori CRUD"))
        UC11(("Ürün CRUD, Aktif/Pasif ve Stok Yönetimi"))
        UC12(("Sipariş Filtreleme ve Durum Güncelleme"))
        UC13(("Sistem Kuralları ve Observer Logları"))
    end

    Guest --> UC1
    Guest --> UC2
    Guest --> UC3

    Customer --> UC1
    Customer --> UC2
    Customer --> UC3
    Customer --> UC4
    Customer --> UC5
    Customer --> UC6
    Customer --> UC7
    Customer --> UC8
    Customer --> UC9

    Admin --> UC3
    Admin --> UC10
    Admin --> UC11
    Admin --> UC12
    Admin --> UC13
```

---

## 2.2. ER Diagram (Varlık-İlişki Diyagramı — MySQL `ecommerce_prj5`)

```mermaid
erDiagram
    USERS ||--o| CUSTOMERS : "id (JOINED PK/FK)"
    USERS ||--o| ADMINS : "id (JOINED PK/FK)"
    USERS ||--o{ USER_NOTIFICATIONS : "user_id"
    CUSTOMERS ||--|| CARTS : "customer_id"
    CUSTOMERS ||--o{ ORDERS : "customer_id"
    CUSTOMERS ||--o{ PRODUCT_REVIEWS : "customer_id"
    CATEGORIES ||--o{ PRODUCTS : "category_id"
    CARTS ||--o{ CART_ITEMS : "cart_id"
    PRODUCTS ||--o{ CART_ITEMS : "product_id"
    PRODUCTS ||--o{ ORDER_ITEMS : "product_id"
    PRODUCTS ||--o{ PRODUCT_REVIEWS : "product_id"
    ORDERS ||--o{ ORDER_ITEMS : "order_id"
    ORDERS ||--o{ ORDER_EVENT_LOGS : "order_id"

    USERS {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR full_name
        VARCHAR phone
        VARCHAR role
        TINYINT active
        DATETIME created_at
        DATETIME updated_at
    }
    CUSTOMERS {
        BIGINT id PK,FK
        VARCHAR default_address
        VARCHAR city
        INT loyalty_points
        DECIMAL total_spent
    }
    ADMINS {
        BIGINT id PK,FK
        VARCHAR department
        VARCHAR employee_code UK
        VARCHAR access_level
    }
    CATEGORIES {
        BIGINT id PK
        VARCHAR name UK
        VARCHAR description
        TINYINT active
        DATETIME created_at
        DATETIME updated_at
    }
    PRODUCTS {
        BIGINT id PK
        VARCHAR name
        VARCHAR sku UK
        TEXT description
        DECIMAL price
        INT stock_quantity
        TINYINT active
        VARCHAR image_url
        BIGINT category_id FK
        DATETIME created_at
        DATETIME updated_at
    }
    CARTS {
        BIGINT id PK
        BIGINT customer_id UK,FK
        DATETIME created_at
        DATETIME updated_at
    }
    CART_ITEMS {
        BIGINT id PK
        BIGINT cart_id FK
        BIGINT product_id FK
        INT quantity
        DATETIME created_at
        DATETIME updated_at
    }
    ORDERS {
        BIGINT id PK
        VARCHAR order_number UK
        BIGINT customer_id FK
        VARCHAR status
        VARCHAR payment_method
        VARCHAR payment_reference
        VARCHAR shipping_address
        VARCHAR shipping_city
        VARCHAR customer_note
        DECIMAL subtotal_amount
        DECIMAL discount_amount
        DECIMAL shipping_fee
        DECIMAL total_amount
        VARCHAR applied_strategy
        DATETIME order_date
        DATETIME created_at
        DATETIME updated_at
    }
    ORDER_ITEMS {
        BIGINT id PK
        BIGINT order_id FK
        BIGINT product_id FK
        VARCHAR product_name_snapshot
        DECIMAL unit_price
        INT quantity
        DECIMAL line_total
        DATETIME created_at
        DATETIME updated_at
    }
    PRODUCT_REVIEWS {
        BIGINT id PK
        BIGINT product_id FK
        BIGINT customer_id FK
        INT rating
        VARCHAR comment
        DATETIME created_at
        DATETIME updated_at
    }
    ORDER_EVENT_LOGS {
        BIGINT id PK
        BIGINT order_id FK
        VARCHAR event_type
        VARCHAR actor_username
        VARCHAR message
        DATETIME created_at
        DATETIME updated_at
    }
    USER_NOTIFICATIONS {
        BIGINT id PK
        BIGINT user_id FK
        BIGINT order_id
        VARCHAR title
        VARCHAR message
        TINYINT is_read
        DATETIME created_at
        DATETIME updated_at
    }
    SYSTEM_SETTINGS {
        BIGINT id PK
        VARCHAR setting_key UK
        DECIMAL free_shipping_threshold
        DECIMAL standard_shipping_fee
        DECIMAL vip_discount_rate
        INT low_stock_threshold
        INT max_quantity_per_item
        DATETIME created_at
        DATETIME updated_at
    }
```

---

## 2.3. Class Diagram (Abstract Class'lar ve Tasarım Desenleri)

```mermaid
classDiagram
    class BaseEntity {
        <<abstract>>
        -Long id
        -LocalDateTime createdAt
        -LocalDateTime updatedAt
        +getEntityLabel()* String
        +getAuditSummary() String
    }

    class BaseUser {
        <<abstract>>
        -String username
        -String email
        -String passwordHash
        -String fullName
        -String phone
        -Role role
        -boolean active
        +getDashboardPath()* String
        +getRoleDisplayName()* String
        +canManageCatalog()* boolean
        +canPlaceOrder()* boolean
        +updateContactInfo(fullName, phone) void
        +activate() void
        +deactivate() void
    }

    class CustomerUser {
        -String defaultAddress
        -String city
        -int loyaltyPoints
        -BigDecimal totalSpent
        +isVipCustomer() boolean
        +registerOrderSpend(total) void
        +revertOrderSpend(total) void
    }

    class AdminUser {
        -String department
        -String employeeCode
        -String accessLevel
    }

    class SystemSetting {
        -String settingKey
        -BigDecimal freeShippingThreshold
        -BigDecimal standardShippingFee
        -BigDecimal vipDiscountRate
        -int lowStockThreshold
        -int maxQuantityPerItem
        +getEntityLabel() String
    }

    BaseEntity <|-- BaseUser
    BaseEntity <|-- SystemSetting
    BaseUser <|-- CustomerUser
    BaseUser <|-- AdminUser

    class UserFactory {
        <<Factory>>
        +createCustomer(...) CustomerUser
        +createAdmin(...) AdminUser
    }
    UserFactory ..> CustomerUser : creates
    UserFactory ..> AdminUser : creates

    class Order {
        -String orderNumber
        -OrderStatus status
        -PaymentMethod paymentMethod
        -String paymentReference
        -String shippingAddress
        -String shippingCity
        -String customerNote
        -BigDecimal totalAmount
        +resolveState() OrderState
        +transitionTo(targetStatus) void
        +canCustomerCancel() boolean
        +getAllowedNextStatuses() List~OrderStatus~
    }
    BaseEntity <|-- Order
    CustomerUser "1" --> "0..*" Order : places

    class OrderState {
        <<interface>>
        +getStatus() OrderStatus
        +allowedNextStatuses() List~OrderStatus~
        +canCustomerCancel() boolean
        +getCustomerHint() String
        +transitionTo(order, targetStatus) void
    }
    class OrderStateRegistry {
        +getState(OrderStatus)$ OrderState
    }
    class CreatedState
    class ConfirmedState
    class PreparingState
    class ShippedState
    class DeliveredState
    class CancelledState

    OrderState <|.. CreatedState
    OrderState <|.. ConfirmedState
    OrderState <|.. PreparingState
    OrderState <|.. ShippedState
    OrderState <|.. DeliveredState
    OrderState <|.. CancelledState
    OrderStateRegistry o-- OrderState
    Order ..> OrderStateRegistry : resolves state via
    Order --> OrderState : delegates state behavior

    class SystemRuleManager {
        <<Singleton>>
        -static volatile SystemRuleManager instance
        -BigDecimal freeShippingThreshold
        -BigDecimal standardShippingFee
        -BigDecimal vipDiscountRate
        -int lowStockThreshold
        -int maxQuantityPerItem
        +getInstance()$ SystemRuleManager
        +updateRules(...) void
        +generateOrderNumber() String
    }

    class SystemRulePersistenceService {
        +loadOrInitializeRules() void
        +updateAndPersistRules(...) SystemSetting
    }
    SystemRulePersistenceService --> SystemRuleManager : hydrates and updates
    SystemRulePersistenceService --> SystemSetting : persists

    class PaymentProcessorFactory {
        <<Factory>>
        +createProcessor(PaymentMethod) PaymentProcessor
    }
    class PaymentProcessor {
        <<interface>>
        +process(orderNumber, amount) PaymentResult
        +getChannelName() String
    }
    class CreditCardPaymentProcessor
    class BankTransferPaymentProcessor
    class CashOnDeliveryPaymentProcessor

    PaymentProcessor <|.. CreditCardPaymentProcessor
    PaymentProcessor <|.. BankTransferPaymentProcessor
    PaymentProcessor <|.. CashOnDeliveryPaymentProcessor
    PaymentProcessorFactory ..> CreditCardPaymentProcessor : creates
    PaymentProcessorFactory ..> BankTransferPaymentProcessor : creates
    PaymentProcessorFactory ..> CashOnDeliveryPaymentProcessor : creates

    class PricingStrategySelector {
        -List~PricingStrategy~ strategies
        +evaluate(customer, subtotal) PricingBreakdown
    }
    class PricingStrategy {
        <<interface>>
        +isApplicable(customer, subtotal) boolean
        +calculate(customer, subtotal) PricingBreakdown
        +getStrategyName() String
    }
    class StandardPricingStrategy
    class FreeShippingOverThresholdStrategy
    class VipLoyaltyDiscountStrategy

    PricingStrategy <|.. StandardPricingStrategy
    PricingStrategy <|.. FreeShippingOverThresholdStrategy
    PricingStrategy <|.. VipLoyaltyDiscountStrategy
    PricingStrategySelector o-- PricingStrategy
    StandardPricingStrategy ..> SystemRuleManager : reads rules
    FreeShippingOverThresholdStrategy ..> SystemRuleManager : reads threshold
    VipLoyaltyDiscountStrategy ..> SystemRuleManager : reads rate

    class OrderEventPublisher {
        -List~OrderObserver~ observers
        +registerObserver(OrderObserver) void
        +removeObserver(OrderObserver) void
        +publish(OrderEvent) void
    }
    class OrderObserver {
        <<interface>>
        +onOrderEvent(OrderEvent) void
    }
    class AbstractOrderObserver {
        <<abstract>>
        +onOrderEvent(OrderEvent) void
        #supports(OrderEvent) boolean
        #formatMessage(OrderEvent) String
        #handleEvent(event, message)* void
    }
    OrderObserver <|.. AbstractOrderObserver
    OrderEventPublisher o-- OrderObserver
    AbstractOrderObserver <|-- DatabaseAuditObserver
    AbstractOrderObserver <|-- CustomerNotificationObserver
    AbstractOrderObserver <|-- StockAlertObserver
    StockAlertObserver ..> SystemRuleManager : reads lowStockThreshold

    class ProductFilterCriteria {
        <<Builder>>
        -String keyword
        -Long categoryId
        -BigDecimal minPrice
        -BigDecimal maxPrice
        -boolean onlyActive
        +builder()$ Builder
    }

    class OrderFilterCriteria {
        <<Builder>>
        -String customerQuery
        -OrderStatus status
        -LocalDate startDate
        -LocalDate endDate
        +builder()$ Builder
    }
```

---

## 2.4. Sequence Diagram (Sepetten Sipariş Oluşturma Akışı)

```mermaid
sequenceDiagram
    actor M as Müşteri
    participant OC as OrderController
    participant OS as OrderService
    participant PS as PricingStrategySelector
    participant SRM as SystemRuleManager (Singleton)
    participant PPF as PaymentProcessorFactory
    participant PR as ProductRepository
    participant OR as OrderRepository
    participant OEP as OrderEventPublisher (Observer)

    M->>OC: POST /orders/create (adres, ödeme yöntemi)
    OC->>OS: placeOrder(customerId, request)
    OS->>PR: findByIdForUpdate (PESSIMISTIC_WRITE) ile stok & aktiflik kontrolü
    alt Stok Yetersiz
        PR-->>OS: stock < requested
        OS-->>OC: InsufficientStockException
        OC-->>M: Anlaşılır stok yetersiz hata mesajı
    else Stok Uygun
        OS->>PS: evaluate(customer, subtotal)
        PS-->>OS: PricingBreakdown (indirim + kargo + toplam)
        OS->>SRM: getInstance().generateOrderNumber()
        SRM-->>OS: "KLU-20261213-XXXXXX"
        OS->>PPF: createProcessor(paymentMethod)
        PPF-->>OS: PaymentProcessor
        OS->>PPF: processor.process(orderNumber, totalAmount)
        OS->>PR: Stok düşümü (product.decreaseStock) & kaydet
        OS->>OR: save(Order) & sepeti temizle
        OS->>OEP: publish(OrderEvent.ORDER_CREATED)
        OEP->>OEP: DatabaseAuditObserver -> DB Log
        OEP->>OEP: CustomerNotificationObserver -> Müşteri Bildirimi
        OEP->>OEP: StockAlertObserver -> Düşük Stok Kontrolü
        OS-->>OC: Saved Order
        OC-->>M: Redirect /orders/{id} (Başarı mesajı)
    end
```
