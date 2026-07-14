# Sat Gelsin • Enterprise Super Admin Panel Sistem Tasarımı ve Mimari Dokümantasyonu

Bu doküman, **Sat Gelsin** ("Sat • Kirala • Takas Yap") platformunun tüm bileşenlerini, verilerini, kullanıcılarını, güvenlik mekanizmalarını, yapay zeka analizlerini ve finansal işlemlerini tek bir merkezden yöneten, web tabanlı responsive **Super Admin Paneli**'nin enterprise seviye mimarisini, veri şemalarını, kullanıcı akışlarını, tel kafes (wireframe) tasarımlarını ve yetkilendirme modellerini tanımlar.

---

## 1. PANEL TASARIM FELSEFESİ VE KULLANICI DENEYİMİ (UX/UI)

Super Admin Paneli; finansal veri analizlerinden yapay zeka denetimlerine, müşteri destek taleplerinden reklam ve kategori yönetimine kadar kritik operasyonları yürüten yöneticiler için tasarlanmıştır.

*   **Aesthetic Identity (Estetik Kimlik):** `/DESIGN_SYSTEM.md` standartlarına uygun olarak **Slate Navy Dark** (`#0F172A`) ve **Vibrant Orange** (`#E65100`) marka renkleriyle modern bir antrasit/koyu tema ve buna tam uyumlu aydınlık (light) mod sunar.
*   **Grid ve Düzen:** 12 sütunlu fluid grid sistemi kullanılarak geniş ekranlardan mobil cihazlara kadar kusursuz responsive performans sağlar.
*   **Sidebar & Topbar Yapısı:**
    *   **Sidebar (Sol Menü):** Sabitlenebilir veya daraltılabilir (collapsible) yapıda, hiyerarşik gruplandırılmış Material Symbols ikonları içeren gezinme çubuğu.
    *   **Topbar (Üst Çubuk):** Bildirim merkezi, hızlı arama motoru, profil ve rol göstergesi ile Dark/Light tema anahtarı.
*   **Bileşen Tabanlı Tasarım (Component-Based UX):** Tüm grafikler, tablolar ve işlem pencereleri tekrar kullanılabilir "Widget" ve "Card" bileşenleri halinde kapsüllenmiştir.

---

## 2. MODÜLER SİSTEM DETAYLARI

### 2.1. DASHBOARD (YÖNETİM PANELİ ANA SAYFASI)
Yöneticinin sisteme giriş yaptığında karşılaştığı, uygulamanın anlık sağlık durumunu (health index) ve büyüme eğilimini gösteren interaktif kontrol merkezidir.

#### Metrik Kartları (Kritik KPI'lar):
*   **Kullanıcı Metrikleri:** Toplam Üye, Aktif Üye (Anlık/Son 24s), Günlük Yeni Üye, Premium Üye Sayısı.
*   **İlan Metrikleri:** Bugünkü İlan Girişi, Yayındaki İlanlar, Bekleyen İlanlar (`pending_ai` veya onay bekleyen), Pasif İlanlar.
*   **Döngü Metrikleri:** Satılan İlanlar, Kiralanan İlanlar, Takaslanan İlanlar.
*   **Güvenlik & Operasyon:** Kimlik Doğrulama Bekleyen Başvurular (KYC Queue), Yapay Zeka (Gemini API) Kullanım Sayısı.
*   **Finansal Durum:** Günlük Ciro/Gelir, Aylık Projeksiyonel Ciro (Dynamic Revenue).

#### İnteraktif Grafikler (Real-time Charts):
*   **Gelir ve Komisyon Grafiği:** Vico/D3 tabanlı, günlük ve aylık gelir kırılımlarını gösteren çoklu çizgi grafik (Multi-line Chart).
*   **Döngü Dağılımı (Sat/Kirala/Takas):** İşlem oranlarını pasta grafiği (Pie Chart) veya halka grafiği (Donut Chart) ile görselleştirme.
*   **Kullanıcı Edinme ve Aktivite:** Günlük aktif kullanıcı (DAU) ve yeni kayıt eğilim grafiği.
*   **Son İşlemler Tablosu (Feed):** Son yapılan işlemler (teklif kabulleri, KYC yüklemeleri, ödemeler) anlık akan bildirim akışı (Live Stream Feed).

