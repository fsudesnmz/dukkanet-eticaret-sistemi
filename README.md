# Dükkanet — E-Ticaret ve Sipariş Yönetim Sistemi

**Kırklareli Üniversitesi Mühendislik Fakültesi — Yazılım Mühendisliği Bölümü**  
*Yazılım Mimarisi ve Tasarımı Dersi Dönem Projesi*

---

## 1. Projenin Amacı ve Kapsamı
Bu proje; müşterilerin ürünleri inceleyip sepete ekleyebildiği, güvenli ödeme simülasyonuyla sipariş oluşturabildiği ve sipariş durumlarını adım adım takip edebildiği; yöneticilerin ise kategori, ürün, stok ve sipariş yaşam döngüsünü rol bazlı yetkilendirme altında yönetebildiği **Java (Spring Boot) + MySQL** tabanlı kalıcı bir web uygulamasıdır.

### Temel Özellikler
- **Müşteri İşlemleri:** Kayıt olma, giriş yapma, profil ve teslimat adresi güncelleme, ürün arama/filtreleme (ad, kategori, fiyat aralığı), ürün detayı ve değerlendirme yorumları, kalıcı sepet yönetimi (ekleme, adet güncelleme, çıkarma), teslimat adresi ve ödeme yöntemi ile sipariş oluşturma, sipariş listeleme/takip ve kargolanmamış siparişleri iptal etme, uygulama içi sipariş bildirimleri.
- **Yönetici İşlemleri:** Yönetici girişi ve genel bakış paneli, kategori CRUD, ürün CRUD + aktif/pasif yapma + anlık stok güncelleme, siparişleri müşteri/tarih/durum kriterlerine göre filtreleme, sipariş durumunu State kurallarına uygun güncelleme (`Oluşturuldu`, `Onaylandı`, `Hazırlanıyor`, `Kargoya Verildi`, `Teslim Edildi`, `İptal Edildi`), merkezi sistem kurallarını (Singleton) yönetme ve Observer olay loglarını inceleme.
- **Kritik İş Kuralları:**
  - Sipariş oluşturulurken stok yetersizse veya ürün pasifse işlem engellenir; stok yeterliyse atomik olarak stok düşülür.
  - Sipariş iptal edildiğinde (`CANCELLED`) düşülen stok miktarı ve sadakat puanı geri yüklenir.
  - Teslim edilmiş (`DELIVERED`) veya iptal edilmiş (`CANCELLED`) siparişler geçersiz durumlara geçirilemez.
  - Müşteriler yalnızca kendi profillerine, sepetlerine, bildirimlerine ve siparişlerine erişebilir.

---

## 2. Kullanılan Teknolojiler ve Mimari

| Katman / Bileşen | Teknoloji |
|---|---|
| Dil & Platform | Java 21, Spring Boot 3.5.7 |
| Web & Arayüz | Spring Web MVC, Thymeleaf, Bootstrap 5.3, Bootstrap Icons |
| Güvenlik | Spring Security 6 (Rol Bazlı Yetkilendirme, BCrypt Şifreleme) |
| Veri Erişimi & Doğrulama | Spring Data JPA (Hibernate), JPA Specifications, Jakarta Bean Validation |
| İlişkisel Veritabanı | MySQL 8.x (Kalıcı Depolama) |
| Test | JUnit 5, Spring Boot Test |

### Katmanlı Paket Yapısı
```text
com.klu.ecommerce
├── config/       -> DataInitializer, GlobalModelAttributes
├── controller/   -> MVC Controller sınıfları (Müşteri & Yönetici)
├── dto/          -> Doğrulama kurallı form/istek nesneleri
├── exception/    -> İş kuralı istisnaları ve GlobalExceptionHandler
├── model/        -> Abstract Class'lar (BaseEntity, BaseUser) ve JPA varlıkları
├── pattern/      -> 6 Tasarım Deseni (singleton, factory, observer, state, strategy, builder)
├── repository/   -> Spring Data JPA arayüzleri ve Specification sınıfları
├── security/     -> SecurityConfig, CustomUserDetailsService, LoginSuccessHandler
└── service/      -> İş mantığı ve @Transactional servis katmanı
```

---

## 3. Abstract Class ve Tasarım Desenleri Özeti

### Soyut Sınıflar (Abstract Classes)
1. **`BaseEntity`**: Tüm varlıklar için ortak `id`, `createdAt`, `updatedAt` alanları, JPA lifecycle kancaları ve `getEntityLabel()` / `getAuditSummary()` davranışları.
2. **`BaseUser`**: `CustomerUser` ve `AdminUser` sınıflarının ortak kullanıcı kimlik/iletişim alanları ile `getDashboardPath()`, `getRoleDisplayName()`, `canManageCatalog()`, `canPlaceOrder()` soyut metotları (`JOINED` kalıtım stratejisi).
3. **`AbstractOrderObserver`**: Gözlemciler için şablon akış (`supports` -> `formatMessage` -> `handleEvent`).

