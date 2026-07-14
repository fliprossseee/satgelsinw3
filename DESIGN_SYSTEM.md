# Sat Gelsin • Profesyonel UI/UX Tasarım Sistemi & Marka Kimliği (Brand Identity)

Bu doküman, **Sat Gelsin** ("Sat • Kirala • Takas Yap") mobil uygulamasının profesyonel seviyedeki görsel kimliğini, kullanıcı deneyimi (UX) felsefesini, tasarım belirteçlerini (Design Tokens), animasyon kurallarını ve tekrar kullanılabilir bileşen standartlarını tanımlar. 

---

## 1. TASARIM FELSEFESİ (DESIGN PHILOSOPHY)

Sat Gelsin, ikinci el pazar yerlerindeki karmaşayı, görsel kirliliği ve güvensizlik hissini ortadan kaldıran; **yapay zeka destekli, modern, premium ve son derece güvenli** bir işlem döngüsü sunar.

*   **Güven ve Netlik (Trust & Clarity):** Kullanıcı uygulamaya girdiğinde karmaşadan uzak, net sınırlar ve profesyonel çizgilerle karşılaşır. Lacivert ağırlıklı kurumsal duruş, finansal düzeyde güven telkin eder.
*   **Hız ve Akıcılık (Performance-First UX):** Tasarımdaki her mikro-etkileşim ve geçiş hızı hissettirir. Boş veya yüklenen alanlarda kullanılan özel "Skeleton" animasyonları bekleme hissini minimize eder.
*   **Premium Minimalizm:** Fazla renk kalabalığına yer verilmez. Renkler sadece odaklanılması gereken eylemleri, ilan türlerini ve durum bildirimlerini vurgulamak amacıyla kullanılır.
*   **Sezgisel Mimari:** Kullanıcı eylemleri için dünya standartlarındaki Material 3 standartları baz alınmıştır. "+" butonunun sunduğu hızlı eylem menüsü (Sat, Kirala, Takas Yap) tek dokunuşla başlatılabilir ergonomiye sahiptir.

---

## 2. RENK SİSTEMİ (COLOR PALETTE & SPECIFICATION)

Sat Gelsin renk paleti, yüksek kontrast oranlarına uygun (WCAG AA ve AAA standartları), gözü yormayan ve hem Light Mode hem de Dark Mode (Antrasit) ortamında mükemmel görünen renklerden seçilmiştir.

### 2.1. Temel Marka Renkleri

| Renk Rolü | Açıklama | Hex Kodu | Kullanım Alanı |
| :--- | :--- | :--- | :--- |
| **Primary Navy (Koyu Lacivert)** | Güven, prestij ve kurumsal güç temsilcisi. | `#0F172A` (Slate 900) | Light Mode Birincil Metinler, Butonlar, Header |
| **Accent Orange (Koyu Turuncu)** | Marketplace dinamizmi, aksiyon ve hız. | `#E65100` (Orange 900) | Çağrı Butonları, Fiyat Etiketleri, Bildirimler |
| **Accent Orange Light** | Accent renginin yumuşatılmış, parlayan tonu. | `#F57C00` (Orange 800) | Dark Mode birincil eylemleri ve odak çizgileri |
| **Slate Navy Medium** | Ara katmanlar ve ikincil buton zeminleri. | `#1E293B` (Slate 800) | Dark Mode Kart Zeminleri, İkincil Butonlar |
| **Slate Navy Light** | Kontur ve hafif sınırlar. | `#334155` (Slate 700) | İnce çerçeveler, yumuşak bölücüler |

### 2.2. Semantik Durum Renkleri

*   **Success (Başarı):** `#10B981` (Emerald Green) - Başarılı işlemler, aktif ilanlar, ödeme başarı mesajları.
*   **Warning (Uyarı):** `#F59E0B` (Amber Gold) - Beklemede olan işlemler, eksik bilgi uyarıları.
*   **Error (Hata/Tehlike):** `#EF4444` (Coral Red) - İptal edilen işlemler, silme butonları, hata diyalogları.
*   **Info (Bilgi):** `#3B82F6` (Ocean Blue) - Yapay zeka ipuçları, sistem bilgilendirmeleri.

