-- PRJ-5: Örnek Başlangıç Verileri (MySQL Referans Scripti)
-- Not: Uygulama ilk açılışta BCrypt şifrelemeli kullanıcıları ve örnek kayıtları
-- DataInitializer üzerinden otomatik olarak güvenli biçimde oluşturur (app.seed.enabled=true).
-- Bu dosya manuel SQL incelemesi ve ders sunumu/raporu için hazırlanmıştır.

USE ecommerce_prj5;

INSERT IGNORE INTO categories (name, description, active, created_at, updated_at) VALUES
('Elektronik', 'Kulaklıklar, klavyeler, monitörler ve teknoloji ürünleri', 1, NOW(6), NOW(6)),
('Kitap & Kırtasiye', 'Yazılım mimarisi, tasarım desenleri ve ders materyalleri', 1, NOW(6), NOW(6)),
('Ev & Yaşam', 'Çalışma masası lambaları, termoslar ve ergonomik aksesuarlar', 1, NOW(6), NOW(6)),
('Giyim & Aksesuar', 'Kampüs sweatshirt, çanta ve günlük giyim', 1, NOW(6), NOW(6));

INSERT IGNORE INTO products (name, sku, description, price, stock_quantity, active, image_url, category_id, created_at, updated_at)
SELECT 'KLÜ Pro Kablosuz Kulaklık', 'ELK-1001', 'Aktif gürültü engelleyicili, 40 saat pil ömürlü Bluetooth 5.3 kulaklık.', 2499.90, 25, 1, 'https://placehold.co/600x400/1e293b/f8fafc?text=Kablosuz+Kulaklik', c.id, NOW(6), NOW(6)
FROM categories c WHERE c.name = 'Elektronik';

INSERT IGNORE INTO products (name, sku, description, price, stock_quantity, active, image_url, category_id, created_at, updated_at)
SELECT 'Mekanik Yazılımcı Klavyesi (RGB)', 'ELK-1002', 'Hot-swap sessiz brown switch, Türkçe Q düzen, alüminyum kasa mekanik klavye.', 3250.00, 14, 1, 'https://placehold.co/600x400/0f172a/38bdf8?text=Mekanik+Klavye', c.id, NOW(6), NOW(6)
FROM categories c WHERE c.name = 'Elektronik';

INSERT IGNORE INTO products (name, sku, description, price, stock_quantity, active, image_url, category_id, created_at, updated_at)
SELECT 'USB-C Çoklu Dönüştürücü Hub', 'ELK-1003', '4K HDMI, Gigabit Ethernet, 100W PD şarj ve 3x USB 3.0 destekli alüminyum hub.', 849.00, 30, 1, 'https://placehold.co/600x400/334155/f1f5f9?text=USB-C+Hub', c.id, NOW(6), NOW(6)
FROM categories c WHERE c.name = 'Elektronik';

INSERT IGNORE INTO products (name, sku, description, price, stock_quantity, active, image_url, category_id, created_at, updated_at)
SELECT '27 inç QHD IPS Geliştirici Monitörü', 'ELK-1004', '2560x1440 çözünürlük, 100Hz yenileme hızı, pivot stand ve USB-C görüntü aktarımı.', 7490.00, 8, 1, 'https://placehold.co/600x400/020617/60a5fa?text=QHD+Monitor', c.id, NOW(6), NOW(6)
FROM categories c WHERE c.name = 'Elektronik';

INSERT IGNORE INTO products (name, sku, description, price, stock_quantity, active, image_url, category_id, created_at, updated_at)
SELECT 'Kablosuz Ergonomik Dikey Mouse', 'ELK-1005', 'Bilek dostu dikey tasarım, 4000 DPI hassasiyet, sessiz tıklama ve çift Bluetooth bağlantısı.', 1150.00, 19, 1, 'https://placehold.co/600x400/1e293b/38bdf8?text=Ergonomik+Mouse', c.id, NOW(6), NOW(6)
FROM categories c WHERE c.name = 'Elektronik';

INSERT IGNORE INTO products (name, sku, description, price, stock_quantity, active, image_url, category_id, created_at, updated_at)
SELECT 'Tasarım Desenleri Başvuru Kitabı', 'KTP-2001', 'Nesne yönelimli tasarım prensipleri, GoF desenleri ve Java uygulama örnekleri.', 480.00, 40, 1, 'https://placehold.co/600x400/1d4ed8/ffffff?text=Tasarim+Desenleri', c.id, NOW(6), NOW(6)
FROM categories c WHERE c.name = 'Kitap & Kırtasiye';

INSERT IGNORE INTO products (name, sku, description, price, stock_quantity, active, image_url, category_id, created_at, updated_at)
SELECT 'Temiz Mimari ve Spring Boot Rehberi', 'KTP-2002', 'Katmanlı mimari, JPA ilişkileri ve kurumsal Java geliştirme pratikleri.', 540.00, 22, 1, 'https://placehold.co/600x400/1e40af/e0f2fe?text=Spring+Boot+Kitap', c.id, NOW(6), NOW(6)
FROM categories c WHERE c.name = 'Kitap & Kırtasiye';

