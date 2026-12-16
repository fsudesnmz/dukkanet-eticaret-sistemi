# 3. Abstract Class'lar ve Tasarım Desenleri Analizi

Bu doküman, projede kullanılan **3 Abstract Class** ve **6 Tasarım Deseninin** amacını, bulunduğu sınıfları, sağladığı mimari faydaları ve **kullanılmasaydı ortaya çıkacak sorunları** açıklar.

---

## 3.1. Abstract Class Yapıları

### 1. `BaseEntity` (`com.klu.ecommerce.model.BaseEntity`)
- **Somut Alt Sınıflar:** `BaseUser`, `Category`, `Product`, `Cart`, `CartItem`, `Order`, `OrderItem`, `ProductReview`, `OrderEventLog`, `UserNotification`, `SystemSetting`
- **Ortak Alan & Davranışlar:** Tüm kalıcı JPA varlıkları için `id`, `createdAt`, `updatedAt` alanlarını, `@PrePersist` / `@PreUpdate` otomatik tarih damgalama davranışını, soyut `getEntityLabel()` metodunu ve ortak `getAuditSummary()` metodunu tanımlar.
- **Faydası:** 11 farklı varlık sınıfında tarih ve kimlik yönetim kodlarının tekrarını önler.

### 2. `BaseUser` (`com.klu.ecommerce.model.BaseUser`)
- **Somut Alt Sınıflar:** `CustomerUser`, `AdminUser`
- **Ortak Alan & Davranışlar:** `username`, `email`, `passwordHash`, `fullName`, `phone`, `role`, `active` alanları; `updateContactInfo()`, `activate()`, `deactivate()` somut metotları; `getDashboardPath()`, `getRoleDisplayName()`, `canManageCatalog()`, `canPlaceOrder()` soyut metotları.
- **Veritabanı Eşleşmesi:** `@Inheritance(strategy = InheritanceType.JOINED)` ile MySQL'de `users`, `customers`, `admins` ilişkisel tablolarına normalize şekilde ayrılır.
- **Faydası:** Kimlik doğrulama (`CustomUserDetailsService`) tüm kullanıcıları tek `BaseUser` tipi üzerinden yönetirken, rol bazlı yönlendirme ve yetki davranışları polimorfik olarak alt sınıflardan gelir.

### 3. `AbstractOrderObserver` (`com.klu.ecommerce.pattern.observer.AbstractOrderObserver`)
- **Somut Alt Sınıflar:** `DatabaseAuditObserver`, `CustomerNotificationObserver`, `StockAlertObserver`
- **Ortak Davranış:** `onOrderEvent` akışında `supports(event)` filtrelemesi ve `formatMessage(event)` standart mesaj biçimlendirmesini şablon olarak sunar; somut sınıflar yalnızca `handleEvent(event, formattedMessage)` adımını uygular.

---

## 3.2. Uygulanan 6 Tasarım Deseni