### 2.3. İşlem Türü Renk Etiketleri (Visual Tags)

Uygulamanın sloganı olan **Sat, Kirala, Takas** döngüsünü görsel olarak birbirinden ayırmak için şu renk kodlaması kullanılır:
*   **Sat (Sell):** `#E65100` (Koyu Turuncu)
*   **Kirala (Rent):** `#0284C7` (Sky Blue)
*   **Takas (Trade):** `#16A34A` (Zengin Yeşil)

---

## 3. TİPOGRAFİ SİSTEMİ (TYPOGRAPHY & PAIRING)

Sat Gelsin, modern ve prestijli bir görsel ritim oluşturmak amacıyla **iki farklı tipografik karakterin** eşleşmesini (Font Pairing) kullanır:

1.  **Space Grotesk (Display & Headlines):** Sert, geometrik, teknolojik ve çarpıcı bir fonttur. Logo, marka başlıkları, fiyatlar ve ana ekran ilan başlıkları gibi odaklanılması gereken alanlarda kullanılır.
2.  **Plus Jakarta Sans (Body, Subtitles & Labels):** Son derece temiz, yuvarlatılmış ve mobil ekranlarda yüksek okunabilirliğe (readability) sahip geometrik bir sans-serif fonttur. Açıklamalar, mesajlar, buton etiketleri ve mikro-yazılarda kullanılır.

### 3.1. Tipografi Hiyerarşisi (Typographic Scale)

| Stil Adı | Yazı Tipi | Kalınlık (Weight) | Boyut (Size) | Satır Yüksekliği (LH) | Harf Aralığı (LS) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Display Large** | Space Grotesk | Extra Bold (800) | 38 sp | 46 sp | -1.0 sp |
| **Display Medium** | Space Grotesk | Bold (700) | 30 sp | 38 sp | -0.5 sp |
| **Headline Large** | Space Grotesk | Bold (700) | 22 sp | 28 sp | 0.0 sp |
| **Headline Medium**| Space Grotesk | Semi Bold (600) | 18 sp | 24 sp | 0.0 sp |
| **Title Large** | Plus Jakarta Sans| Bold (700) | 18 sp | 24 sp | 0.0 sp |
| **Title Medium** | Plus Jakarta Sans| Semi Bold (600) | 15 sp | 20 sp | +0.1 sp |
| **Body Large** | Plus Jakarta Sans| Normal (400) | 15 sp | 22 sp | +0.25 sp |
| **Body Medium** | Plus Jakarta Sans| Normal (400) | 13 sp | 18 sp | +0.25 sp |
| **Label Large** | Plus Jakarta Sans| Bold (700) | 14 sp | 20 sp | +0.5 sp |

---

## 4. MARKA LOGOSU VE GÖRSEL KİMLİĞİ

### 4.1. Logo Tasarımı (Vektörel Çizim Kuralları)
Logo, birbiriyle kaynaşmış **S** ve **G** harflerini merkezine alır. Bu harflerin etrafını çevreleyen ve saat yönünde dönen **Döngüsel Geçiş Oku (Circulation Arrow)** bulunur. 
*   **Anlamı:** "Sat, Kirala, Takas Yap" döngüsünün durmaksızın devam ettiğini, yani sürdürülebilir, güvenli ikinci el ekonomisini simgeler.
*   **Tasarım Kuralı:** Logo tek bir renkte (örneğin sadece beyaz veya sadece lacivert) basıldığında dahi tüm detaylarını koruyacak şekilde yüksek kontrastlı ve sade çizgilere sahiptir.