---

### 2.2. KULLANICI YÖNETİMİ (USER MANAGEMENT)
Sistemdeki tüm bireysel, premium ve kurumsal kullanıcıların yaşam döngüsünü kontrol eden kapsamlı modüldür.

*   **Listeleme ve Gelişmiş Filtreleme:** Rol, KYC durumu, kayıt tarihi, üyelik tipi, banlılık durumu ve AI Güven Puanı (AI Trust Score) aralıklarına göre çok kriterli filtreleme.
*   **Kullanıcı Detay Kartı (User 360 View):**
    *   **Kişisel Bilgiler:** Telefon, e-posta, hesap açılış tarihi, son aktif IP ve cihaz bilgileri (OS, model, uygulama versiyonu).
    *   **KYC Paneli:** Yüklenen kimlik görselleri, selfie eşleştirme oranı ve yapay zeka canlılık (Liveness) doğrulama skorları.
    *   **Finansal İstatistikler:** Toplam harcama, satılan/kiralanan ilan sayısı, iptal edilen işlemler ve aktif paketler.
    *   **Güvenlik & Raporlama:** Hakkında yapılmış şikayetler, moderatör notları, dolandırıcılık analiz geçmişi ve AI Güven Puanı gidişatı.
*   **Aksiyonlar:**
    *   *Rol Değiştirme (Kullanıcı <-> Moderator <-> Destek vb.)*
    *   *Kullanıcı Askıya Alma / Süreli ve Süresiz Banlama / Ban Kaldırma*
    *   *Premium Hak Tanımlama veya İptali*
    *   *E-posta ve Telefon Manuel Doğrulama*
    *   *KYC Onay / Red ve Reddetme Gerekçesi ile Kullanıcıya Bildirim Gönderme*

---

### 2.3. İLAN YÖNETİMİ (LISTING MANAGEMENT)
Platformdaki satılık, kiralık ve takaslık ilanların pazar yeri kurallarına uygunluğunu, yapay zeka çıktılarını ve raporlarını denetleyen modüldür.

*   **İlan Filtreleme:** İl/İlçe, Kategori, Fiyat Aralığı, İlan Türü (Sat/Kirala/Takas), İlan Durumu (Aktif, Beklemede, Reddedildi, Satıldı, Kiralandı, Takaslandı) ve Raporlanma Sayısı (Report Count).
*   **Yapay Zeka Analiz Görüntüleyicisi (AI Audit Hub):**
    *   *Gemini AI Güven Puanı (Trust Score - 100 üzerinden).*
    *   *Dolandırıcılık Analizi (Fraud Flags) ve Riskli Kelime/Görsel Tespiti.*
    *   *Fiyat Öneri Aralığı Uyumluluğu (Fiyatın piyasa ortalamasından sapma oranı).*
    *   *Eksik Nitelik Listesi (Araç kaporta durumu, emlak cephesi vb. AI tarafından tespit edilenler).*
*   **Sanal Performans Metrikleri:** İlan Görüntülenme Sayısı, Favoriye Ekleme Oranı, İlan Altında Başlatılan Sohbet Sayısı ve Alınan Teklif Sayısı.
*   **Aksiyonlar:** İlan Düzenleme, Silme, Pasife Alma, Doğrudan Yayınlama, Reddetme (Gerekçeli ve Push Bildirim tetiklemeli).

---

### 2.4. VİTRİN VE REKLAM YÖNETİMİ (SHOWCASE & AD MANAGEMENT)
Platformun gelir üretici yüzü olan vitrin alanlarının, sponsorlu içeriklerin ve banner reklamlarının yönetildiği modüldür.