### Uygulanan 6 Tasarım Deseni
1. **Singleton (`SystemRuleManager`)**: Ücretsiz kargo eşiği, standart kargo ücreti, VIP indirim oranı, düşük stok sınırı ve tekil sipariş numarası üretimini tek örnek üzerinden yönetir.
2. **Factory Method (`PaymentProcessorFactory` & `UserFactory`)**: Ödeme yöntemine (`CREDIT_CARD`, `BANK_TRANSFER`, `CASH_ON_DELIVERY`) göre uygun ödeme işlemcisini ve rolüne göre kullanıcı alt sınıflarını üretir.
3. **Observer (`OrderEventPublisher`, `DatabaseAuditObserver`, `CustomerNotificationObserver`, `StockAlertObserver`)**: Sipariş oluşturma/durum değişimi olaylarında veritabanı logu, müşteri bildirimi ve düşük stok uyarısı üretir.
4. **State (`OrderState`, `CreatedState`, `ConfirmedState`, `PreparingState`, `ShippedState`, `DeliveredState`, `CancelledState`)**: Siparişin mevcut durumuna göre geçerli durum geçişlerini ve iptal kurallarını polimorfik olarak yönetir.
5. **Strategy (`PricingStrategy`, `StandardPricingStrategy`, `FreeShippingOverThresholdStrategy`, `VipLoyaltyDiscountStrategy`)**: Müşteri profili ve sepet tutarına göre kargo/indirim stratejisini dinamik seçer.
6. **Builder (`ProductFilterCriteria.Builder`, `OrderFilterCriteria.Builder`)**: Çoklu opsiyonel arama/filtreleme parametrelerinden güvenli ve değişmez sorgu nesneleri inşa eder.

Detaylı UML diyagramları ve desen analizleri için [`docs/`](docs/) klasörüne bakınız:
- [Proje Tanımı, Roller ve Yetki Matrisi](docs/01-proje-tanimi-ve-roller.md)
- [UML Diyagramları (Use-Case, ER, Class, Sequence)](docs/02-uml-diyagramlari.md)
- [Tasarım Desenleri ve Abstract Class Analizi](docs/03-tasarim-desenleri.md)
- [Kurulum, Veritabanı ve Test Rehberi](docs/04-kurulum-ve-test-rehberi.md)

---

## 4. MySQL Kurulumu ve Çalıştırma Adımları

### 4.1. Veritabanını Hazırlama
**Seçenek A — Docker Compose ile Tek Komutta MySQL:**
```bash
docker compose up -d
```

**Seçenek B — Yerel MySQL 8 Sunucusu:**
1. MySQL sunucusunu başlatın.
2. İsterseniz [`src/main/resources/db/schema.sql`](src/main/resources/db/schema.sql) betiğini çalıştırın (veya `createDatabaseIfNotExist=true` sayesinde Hibernate tabloları otomatik oluşturacaktır).
3. [`src/main/resources/application.properties`](src/main/resources/application.properties) içindeki `spring.datasource.username` ve `spring.datasource.password` bilgilerini kendi MySQL şifrenize göre güncelleyin (veya `DB_USERNAME` / `DB_PASSWORD` ortam değişkeni verin).

### 4.2. Uygulamayı Derleme ve Başlatma
```bash
mvn clean spring-boot:run
```
Uygulama varsayılan olarak **`http://localhost:8080`** adresinde ayağa kalkar.

### 4.3. Hazır Demo Hesapları
İlk açılışta `DataInitializer` tarafından örnek kategoriler, 16 adet ürün ve aşağıdaki hesaplar otomatik oluşturulur:

| Rol | Kullanıcı Adı | E-posta | Şifre | Not |
|---|---|---|---|---|
| **Yönetici (`ADMIN`)** | `admin` | `admin@klushop.edu.tr` | `admin123` | Tüm yönetim ekranlarına erişir |
| **Müşteri (`CUSTOMER`)** | `musteri` | `ayse.yilmaz@klu.edu.tr` | `musteri123` | Standart müşteri hesabı |
| **VIP Müşteri (`CUSTOMER`)** | `vipmusteri` | `mehmet.demir@klu.edu.tr` | `vip123` | 750 sadakat puanı (%10 VIP indirimi) |

---

## 5. Proje Ekibi ve GitHub Bilgileri

> **Not:** Teslim öncesi aşağıdaki yer tutucuları kendi ekip bilgilerinizle güncelleyiniz.

| Ad Soyad           | Öğrenci No   | Sorumluluk Alanı                                      | GitHub Profili                                     |
|--------------------|--------------|-------------------------------------------------------|----------------------------------------------------|
| *Fatma Sude Sönmez* | *1240505073* | *Backend, Güvenlik & Veritabanı & Arayüz (Thymeleaf)* | [@fsudesnmz](https://github.com/fsunesnmz)         |
| *Selma Çalışkan*   | *5240505030* | *Tasarım Desenleri & İş Kuralları & UML Dokümantasyonu* | [@selmacaliskan](https://github.com/selmacaliskan) |