INSERT IGNORE INTO products (name, sku, description, price, stock_quantity, active, image_url, category_id, created_at, updated_at)
SELECT 'Veritabanı Sistemleri ve SQL Optimizasyonu', 'KTP-2003', 'İlişkisel modelleme, normalizasyon, indeksleme ve MySQL performans teknikleri.', 425.00, 16, 1, 'https://placehold.co/600x400/2563eb/ffffff?text=SQL+Kitabi', c.id, NOW(6), NOW(6)
FROM categories c WHERE c.name = 'Kitap & Kırtasiye';

INSERT IGNORE INTO products (name, sku, description, price, stock_quantity, active, image_url, category_id, created_at, updated_at)
SELECT 'Noktalı Mühendislik Defteri (A4 Sert Kapak)', 'KTP-2004', '120 gr ivory kağıt, 192 sayfa, UML ve algoritma çizimleri için noktalı tasarım defteri.', 195.00, 45, 1, 'https://placehold.co/600x400/3b82f6/eff6ff?text=Muhendislik+Defteri', c.id, NOW(6), NOW(6)
FROM categories c WHERE c.name = 'Kitap & Kırtasiye';

INSERT IGNORE INTO products (name, sku, description, price, stock_quantity, active, image_url, category_id, created_at, updated_at)
SELECT 'Çelik Termos 750ml', 'EVY-3001', '12 saat sıcak, 24 saat soğuk tutan çift cidarlı paslanmaz çelik termos.', 690.00, 4, 1, 'https://placehold.co/600x400/065f46/ecfdf5?text=Celik+Termos', c.id, NOW(6), NOW(6)
FROM categories c WHERE c.name = 'Ev & Yaşam';

INSERT IGNORE INTO products (name, sku, description, price, stock_quantity, active, image_url, category_id, created_at, updated_at)
SELECT 'LED Çalışma Masası Lambası', 'EVY-3002', '3 farklı renk sıcaklığı, dokunmatik parlaklık ayarı ve USB şarj portu.', 920.00, 18, 1, 'https://placehold.co/600x400/047857/ffffff?text=Masa+Lambasi', c.id, NOW(6), NOW(6)
FROM categories c WHERE c.name = 'Ev & Yaşam';

INSERT IGNORE INTO products (name, sku, description, price, stock_quantity, active, image_url, category_id, created_at, updated_at)
SELECT 'Alüminyum Laptop Yükseltici Stand', 'EVY-3003', '6 kademeli açı ayarı, kaymaz silikon pedler ve katlanabilir taşınabilir gövde.', 580.00, 24, 1, 'https://placehold.co/600x400/064e3b/a7f3d0?text=Laptop+Standi', c.id, NOW(6), NOW(6)
FROM categories c WHERE c.name = 'Ev & Yaşam';

INSERT IGNORE INTO products (name, sku, description, price, stock_quantity, active, image_url, category_id, created_at, updated_at)
SELECT 'Büyük Boy Keçe Masaüstü Pad (90x40cm)', 'EVY-3004', 'Klavye ve mouse için kaymaz tabanlı, sıcak dokulu ergonomik masa matı.', 340.00, 3, 1, 'https://placehold.co/600x400/0f766e/f0fdfa?text=Masa+Mati', c.id, NOW(6), NOW(6)
FROM categories c WHERE c.name = 'Ev & Yaşam';

INSERT IGNORE INTO products (name, sku, description, price, stock_quantity, active, image_url, category_id, created_at, updated_at)
SELECT 'Mühendislik Fakültesi Sırt Çantası', 'GYM-4001', '15.6 inç laptop bölmeli, su geçirmez kumaşlı ergonomik sırt çantası.', 1190.00, 12, 1, 'https://placehold.co/600x400/7c2d12/fff7ed?text=Laptop+Cantasi', c.id, NOW(6), NOW(6)
FROM categories c WHERE c.name = 'Giyim & Aksesuar';

INSERT IGNORE INTO products (name, sku, description, price, stock_quantity, active, image_url, category_id, created_at, updated_at)
SELECT 'KLÜ Yazılım Mühendisliği Kapüşonlu Sweatshirt', 'GYM-4002', '%100 pamuklu 3 iplik şardonlu, ön baskılı rahat kesim kampüs sweatshirt.', 890.00, 20, 1, 'https://placehold.co/600x400/9a3412/ffedd5?text=KLU+Sweatshirt', c.id, NOW(6), NOW(6)
FROM categories c WHERE c.name = 'Giyim & Aksesuar';

INSERT IGNORE INTO products (name, sku, description, price, stock_quantity, active, image_url, category_id, created_at, updated_at)
SELECT 'Minimalist Kanvas Omuz Çantası', 'GYM-4003', 'Defter ve tablet taşımaya uygun kalın kanvas kumaşlı günlük omuz çantası.', 420.00, 15, 1, 'https://placehold.co/600x400/78350f/fef3c7?text=Kanvas+Canta', c.id, NOW(6), NOW(6)
FROM categories c WHERE c.name = 'Giyim & Aksesuar';