*   **Vitrin Alanları:** "Öne Çıkanlar", "Vitrin İlanları", "Acil Satılık" ve "Editörün Seçimi" bölümlerine ilan atama ve süre yönetimi.
*   **Banner & Slider Editörü:** Ana sayfa, kategori sayfaları ve popup reklamlar için sürükle-bırak görsel yükleme, hedef URL bağlantılama, gösterim tarihi planlama ve gösterim/tıklama (CTR) analitiği.
*   **Google AdMob Entegrasyonu:** AdMob reklam birimlerinin ID yönetimi, gösterim sıklığı (Frequency Capping) ayarları ve gelir raporlaması.

---

### 2.5. KATEGORİ VE DİNAMİK ALAN YÖNETİMİ (CMS-KATEGORİ)
Uygulamanın esnek yapısını koruyan ve yeni dikey pazarlara açılmasını sağlayan sürükle-bırak kategori mimarisidir.

*   **Kategori Ağacı (Category Tree):** Sınırsız derinlikte alt kategori oluşturma, silme, düzenleme ve sıralama (drag-and-drop hierarchy).
*   **Dinamik Alan Tanımlama (Custom Attributes Engine):**
    *   *Araç Kategorisi:* Marka, Model, Yıl, Kilometre, Yakıt, Vites, Hasar Durumu (AI kontrollü).
    *   *Emlak Kategorisi:* Oda Sayısı, Brüt/Net m², Bina Yaşı, Bulunduğu Kat, Isıtma Tipi, Cephe.
    *   *Elektronik Kategorisi:* Garanti Durumu, Kutu/Fatura Var mı, Tamir Geçmişi.
*   **Kategori İkonu & Stil Yönetimi:** SVG formatında kategori ikonları yükleme ve `/DESIGN_SYSTEM.md` standartlarında etiket renkleri belirleme.

---

### 2.6. FİYATLANDIRMA VE FİNANS (PRICING & REVENUE)
Platform gelir modelinin, komisyon oranlarının ve kampanyaların ayarlandığı finans kontrol paneli.

*   **Premium / Kurumsal Paket Tanımları:** İlan yayınlama limitleri, öncelikli listeleme süreleri ve otomatik güncelleme hakları içeren üyelik paketleri.
*   **Vitrin & Reklam Tarifeleri:** Günlük, haftalık öne çıkarma ve acil satılık ücretlendirme tabloları.
*   **Akıllı Komisyon Motoru:** Kiralama ve satış işlemlerinden alınacak platform hizmet bedeli yüzdeleri ve minimum-maksimum limitleri.
*   **Kupon & İndirim Yönetimi:** Belirli tarihlerde veya belirli kategorilerde geçerli indirim kodları (Promo Codes) üretimi ve kullanım takibi.

---

### 2.7. KİMLİK DOĞRULAMA & KYC GÜVENLİK MERKEZİ (KYC QUEUE)
Platformdaki dolandırıcılığı sıfırlayan, güvenli satıcı kimliği oluşturma kuyruğudur.

*   **Doğrulama Havuzu:** Bekleyen tüm başvurular, başvuru süresi önceliğine göre sıralanır.
*   **Eşleştirme Ekranı:**
    *   *Yüklenen Kimlik/Ehliyet/Pasaport Görselleri.*
    *   *Cihaz kamerasından çekilen Canlı Selfie (Liveness Picture).*
    *   *ML Kit Face Match ve Liveness AI Analiz Sonuçları (% eşleşme skoru).*
*   **Aksiyonlar:** Doğrudan Onaylama (`role -> verified_user`), Reddetme (not ekleyerek), Eksik belge nedeniyle tekrar başvuru talep etme.

---

### 2.8. DESTEK MERKEZİ VE ŞİKAYETLER (SUPPORT HUB)
Kullanıcı deneyimini en üst seviyede tutan, gerçek zamanlı destek ve anlaşmazlık çözüm modülüdür.