### 4.2. Splash Screen (Açılış Ekranı) Deneyimi
*   **Arka Plan:** `#0F172A` (Koyu Lacivert) renginden başlayıp en altta tamamen siyaha (`#000000`) uzanan dikey yumuşak bir degrade (vertical gradient) içerir.
*   **Animasyon:** Logo ekranın tam merkezinde konumlanır. **1600ms** süren `FastOutSlowInEasing` eğrisine sahip yumuşak bir büyüme-küçülme (breathing/pulse) hareketi yapar. Logonun hemen arkasında dairesel bir turuncu ışık aurası (`#F57C00` %28 opaklık) parlar.
*   **Marka Yazıları:** Logonun altında modern "Sat Gelsin" display başlığı ve onun altında turuncu renkte parlayan "Sat • Kirala • Takas Yap" sloganı yer alır. Ekran süresi tam olarak **2.5 saniyedir**.

---

## 5. BİLEŞEN SİSTEMİ (COMPONENT SPECIFICATION)

### 5.1. Butonlar (Buttons)
*   **Primary Button (Birincil Eylem):** Zemin `#E65100`, Yazı Beyaz. Köşe yuvarlatma yarıçapı **14dp**. Yükseklik **52dp**. Dokunulduğunda hafif bir gölge ve turuncu ripple efekti üretir.
*   **Secondary Button (İkincil Eylem):** Zemin `#1E293B` (Koyu Lacivert Tonu), Yazı Beyaz. Köşe yuvarlatma **14dp**. Yükseklik **52dp**.
*   **Outline Button (Sınır Eylemi):** İnce konturlu çerçeve (`1.5dp`), Zemin şeffaf, Yazı aktif tema renginde. Köşe yuvarlatma **14dp**.
*   **Danger Button (Tehlike Eylemi):** Zemin `#EF4444` (Kırmızı), Yazı Beyaz. Kalıcı eylemleri (İlan Sil, Üyeliği Kapat) temsil eder.

### 5.2. Form Elemanları (Form Controls)
*   **Text Fields (Metin Girişleri):** Köşe yuvarlatma yarıçapı **12dp**. Odaklandığında kenarlık kalınlığı `2dp` ve rengi `#E65100` (Turuncu) olur. Pasif durumda kenarlık rengi yarı şeffaf gri (`#E2E8F0` veya `#2D3748`) olur.
*   **Dropdown Picker (Seçim Kutusu):** Material 3 standardına uygun Exposed Dropdown tasarımı kullanılır. Seçenekler açıldığında yumuşak bir şekilde aşağı doğru kayar.
*   **Checkbox & Radio Buttons:** Yuvarlatılmış kare (checkbox için **6dp** köşe) ve daire (radio için) şekillerine sahiptir. Seçildiğinde içleri turuncu renkle dolar ve mikro düzeyde bir ölçeklenme animasyonu yapar.

### 5.3. Arama ve Navigasyon (Search & Nav)
*   **Search Bar (Arama Çubuğu):** Tamamen oval köşelere (**24dp**) sahiptir. İç zemin rengi tema moduna göre açık beyaz veya koyu fümedir. Sol tarafında birincil turuncu renkte büyüteç ikonu yer alır.
*   **Custom Bottom Navigation:** Ekranın en altında yer alan menü barı, orta bölümünde özel bir kavis barındırır. Bu kavisin tam ortasında dairesel bir **"+" (Hızlı İşlem/FAB) butonu** bulunur.
    *   **FAB Butonu:** `#E65100` renginde parlar, üzerine tıklandığında alt taraftan **"Sat, Kirala, Takas Yap"** eylemlerini temsil eden ikonlu ve renk etiketli dairesel butonlar yumuşak bir yay biçiminde dışa doğru açılır.

---

## 6. TASARIM BELİRTEÇLERİ VE YERLEŞİM SİSTEMİ (DESIGN TOKENS)

