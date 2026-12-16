# 4. Kurulum, Yapılandırma ve Sunum/Test Rehberi

## 4.1. Gereksinimler
- **JDK 21** (veya üzeri)
- **Apache Maven 3.9+**
- **MySQL 8.x** (Yerel kurulum veya Docker Desktop)

## 4.2. Veritabanı Kurulumu

### Yöntem 1: Docker Compose
Proje kök dizininde:
```bash
docker compose up -d
```
Bu komut `ecommerce_prj5` veritabanını `root / root` bilgileriyle 3306 portunda başlatır ve verileri `prj5_mysql_data` Docker volume'unda kalıcı olarak saklar.

### Yöntem 2: Yerel MySQL Sunucusu
1. Yerel MySQL servisini başlatın.
2. `src/main/resources/application.properties` içindeki kullanıcı adı ve şifreyi güncelleyin:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=SIFRENIZ
   ```
3. İsteğe bağlı olarak `src/main/resources/db/schema.sql` dosyasını MySQL Workbench veya CLI üzerinden çalıştırabilirsiniz (Hibernate `ddl-auto=update` ile tabloları otomatik de oluşturur).

## 4.3. Uygulamayı Çalıştırma
```bash
mvn clean spring-boot:run
```
Tarayıcıdan **`http://localhost:8080`** adresine gidin.

## 4.4. Birim Testlerini Çalıştırma
Tasarım desenlerini ve iş kurallarını doğrulayan JUnit 5 testlerini çalıştırmak için:
```bash
mvn test
```

## 4.5. Sunum Sırasında Önerilen Canlı Demo Senaryosu
1. **Ziyaretçi / Katalog:** Ana sayfada kategori ve fiyat aralığına göre ürün arama (`ProductFilterCriteria.Builder`).
2. **Müşteri Girişi & Sepet:** `musteri / musteri123` ile giriş yapıp sepete ürün ekleme, stok sınırını aşan adet girildiğinde hata mesajını gösterme.
3. **Sipariş Oluşturma:** Teslimat adresi girip ödeme yöntemi seçerek (`PaymentProcessorFactory`) sipariş oluşturma, ürün stoğunun azaldığını doğrulama.
4. **VIP Stratejisi:** `vipmusteri / vip123` ile giriş yapıp sepette %10 VIP indirimi (`VipLoyaltyDiscountStrategy`) uygulandığını gösterme.
5. **Yönetici State & Observer:** `admin / admin123` ile giriş yapıp:
   - Siparişi `Onaylandı -> Hazırlanıyor -> Kargoya Verildi -> Teslim Edildi` adımlarına geçirme (`OrderState`).
   - `Teslim Edildi` durumundaki siparişin tekrar başka bir duruma geçirilemediğini gösterme.
   - `/admin/logs` sayfasından `DatabaseAuditObserver` ve `StockAlertObserver` kayıtlarını inceleme.
6. **İptal ve Stok İadesi:** Müşteri veya yönetici tarafından `Oluşturuldu` durumundaki siparişi iptal edip ürün stoğunun eski haline döndüğünü doğrulama.
7. **Kalıcılık Doğrulaması (Sipariş/Stok & Sistem Kuralları):**
   - Yönetici panelinden (`/admin/dashboard`) merkezi kurallardan birini (ör. ücretsiz kargo eşiğini veya düşük stok eşiğini) değiştirip kaydedin (`SystemRuleManager` + `system_settings`).
   - Uygulamayı durdurup yeniden başlatarak MySQL'deki sipariş, stok, kullanıcı verilerinin ve güncellenmiş sistem kuralı değerinin korunduğunu gösterin.