*   **Canlı Destek Sistemi:** Firebase Firestore akışları üzerinden kullanıcılar ile admin/destek personeli arasında anlık mesajlaşma.
*   **Talep Yönetimi (Ticketing):** Destek taleplerinin açılması, öncelik atanması (Düşük, Orta, Yüksek, Kritik), personele atanması ve çözümlenmesi.
*   **Anlaşmazlık Çözümü (Dispute Resolution):** Kiralama veya takas işlemlerinde alıcı ile satıcı arasında çıkan sorunların çözümü için tarafların mesaj geçmişlerini, işlem detaylarını ve kanıtları inceleme ekranı.
*   **Sıkça Sorulan Sorular (SSS):** Uygulama içi yardım merkezi ve dinamik SSS ekleme/çıkarma paneli.

---

### 2.9. CMS (İÇERİK YÖNETİM SİSTEMİ)
Uygulama içi statik sayfaların ve yasal dokümanların yönetildiği zengin metin (Rich Text / Markdown) editörüdür.

*   *Yönetilen Sayfalar:* Hakkımızda, KVKK Metni, Gizlilik Politikası, Kullanım Şartları, Çerez Politikası, İletişim Bilgileri.
*   *Blog:* İkinci el ekonomisi, takas rehberleri ve kiralama güvenliği üzerine SEO uyumlu blog yazıları yayınlama ve kategori etiketleri ekleme.

---

### 2.10. SEO AYARLARI VE ALTYAPI
Web tabanlı arama sonuçlarında üst sıralarda yer almak için dinamik meta yapılandırmasıdır.

*   *Dinamik Meta:* İlan detayları, blog yazıları ve kategoriler için otomatik meta başlık ve açıklama şablonları.
*   *Sitemap & Robots:* Google botları için sitemap.xml ve robots.txt dosyalarının panel üzerinden anlık güncellenmesi.
*   *301 Yönlendirmeleri:* Değişen veya silinen eski ilan linklerinin yeni kategori sayfalarına yönlendirilmesi.

---

### 2.11. UYGULAMA AYARLARI VE SİSTEM SWITCHER
Platformun global değişkenlerini ve çalışma modlarını belirleyen anahtar panelidir.

| Parametre Sınıfı | Parametre Adı | Türü | İşlevi |
| :--- | :--- | :---: | :--- |
| **Marka Ayarları** | Uygulama Adı, Logo, Favicon | Dosya / Yazı | Platform marka kimliğinin güncellenmesi. |
| **Bölgesel** | Dil, Saat Dilimi, Para Birimi | Seçim Kutusu | Türkiye (TRY) ön tanımlı, çoklu dil hazırlığı. |
| **Sistem Modları** | Bakım Modu (Maintenance Mode) | Switch (Aç/Kapat)| Sistemi anlık güncelleme ekranına alma. |
| **Erişim Kontrolleri**| Yeni Kayıtları Aç/Kapat | Switch | Olağanüstü durumlarda üye alımını durdurma. |
| **Özellik Anahtarları**| AI (Gemini) Servisi Aç/Kapat | Switch | Gemini API bütçe kontrolü için anlık kapatabilme. |
| **Özellik Anahtarları**| Mesajlaşma / Bildirimler Aç/Kapat| Switch | Sistem bakımında sohbeti dondurabilme. |

---

### 2.12. API VE ENTEGRASYON YÖNETİMİ
Üçüncü parti servislerin bağlantı anahtarlarını, bütçelerini ve webhook çağrılarını denetleyen teknik panelyüzüdür.

*   *Yönetilen Servisler:* Gemini API, Firebase API, Google Maps Platform, OneSignal (Push), SMS Gateway (İleti Merkezi/Netgsm), SMTP Mail Sunucusu, AWS S3/Firebase Storage.
*   *Webhook Logs:* Harici servislerden gelen callback ve webhook isteklerinin başarı oranları (HTTP status codes) ve hata detayları.

