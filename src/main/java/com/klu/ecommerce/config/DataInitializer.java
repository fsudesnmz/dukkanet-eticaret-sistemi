package com.klu.ecommerce.config;

import com.klu.ecommerce.model.AdminUser;
import com.klu.ecommerce.model.Cart;
import com.klu.ecommerce.model.Category;
import com.klu.ecommerce.model.CustomerUser;
import com.klu.ecommerce.model.Product;
import com.klu.ecommerce.pattern.factory.UserFactory;
import com.klu.ecommerce.repository.CartRepository;
import com.klu.ecommerce.repository.CategoryRepository;
import com.klu.ecommerce.repository.ProductRepository;
import com.klu.ecommerce.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
@Order(2)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final UserFactory userFactory;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           ProductRepository productRepository,
                           CartRepository cartRepository,
                           UserFactory userFactory,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.userFactory = userFactory;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }

        if (userRepository.count() == 0) {
            AdminUser admin = userFactory.createAdmin(
                    "admin",
                    "admin@klushop.edu.tr",
                    passwordEncoder.encode("admin123"),
                    "Sistem Yöneticisi",
                    "0288 212 00 00",
                    "E-Ticaret Operasyon",
                    "ADM-001"
            );
            userRepository.save(admin);

            CustomerUser customer = userFactory.createCustomer(
                    "musteri",
                    "ayse.yilmaz@klu.edu.tr",
                    passwordEncoder.encode("musteri123"),
                    "Ayşe Yılmaz",
                    "0555 111 22 33",
                    "Kayalı Kampüsü Mühendislik Fakültesi Binası Kat:2",
                    "Kırklareli"
            );
            CustomerUser savedCustomer = userRepository.save(customer);
            Cart cart1 = new Cart();
            cart1.setCustomer(savedCustomer);
            cartRepository.save(cart1);

            CustomerUser vipCustomer = userFactory.createCustomer(
                    "vipmusteri",
                    "mehmet.demir@klu.edu.tr",
                    passwordEncoder.encode("vip123"),
                    "Mehmet Demir",
                    "0555 444 55 66",
                    "Karakaş Mah. İstasyon Cad. No:42 D:5",
                    "Kırklareli"
            );
            vipCustomer.setLoyaltyPoints(750);
            vipCustomer.setTotalSpent(new BigDecimal("12500.00"));
            CustomerUser savedVip = userRepository.save(vipCustomer);
            Cart cart2 = new Cart();
            cart2.setCustomer(savedVip);
            cartRepository.save(cart2);

            log.info("Başlangıç kullanıcıları oluşturuldu (admin, musteri, vipmusteri).");
        }

        Category electronics = ensureCategory("Elektronik", "Kulaklıklar, klavyeler, monitörler ve teknoloji ürünleri");
        Category books = ensureCategory("Kitap & Kırtasiye", "Yazılım mimarisi, tasarım desenleri ve ders materyalleri");
        Category home = ensureCategory("Ev & Yaşam", "Çalışma masası lambaları, termoslar ve ergonomik aksesuarlar");
        Category clothing = ensureCategory("Giyim & Aksesuar", "Kampüs sweatshirt, çanta ve günlük giyim");

        ensureProductIfMissing("KLÜ Pro Kablosuz Kulaklık", "ELK-1001",
                "Aktif gürültü engelleyicili, 40 saat pil ömürlü Bluetooth 5.3 kulaklık.",
                new BigDecimal("2499.90"), 25, electronics,
                "https://placehold.co/600x400/1e293b/f8fafc?text=Kablosuz+Kulaklik");
        ensureProductIfMissing("Mekanik Yazılımcı Klavyesi (RGB)", "ELK-1002",
                "Hot-swap sessiz brown switch, Türkçe Q düzen, alüminyum kasa mekanik klavye.",
                new BigDecimal("3250.00"), 14, electronics,
                "https://placehold.co/600x400/0f172a/38bdf8?text=Mekanik+Klavye");
        ensureProductIfMissing("USB-C Çoklu Dönüştürücü Hub", "ELK-1003",
                "4K HDMI, Gigabit Ethernet, 100W PD şarj ve 3x USB 3.0 destekli alüminyum hub.",
                new BigDecimal("849.00"), 30, electronics,
                "https://placehold.co/600x400/334155/f1f5f9?text=USB-C+Hub");
        ensureProductIfMissing("27 inç QHD IPS Geliştirici Monitörü", "ELK-1004",
                "2560x1440 çözünürlük, 100Hz yenileme hızı, pivot stand ve USB-C görüntü aktarımı.",
                new BigDecimal("7490.00"), 8, electronics,
                "https://placehold.co/600x400/020617/60a5fa?text=QHD+Monitor");
        ensureProductIfMissing("Kablosuz Ergonomik Dikey Mouse", "ELK-1005",
                "Bilek dostu dikey tasarım, 4000 DPI hassasiyet, sessiz tıklama ve çift Bluetooth bağlantısı.",
                new BigDecimal("1150.00"), 19, electronics,
                "https://placehold.co/600x400/1e293b/38bdf8?text=Ergonomik+Mouse");

        ensureProductIfMissing("Tasarım Desenleri Başvuru Kitabı", "KTP-2001",
                "Nesne yönelimli tasarım prensipleri, GoF desenleri ve Java uygulama örnekleri.",
                new BigDecimal("480.00"), 40, books,
                "https://placehold.co/600x400/1d4ed8/ffffff?text=Tasarim+Desenleri");
        ensureProductIfMissing("Temiz Mimari ve Spring Boot Rehberi", "KTP-2002",
                "Katmanlı mimari, JPA ilişkileri ve kurumsal Java geliştirme pratikleri.",
                new BigDecimal("540.00"), 22, books,
                "https://placehold.co/600x400/1e40af/e0f2fe?text=Spring+Boot+Kitap");
        ensureProductIfMissing("Veritabanı Sistemleri ve SQL Optimizasyonu", "KTP-2003",
                "İlişkisel modelleme, normalizasyon, indeksleme ve MySQL performans teknikleri.",
                new BigDecimal("425.00"), 16, books,
                "https://placehold.co/600x400/2563eb/ffffff?text=SQL+Kitabi");
        ensureProductIfMissing("Noktalı Mühendislik Defteri (A4 Sert Kapak)", "KTP-2004",
                "120 gr ivory kağıt, 192 sayfa, UML ve algoritma çizimleri için noktalı tasarım defteri.",
                new BigDecimal("195.00"), 45, books,
                "https://placehold.co/600x400/3b82f6/eff6ff?text=Muhendislik+Defteri");

        ensureProductIfMissing("Çelik Termos 750ml", "EVY-3001",
                "12 saat sıcak, 24 saat soğuk tutan çift cidarlı paslanmaz çelik termos.",
                new BigDecimal("690.00"), 4, home,
                "https://placehold.co/600x400/065f46/ecfdf5?text=Celik+Termos");
        ensureProductIfMissing("LED Çalışma Masası Lambası", "EVY-3002",
                "3 farklı renk sıcaklığı, dokunmatik parlaklık ayarı ve USB şarj portu.",
                new BigDecimal("920.00"), 18, home,
                "https://placehold.co/600x400/047857/ffffff?text=Masa+Lambasi");
        ensureProductIfMissing("Alüminyum Laptop Yükseltici Stand", "EVY-3003",
                "6 kademeli açı ayarı, kaymaz silikon pedler ve katlanabilir taşınabilir gövde.",
                new BigDecimal("580.00"), 24, home,
                "https://placehold.co/600x400/064e3b/a7f3d0?text=Laptop+Standi");
        ensureProductIfMissing("Büyük Boy Keçe Masaüstü Pad (90x40cm)", "EVY-3004",
                "Klavye ve mouse için kaymaz tabanlı, sıcak dokulu ergonomik masa matı.",
                new BigDecimal("340.00"), 3, home,
                "https://placehold.co/600x400/0f766e/f0fdfa?text=Masa+Mati");

        ensureProductIfMissing("Mühendislik Fakültesi Sırt Çantası", "GYM-4001",
                "15.6 inç laptop bölmeli, su geçirmez kumaşlı ergonomik sırt çantası.",
                new BigDecimal("1190.00"), 12, clothing,
                "https://placehold.co/600x400/7c2d12/fff7ed?text=Laptop+Cantasi");
        ensureProductIfMissing("KLÜ Yazılım Mühendisliği Kapüşonlu Sweatshirt", "GYM-4002",
                "%100 pamuklu 3 iplik şardonlu, ön baskılı rahat kesim kampüs sweatshirt.",
                new BigDecimal("890.00"), 20, clothing,
                "https://placehold.co/600x400/9a3412/ffedd5?text=KLU+Sweatshirt");
        ensureProductIfMissing("Minimalist Kanvas Omuz Çantası", "GYM-4003",
                "Defter ve tablet taşımaya uygun kalın kanvas kumaşlı günlük omuz çantası.",
                new BigDecimal("420.00"), 15, clothing,
                "https://placehold.co/600x400/78350f/fef3c7?text=Kanvas+Canta");
    }

    private Category ensureCategory(String name, String description) {
        return categoryRepository.findByNameIgnoreCase(name).orElseGet(() -> {
            Category c = new Category();
            c.setName(name);
            c.setDescription(description);
            c.setActive(true);
            return categoryRepository.save(c);
        });
    }

    private void ensureProductIfMissing(String name, String sku, String description,
                                        BigDecimal price, int stock, Category category, String imageUrl) {
        if (productRepository.existsBySkuIgnoreCase(sku)) {
            return;
        }
        Product p = new Product();
        p.setName(name);
        p.setSku(sku);
        p.setDescription(description);
        p.setPrice(price);
        p.setStockQuantity(stock);
        p.setCategory(category);
        p.setActive(true);
        p.setImageUrl(imageUrl);
        productRepository.save(p);
    }
}
