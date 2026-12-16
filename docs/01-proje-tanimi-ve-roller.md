# 1. Proje Tanımı, Kapsam ve Rol Yetki Matrisi

## 1.1. Proje Künyesi
- **Proje Kodu:** PRJ-5
- **Proje Adı:** E-Ticaret ve Sipariş Yönetim Sistemi (`Dükkanet`)
- **Kurum / Ders:** Kırklareli Üniversitesi — Mühendislik Fakültesi — Yazılım Mühendisliği Bölümü / Yazılım Mimarisi ve Tasarımı
- **Platform:** Java 21 + Spring Boot Web Uygulaması + MySQL 8.x

## 1.2. Amaç ve Kapsam
Müşterilerin çevrimiçi ürün kataloğunu arayabildiği, ürün detaylarını ve stok durumlarını inceleyebildiği, kalıcı alışveriş sepetine ürün ekleyip sipariş oluşturabildiği ve sipariş yaşam döngüsünü adım adım takip edebildiği; yöneticilerin ise kategori, ürün, stok, sipariş durum geçişleri ve merkezi sistem kurallarını güvenli biçimde yönetebildiği eksiksiz bir e-ticaret sistemidir.

---

## 1.3. Kullanıcı Rolleri ve Yetki Matrisi

Sistemde iki ana rol tanımlıdır (`com.klu.ecommerce.model.Role`):
1. **`CUSTOMER` (`CustomerUser`)**: Alışveriş yapan son kullanıcı.
2. **`ADMIN` (`AdminUser`)**: Katalog, stok, sipariş ve sistem kurallarını yöneten yetkili personel.

| İşlev / Ekran | Ziyaretçi (Anonim) | Müşteri (`CUSTOMER`) | Yönetici (`ADMIN`) |
|---|---|---|---|
| Ürün kataloğu görüntüleme ve arama (`/`, `/products/{id}`) | Evet | Evet | Evet |
| Kayıt olma ve giriş yapma (`/register`, `/login`) | Evet | — | — |
| Kendi profilini görüntüleme ve güncelleme (`/profile`) | Hayır | Evet (Yalnızca kendi kaydı) | Hayır |
| Ürün değerlendirme/yorum ekleme (`/products/{id}/reviews`) | Hayır | Evet | Hayır |
| Kalıcı sepet yönetimi (`/cart/**`) | Hayır | Evet (Yalnızca kendi sepeti) | Hayır |
| Sipariş oluşturma (`/checkout`, `/orders/create`) | Hayır | Evet | Hayır |
| Kendi siparişlerini listeleme/takip/iptal (`/orders/**`) | Hayır | Evet (Sahiplik kontrollü) | Hayır |
| Uygulama içi sipariş bildirimleri (`/notifications/**`) | Hayır | Evet (Yalnızca kendi bildirimleri) | Hayır |
| Yönetici paneli ve sistem kuralları (`/admin/dashboard`, `/admin/rules`) | Hayır | Hayır (403) | Evet |
| Kategori CRUD (`/admin/categories/**`) | Hayır | Hayır (403) | Evet |
| Ürün CRUD, aktif/pasif ve stok güncelleme (`/admin/products/**`) | Hayır | Hayır (403) | Evet |
| Tüm siparişleri filtreleme ve durum güncelleme (`/admin/orders/**`) | Hayır | Hayır (403) | Evet |
| Observer olay loglarını inceleme (`/admin/logs`) | Hayır | Hayır (403) | Evet |

---

## 1.4. Kritik İş Kuralları
1. **Stok Yeterliliği ve Atomik Güncelleme:** Sepete ekleme ve sipariş oluşturma sırasında ürünün aktif olması ve stok miktarının talep edilen adedi karşılaması zorunludur; yetersiz stokta `InsufficientStockException` fırlatılır ve işlem geri alınır (`@Transactional`).
2. **İptal Edilen Siparişte Stok İadesi:** Müşteri (henüz kargoya verilmemişse) veya yönetici bir siparişi `İptal Edildi` durumuna geçirdiğinde, sipariş kalemlerindeki tüm ürün stokları ve müşterinin sadakat puanı otomatik geri yüklenir.
3. **Tutarlı Durum Geçişleri (State Pattern):** `Teslim Edildi` (`DELIVERED`) ve `İptal Edildi` (`CANCELLED`) terminal durumlardır; başka herhangi bir duruma geçirilemezler. Geçersiz geçiş denemelerinde `InvalidOrderStateException` üretilir.
4. **Kapsayıcı Erişim İzolasyonu:** Müşteriler URL üzerinden başka bir müşterinin `orderId` değerini yazsa dahi `OrderRepository.findByIdAndCustomerId` sorgusu nedeniyle erişemez.
5. **Kategori Silme Koruması:** İçinde kayıtlı ürün bulunan bir kategori doğrudan silinemez (`BusinessRuleException`); veri bütünlüğü korunur.
6. **Kalıcı Sistem Kuralları:** Yönetici panelinden güncellenen merkezi iş kuralları (Singleton `SystemRuleManager`) `system_settings` tablosunda saklanır ve uygulama yeniden başlatıldığında `SystemRuleInitializer` tarafından otomatik yüklenir.