---

### 2.13. LOG SİSTEMİ (AUDIT LOGS)
Platform üzerinde kimin, ne zaman, hangi işlemi yaptığını gösteren ve değiştirilemeyen (read-only) güvenlik günlüğüdür.

*   **Admin Hareketleri Logu (Admin Audit Trail):** "Admin X, Kullanıcı Y'yi banladı", "Moderator Z, İlan T'yi sildi" şeklinde detaylı loglar.
*   **Hata ve API Logları:** Sistem çökme raporları, API gecikme süreleri, Gemini API sorgu süreleri ve Firebase kota aşımları.
*   **Güvenlik Logları:** Arka arkaya başarısız giriş denemeleri, şüpheli IP adresleri, aynı cihazdan yapılan çoklu kayıt denemeleri.

---

## 3. ROL TABANLI YETKİLENDİRME (RBAC) VE YETKİ MATRİSİ

Super Admin Panelinde görev yapan personelin rolleri ve yetki sınırları katı kurallarla ayrılmıştır.

```text
Süper Admin (Tam Yetki)
   │
   ├──> Admin (Teknik ve Finansal Yapılandırmalar Hariç Her Şey)
   │     │
   │     ├──> Finans (Sadece Ödemeler, Faturalar, Gelir Raporları)
   │     │
   │     ├──> Moderator (İlan Onay/Red, KYC Kontrolü, Kullanıcı Banlama)
   │     │
   │     ├──> Editör (CMS, Blog, SEO, Banner ve Slider Yönetimi)
   │     │
   │     └──> Destek Personeli (Canlı Destek, Talepler, Şikayet İnceleme)
```

### Rol Bazlı Detaylı Yetki Tablosu

| Modül / Aksiyon | Super Admin | Admin | Finans | Moderator | Editör | Destek |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **Sistem Ayarları & API Keys** | ✔ | ✖ | ✖ | ✖ | ✖ | ✖ |
| **Rol Atama / Rol Değiştirme** | ✔ | ✖ | ✖ | ✖ | ✖ | ✖ |
| **Finansal Ayarlar / Komisyon**| ✔ | ✔ | ✔ (Sadece Oku)| ✖ | ✖ | ✖ |
| **Kullanıcı Banlama / Kaldırma**| ✔ | ✔ | ✖ | ✔ | ✖ | ✖ |
| **KYC Başvurusu Onaylama** | ✔ | ✔ | ✖ | ✔ | ✖ | ✖ |
| **İlan Silme / Yayınlama** | ✔ | ✔ | ✖ | ✔ | ✖ | ✖ |
| **Banner & Slider Ekleme** | ✔ | ✔ | ✖ | ✖ | ✔ | ✖ |
| **Blog Yazısı / CMS Güncelleme**| ✔ | ✔ | ✖ | ✖ | ✔ | ✖ |
| **Canlı Destek Yanıtı Yazma** | ✔ | ✔ | ✖ | ✖ | ✖ | ✔ |
| **Sistem Loglarını İnceleme** | ✔ | ✔ (Sınırlı) | ✖ | ✖ | ✖ | ✖ |

---

## 4. VERİTABANI İLİŞKİLERİ VE FIRESTORE TASARIMI (ADMIN MODÜLLERİ)

Super Admin modüllerinin veritabanı tasarımı, ana kullanıcı tablosuna yük getirmeyecek şekilde tasarlanmış ek Firestore koleksiyonlarından oluşur.

### 4.1. AdminLogs (Koleksiyon)
Moderatör ve adminlerin yaptığı tüm operasyonların kalıcı kaydı.
*   **Doküman ID:** `logId` (UUID)
*   **Alanlar:**
    ```json
    {
      "logId": "string",
      "adminId": "string (Users.uid)",
      "adminName": "string",
      "actionType": "string (ban_user | delete_listing | approve_kyc | update_settings | change_role)",
      "targetId": "string (etkilenen userId, listingId vb.)",
      "details": "string (Örn: 'aliosmanssahin@gmail.com kullanıcısı banlandı.')",
      "ipAddress": "string",
      "userAgent": "string",
      "timestamp": "timestamp"
    }
    ```