### 6.1. Spacing Grid (8dp Izgara Sistemi)
Tasarımda elemanlar arası boşluklar (margin & padding) istisnasız olarak **8dp katları** üzerine kurulmuştur:
*   **4dp:** Mikro boşluklar (ikon ile yanındaki yazı arası).
*   **8dp:** Küçük boşluklar (kart içindeki yazı ile etiket arası).
*   **12dp:** Orta seviye boşluklar (giriş alanları iç dolgusu).
*   **16dp:** Standart kenar boşluğu (ekranın sol ve sağından bırakılan ana boşluk, kart içi dolgu).
*   **24dp:** Bölüm boşlukları (farklı bloklar arası dikey boşluklar).
*   **32dp / 48dp:** Büyük boşluklar ve ekran sonu boşlukları.

### 6.2. Köşe Yuvarlama Kuralları (Border Radii)
Yumuşak, modern ve premium bir dokunuş sağlamak için keskin köşelerden kaçınılmıştır:
*   **6dp:** Checkbox zeminleri.
*   **12dp:** Giriş alanları (TextFields), küçük ilan kartları, küçük bilgi etiketleri.
*   **14dp:** Tüm butonlar (Primary, Secondary, Outline vb.).
*   **16dp / 20dp:** Büyük ilan detay kartları, ana ekran kategorileri, alt menü panelleri (Bottom Sheets).
*   **24dp / Oval:** Arama çubuğu (SearchBar), hızlı işlem FAB butonu, durum balonları (Tags).

---

## 7. HAREKET VE ANİMASYON KURALLARI (MOTION & EASING)

Uygulama genelinde animasyonlar performansı etkilemeyecek derecede hafif, ancak gözü mest edecek ölçüde akıcıdır:

*   **Süreler (Durations):**
    *   Mikro Etkileşimler (Buton tıklama, Checkbox seçimi): **150ms - 200ms**
    *   Ekran İçi Geçişler ve Kart Açılmaları: **300ms**
    *   Bottom Sheet / Tam Ekran Dönüşümleri: **400ms - 500ms**
*   **Eğriler (Easings):**
    *   Standart hareketlerde `FastOutSlowInEasing` kullanılır.
    *   Açılır pencerelerde ve hızlı işlem FAB menüsünde hafif esneme hissi veren `Overshoot` (Cubic Bezier: `0.34, 1.56, 0.64, 1`) eğrisi tercih edilir.

---

## 8. ERİŞİLEBİLİRLİK VE KULLANICI DENEYİMİ (ACCESSIBILITY)

*   **Touch Targets (Dokunma Alanları):** Her buton, checkbox ve tıklanabilir ikonun minimum fiziksel dokunma alanı **48dp x 48dp** olacak şekilde tasarlanmıştır. Bu sayede hatalı tıklamalar önlenir.
*   **Color Contrast (Renk Kontrastı):** Dark Mode'daki metinler saf beyaz yerine `#F8FAFC` (Slate 50) tonundadır. Bu sayede siyah arka plandaki parlama (halo) ve göz yorulması engellenir.
*   **Light / Dark Mode Uyum Simetrisi:** Dark mode sonradan eklenmiş bir yama gibi değil; renk paleti kısmında tanımlandığı üzere mat antrasit tonlar ve özel parlayan turuncu odak çizgileriyle en baştan tasarlanmıştır.

---

### Tasarım Sisteminin Jetpack Compose Tarafındaki Teknik Altyapısı
Tüm bu görsel belirteçler ve kurallar, projedeki `/app/src/main/java/com/example/ui/theme/` altındaki `Color.kt`, `Type.kt` ve `Theme.kt` dosyalarında kodlanmıştır. Ayrıca tekrar kullanılabilir arayüz bileşenleri olarak `/app/src/main/java/com/example/ui/components/` dizininde `SatGelsinLogo.kt` ve `SatGelsinDesignSystem.kt` dosyalarında Material 3 standartlarında hayata geçirilmiştir.