### 1. Singleton — `SystemRuleManager`
- **Sınıflar:** `com.klu.ecommerce.pattern.singleton.SystemRuleManager` (Spring'den bağımsız saf Java Singleton), kalıcılık köprüsü olarak `SystemSetting`, `SystemSettingRepository`, `SystemRulePersistenceService` ve `SystemRuleInitializer`
- **Amacı:** Ücretsiz kargo eşiği (`1500.00 TL`), standart kargo ücreti (`59.90 TL`), VIP indirim oranı (`%10`), düşük stok uyarı eşiği (`5`), maksimum sepet kalem adedi (`20`) ve benzersiz sipariş numarası üretimini uygulama genelinde **tek örnek** üzerinden senkronize (`synchronized`, double-checked locking) yönetmek. Yönetici panelinden güncellenen kurallar `SystemRulePersistenceService` aracılığıyla MySQL `system_settings` tablosuna kalıcı olarak kaydedilir ve uygulama açılışında `SystemRuleInitializer` tarafından veritabanından yüklenir.
- **Kullanılmasaydı Ne Olurdu?** Kargo eşiği ve stok sınırı `OrderService`, `CartService`, `StockAlertObserver`, `HomeController` içinde sabit (hard-coded) değerler olarak dağınık kalır; yönetici panelinden güncellendiğinde bileşenler arası tutarsızlık oluşurdu.

### 2. Factory Method — `PaymentProcessorFactory` (ve `UserFactory`)
- **Sınıflar:** `PaymentProcessor`, `CreditCardPaymentProcessor`, `BankTransferPaymentProcessor`, `CashOnDeliveryPaymentProcessor`, `PaymentProcessorFactory`, `UserFactory`
- **Amacı:** Müşterinin seçtiği `PaymentMethod` değerine göre uygun `PaymentProcessor` nesnesinin yaratılmasını ve kapıda ödeme üst limiti (15.000 TL) gibi kanala özgü kuralların kapsüllenmesini sağlamak.
- **Kullanılmasaydı Ne Olurdu?** `OrderService` içinde `new CreditCardPaymentProcessor()`, `new BankTransferPaymentProcessor()` şeklinde somut sınıflara sıkı bağımlılık ve `if-else` blokları oluşur; yeni bir ödeme yöntemi (ör. Cüzdan/QR) eklendiğinde servis kodu değiştirilmek zorunda kalırdı (Open-Closed ihlali).

### 3. Observer — `OrderEventPublisher` & Gözlemciler
- **Sınıflar:** `OrderEvent`, `OrderEventType`, `OrderObserver`, `AbstractOrderObserver`, `OrderEventPublisher`, `DatabaseAuditObserver`, `CustomerNotificationObserver`, `StockAlertObserver`
- **Amacı:** Sipariş oluşturma, durum güncelleme veya iptal olaylarında `OrderService`'in loglama, müşteri bildirimi ve düşük stok uyarısı yan etkilerinden haberdar olmadan ilgili bileşenleri bilgilendirmesini sağlamak.
- **Kullanılmasaydı Ne Olurdu?** `OrderService` metotları hem `OrderEventLogRepository`, hem `UserNotificationRepository`, hem de stok uyarı mantığını doğrudan çağırmak zorunda kalır; servis katmanı şişer ve yeni bir bildirim kanalı (ör. e-posta/SMS) eklemek ana sipariş akışını riske atardı.

### 4. State — `OrderState` Hiyerarşisi
- **Sınıflar:** `OrderState`, `OrderStateRegistry`, `CreatedState`, `ConfirmedState`, `PreparingState`, `ShippedState`, `DeliveredState`, `CancelledState`
- **Amacı:** Siparişin mevcut durumuna (`Oluşturuldu`, `Onaylandı`, `Hazırlanıyor`, `Kargoya Verildi`, `Teslim Edildi`, `İptal Edildi`) göre geçerli sonraki durumları, müşteri iptal edebilme yetkisini ve terminal durum kısıtlarını her durumun kendi sınıfında yönetmek.
- **Kullanılmasaydı Ne Olurdu?** Tüm durum geçişleri tek bir dev `if-else` / `switch` bloğunda toplanır; özellikle `Teslim Edildi` veya `İptal Edildi` durumlarının yanlışlıkla değiştirilmesini engelleyen kurallar kolayca bozulabilir ve bakımı zorlaşırdı.

### 5. Strategy — `PricingStrategy` Hiyerarşisi (Ek Desen #1)
- **Sınıflar:** `PricingStrategy`, `PricingBreakdown`, `StandardPricingStrategy`, `FreeShippingOverThresholdStrategy`, `VipLoyaltyDiscountStrategy`, `PricingStrategySelector`
- **Amacı:** Sepet tutarı ve müşteri segmentine (VIP sadakat puanı, ücretsiz kargo eşiği, standart kargo) göre toplam tutar hesaplama algoritmasını izole edip dinamik seçilebilir hale getirmek.
- **Kullanılmasaydı Ne Olurdu?** Sepet ekranı (`CartService`) ve sipariş oluşturma ekranı (`OrderService`) farklı ya da tekrarlı kargo/indirim hesapları yapar; yeni kampanya stratejisi eklemek mevcut hesaplamaları bozabilirdi.

### 6. Builder — `ProductFilterCriteria` & `OrderFilterCriteria` (Ek Desen #2)
- **Sınıflar:** `ProductFilterCriteria`, `OrderFilterCriteria`, `ProductSpecifications`, `OrderSpecifications`
- **Amacı:** Çok sayıda opsiyonel arama/filtreleme parametresini (anahtar kelime, kategori, min/max fiyat, müşteri sorgusu, durum, başlangıç/bitiş tarihi) okunabilir, doğrulanmış (ör. `minPrice > maxPrice` veya `startDate > endDate` engeli) ve değişmez (immutable) sorgu nesnelerine dönüştürmek.
- **Kullanılmasaydı Ne Olurdu?** Servis ve repository metotları 5-6 parametreli uzun imzalara sahip olur (`search(String, Long, BigDecimal, BigDecimal, boolean)`), `null` parametre sırası hataları ve tutarsız doğrulamalar ortaya çıkardı.