*   **İndeksler:** `adminId` ASC + `timestamp` DESC

### 4.2. SupportTickets (Koleksiyon)
Kullanıcıların oluşturduğu destek talepleri.
*   **Doküman ID:** `ticketId`
*   **Alanlar:**
    ```json
    {
      "ticketId": "string",
      "userId": "string (Users.uid)",
      "subject": "string",
      "category": "string (payment | listing_issue | technical | kyc_dispute)",
      "status": "string (open | in_progress | resolved | closed)",
      "priority": "string (low | medium | high | critical)",
      "assignedTo": "string (Users.uid - atanan destek personeli)?",
      "messages": [
        {
          "senderId": "string",
          "senderName": "string",
          "message": "string",
          "timestamp": "timestamp"
        }
      ],
      "createdAt": "timestamp",
      "updatedAt": "timestamp"
    }
    ```

### 4.3. SystemSettings (Koleksiyon)
Tek bir dokümanda platform genelindeki tüm parametreleri ve özellik anahtarlarını barındırır.
*   **Doküman ID:** `global_config` (Tekil Doküman)
*   **Alanlar:**
    ```json
    {
      "appName": "string",
      "logoUrl": "string",
      "splashLogoUrl": "string",
      "maintenanceMode": "boolean",
      "registrationEnabled": "boolean",
      "listingCreationEnabled": "boolean",
      "aiServiceEnabled": "boolean",
      "messagingEnabled": "boolean",
      "notificationsEnabled": "boolean",
      "commissionRates": {
        "sales": "double (yüzde)",
        "rentals": "double (yüzde)"
      },
      "minAppVersion": {
        "android": "string",
        "ios": "string"
      }
    }
    ```

---

## 5. USER FLOW (KULLANICI AKIŞ ŞEMASI)

Aşağıdaki akış şeması, bir yöneticinin Super Admin Paneline giriş yapmasından, şüpheli bir ilanı yapay zeka desteğiyle inceleyip aksiyon almasına kadar olan süreci tanımlar:

```text
[Yönetici Web Giriş Ekranı]
            │
            ▼
[Oturum Açma ve Rol Doğrulama (Firebase Auth)]
            │
    ┌───────┴───────┐
    ▼               ▼
[Rol != Admin]   [Rol == Admin / Super Admin / Moderator]
    │               │
    ▼               ▼
[Erişim Reddedildi]  [Dashboard Ekranına Yönlendirme (Görsel Grafikler Yüklenir)]
                    │
                    ▼
            [Menüden İlan Yönetimine Geçiş]
                    │
                    ▼
            [İlan Listesinden Şüpheli İlan Seçimi (Yüksek Raporlu)]
                    │
                    ▼
            [Detay Görüntüleme & AI Analiz Bloklarının İncelenmesi]
                    │
                    ├──> (AI Trust Score < 30 & Dolandırıcılık Bayrakları Açık)
                    │     │
                    │     ▼
                    │  [İlanı Reddet & Sil] -> [Kullanıcıyı Banla] -> [AdminLog Kaydet]
                    │
                    └──> (Piyasa Sapması Normal & Görsel Kanıtlar Temiz)
                          │
                          ▼
                       [İlanı Yayınla (Statü: active)] -> [Favori Alanlarına Taşı]
```

---

## 6. SİSTEM WIREFRAME (TEL KAFES) YAPISI

Admin Panelinin web tarayıcılarındaki görsel yerleşimi responsive 3-kolon yapısı üzerine kurulmuştur.

```text
+---------------------------------------------------------------------------------------------------+
|  [SG] Sat Gelsin Admin  |  Arama yap... [Büyüteç]   |   (Dark Mode)   (Bildirim)   [Yönetici Profil]  |
+-------------------------+---------------------------+---------------------------------------------+
|  [Menü]                 |  DASHBOARD (KPI & ANALYTICS)                                            |
|  * Dashboard            |  +-------------------+ +-------------------+ +-------------------+      |
|  * Kullanıcılar         |  | Toplam Kullanıcı  | | Yayındaki İlanlar | | Aylık Toplam Ciro |      |
|  * İlan Yönetimi        |  | 248.512           | | 42.109            | | ₺892.400          |      |
|  * Vitrin & Reklam      |  +-------------------+ +-------------------+ +-------------------+      |
|  * Kategori CMS         |                                                                         |
|  * Kimlik Doğrulama     |  GELİR VE İŞLEM GRAFİKLERİ                                              |
|  * Destek & Talepler    |  +-------------------------------------------------------------------+  |
|  * Uygulama Ayarları    |  |                                                                   |  |
|  * API & Integrations   |  |   [Grafik Alanı: Günlük Ciro ve Yapay Zeka Sorgu Dağılımı]        |  |
|  * Audit Logs           |  |                                                                   |  |
|                         |  +-------------------------------------------------------------------+  |
|                         |                                                                         |
|                         |  YENİ KYC BAŞVURULARI VE ŞÜPHELİ İLAN KUYRUĞU                           |
|                         |  +------------------------------------------+ +-----------------------+  |
|                         |  | Kullanıcı / Kimlik  | Liveness % | İşlem | | İlan Adı   | Şikayet  |  |
|                         |  |---------------------|------------|-------| |------------|----------|  |
|                         |  | Ali Osman Şahin     | 98%        | [Gör] | | iPhone 15  | 14 Kez   |  |
|                         |  | Merve Yılmaz        | 45% (Risk) | [Gör] | | Araba      | 2 Kez    |  |
|  [Çıkış Yap]            |  +------------------------------------------+ +-----------------------+  |
+-------------------------+-------------------------------------------------------------------------+
```

---

## 7. GÜVENLİK VE PERFORMANS PLANI (ENTERPRISE STANDARD)

### 7.1. Güvenlik ve API Koruma Planı
1.  **JWT ve Session Yönetimi:** Firebase Auth token'ları, tarayıcı tarafında `HttpOnly Cookie` veya şifrelenmiş `Secure Storage` üzerinde saklanır. Token geçerlilik süresi 1 saattir, `Refresh Token` rotasyonu sıkı güvenlik kurallarıyla yapılır.
2.  **IP Beyaz Listesi (IP Whitelisting):** Super Admin yetkililerine sadece tanımlanmış şirket IP'leri veya güvenli VPN ağları üzerinden erişim izni tanımlanır.
3.  **İki Aşamalı Doğrulama (2FA):** Admin düzeyindeki oturum açma işlemlerinde, Google Authenticator veya Firebase SMS OTP doğrulaması zorunludur.

### 7.2. Performans ve Ölçeklenebilirlik Planı
1.  **Sanal Tablolar (Virtual Scrolling / Pagination):** Milyonlarca log veya ilan verisi içeren tablolar, DOM şişmesini önlemek için sanal kaydırma (Virtual Scroll) ve sunucu taraflı sayfalama (Server-side Pagination) ile yüklenir.
2.  **Önbellekleme Katmanı (Redis Cache):** Uygulama ayarları, kategori ağacı ve vitrin ilanları gibi statik veya yarı-statik veriler veri tabanına her seferinde sorgu atmamak için Redis önbelleğinde tutulur.
3.  **Bölge Dağıtımı (Multi-Region Deploy):** Firestore ve web barındırma (Firebase Hosting / Google Cloud Run) altyapısı, minimum gecikme süresi (low latency) için Türkiye'ye en yakın coğrafyadaki `europe-west3` (Frankfurt) bölgesinde konumlandırılır.
