# Sat Gelsin • Enterprise Sistem Mimarisi ve Veritabanı Tasarım Dokümantasyonu

Bu doküman, **Sat Gelsin** ("Sat • Kirala • Takas Yap") platformunun kurumsal (enterprise) düzeyde ölçeklenebilir, yüksek performanslı, güvenli ve yapay zeka (Gemini API) destekli sistem mimarisini, Firestore veritabanı tasarımlarını, güvenlik kurallarını ve kullanıcı yetkilendirme matrislerini tanımlar.

---

## 1. STATE MANAGEMENT SEÇİMİ VE GEREKÇESİ

Platformun durum yönetimi (State Management) mimarisi için **Flutter Riverpod (AsyncNotifier & StateNotifier)** seçilmiştir.

### Gerekçeler:
1.  **Compile-Time Safety (Derleme Zamanı Güvenliği):** Riverpod, çalışma zamanı (runtime) yerine derleme zamanında bağımlılık hatalarını yakalar. Bu da uygulamanın kilitlenme (crash) oranlarını sıfıra indirir.
2.  **No Context Dependency (Context Bağımsızlığı):** Riverpod sağlayıcılarına (providers) `BuildContext` olmadan da erişilebilir. Bu sayede servis katmanları, arka plan bildirim servisleri ve WebSocket bağlantıları ui katmanına bağımlı kalmadan durum güncelleyebilir.
3.  **Modern Code Generation (`riverpod_generator`):** Gelişmiş veri akışlarında boilerplate kodu azaltır, `ref.watch` ve `ref.keepAlive()` mekanizmalarıyla hafıza optimizasyonunu otomatik yönetir.
4.  **Asynchronous Data Handling (`AsyncValue`):** Firebase ve Gemini API'den gelen asenkron akışları (streams/futures) otomatik olarak `Loading`, `Data`, `Error` durumlarına bölerek UI katmanına hatasız aktarır.

---

## 2. PROJE DOSYA YAPISI (FOLDER STRUCTURE)

Uygulama, **Feature-First (Özellik Öncelikli) Clean Architecture** prensiplerine göre tasarlanmıştır. Bu yapı, ekiplerin birbirini engellemeden paralel modüller geliştirmesini sağlar.

```text
lib/
├── main.dart                  # Uygulama giriş noktası ve global konfigürasyonlar
├── core/                      # Tüm uygulamada paylaşılan altyapı modülleri (Feature-agnostic)
│   ├── constants/             # Uygulama içi sabitler (renk kodları, spacing, kenarlıklar)
│   ├── theme/                 # Sat Gelsin Light/Dark mod temaları ve tasarım belirteçleri
│   ├── network/               # Gemini REST istemcisi, Firebase API wrapper, interceptors
│   ├── database/              # Yerel önbellekleme (Hive / Isar / SQLite) konfigürasyonları
│   ├── navigation/            # GoRouter tabanlı rotalama ve geçiş animasyonu kuralları
│   ├── utils/                 # Resim sıkıştırma, tarih formatlayıcılar, validasyonlar
│   └── errors/                # Exception ve Failure tanımları
├── shared/                    # Uygulama genelinde paylaşılan UI bileşenleri
│   ├── widgets/               # SatGelsinButton, SatGelsinTextField, Shimmer, Dialogs
│   └── models/                # Genel veri modelleri (örn: BaseUser, Currency)
├── services/                  # Global uygulama servisleri (Single Responsibility)
│   ├── auth_service.dart      # Firebase Auth entegrasyonu
│   ├── storage_service.dart   # Firebase Storage dosya yükleme ve sıkıştırma servisi
│   ├── notification_service.dart # FCM ve Local Notifications yönetimi
│   ├── gemini_ai_service.dart # Gemini API prompt ve görsel analiz motoru
│   ├── analytics_service.dart # Firebase Analytics etkinlik izleme servisi
│   └── crash_reporting.dart   # Crashlytics ve performans izleme tetikleyicileri
└── features/                  # İş kurallarına göre ayrılmış ana modüller
    ├── auth/                  # Giriş yap, Kayıt ol, Şifre sıfırla, Telefon/2FA doğrulama
    ├── home/                  # Ana sayfa ilan akışı, öne çıkanlar, banner reklamları
    ├── listing/               # İlan detayı, İlan oluşturma, Düzenleme, Fiyat geçmişi, Teklifler
    ├── chat/                  # Sohbet odaları, gerçek zamanlı mesajlaşma, resim/konum paylaşımı
    ├── profile/               # Kullanıcı detayları, ilanlarım, KYC durumu, ayarlar
    ├── search/                # Gelişmiş arama, mesafe/kategori filtreleme, arama geçmişi
    ├── favorites/             # Kaydedilen ilanlar, favori aramalar ve alarm takibi
    └── kyc/                   # Kimlik yükleme, Selfie canlılık kontrolü, onay süreci
```

### Klasörlerin Görev Tanımları:
*   **core/**: Projenin kalbidir. Herhangi bir özelliğe bağımlı olmayan, değiştirildiğinde tüm uygulamayı etkileyen yapılandırmaları tutar.
*   **shared/**: Farklı ekranlarda birebir kullanılan ortak bileşenleri (custom kartlar, butonlar, textfield'lar) barındırır.
*   **services/**: Üçüncü parti API'ler, donanım sensörleri ve Firebase servisleriyle kurulan köprüleri barındıran stateless iş birimleridir.
*   **features/**: Her bir klasör kendi içerisinde `presentation` (ekranlar, kontrolörler), `domain` (modeller, usecase'ler) ve `data` (data sources, repolar) katmanlarını barındıran dikey bağımsız iş paketleridir.

---

## 3. VERİTABANI TASARIMI (FIRESTORE DATABASE SCHEMA)

Kurumsal ölçeklenebilirlik için Firestore koleksiyonları optimize edilmiş, yazma maliyetlerini düşürmek üzere denormalizasyon teknikleri (örn. sohbet listesinde son mesaj verisinin tutulması) uygulanmıştır.

### 3.1. Users (Koleksiyon)
Kullanıcı profil, rol ve KYC durum bilgilerini içerir.
*   **Doküman ID:** `uid` (Firebase Auth'tan gelen benzersiz anahtar)
*   **Alanlar:**
    ```json
    {
      "uid": "string",
      "email": "string",
      "phoneNumber": "string",
      "displayName": "string",
      "photoUrl": "string",
      "role": "string (guest | user | verified_user | premium | corporate | moderator | admin | super_admin)",
      "kycStatus": "string (not_started | pending | approved | rejected)",
      "kycDetails": {
        "verifiedAt": "timestamp?",
        "rejectionReason": "string?"
      },
      "createdAt": "timestamp",
      "updatedAt": "timestamp",
      "rating": "double (0.0 - 5.0)",
      "reviewCount": "int",
      "isOnline": "boolean",
      "lastActive": "timestamp",
      "fcmTokens": ["string"],
      "preferences": {
        "language": "string",
        "darkMode": "boolean",
        "pushEnabled": "boolean"
      }
    }
    ```
*   **İlişkiler:** listings, messages ve reviews dokümanları `uid` referansıyla ilişkilendirilir.
*   **İndeksler:** `role` ASC + `createdAt` DESC (Sorgulama optimizasyonu için).

### 3.2. Listings (Koleksiyon)
Satılık, kiralık ve takaslık ilanların ana depolama alanıdır.
*   **Doküman ID:** `listingId` (Otomatik oluşturulan UUID)
*   **Alanlar:**
    ```json
    {
      "listingId": "string",
      "userId": "string (Users.uid referansı)",
      "title": "string",
      "description": "string",
      "price": "double",
      "currency": "string (TRY | USD | EUR)",
      "category": "string",
      "subcategory": "string",
      "listingType": "string (sell | rent | trade)",
      "status": "string (active | pending_ai | sold | rented | inactive)",
      "imageUrls": ["string"],
      "location": {
        "geohash": "string",
        "latitude": "double",
        "longitude": "double",
        "address": "string"
      },
      "aiAnalysis": {
        "trustScore": "int (0 - 100)",
        "isRecommended": "boolean",
        "suggestedPriceRange": {
          "min": "double",
          "max": "double"
        },
        "extractedAttributes": "map",
        "riskFlags": ["string"]
      },
      "createdAt": "timestamp",
      "updatedAt": "timestamp"
    }
    ```
*   **İndeksler:** 
    *   `status` ASC + `category` ASC + `createdAt` DESC
    *   `location.geohash` ASC + `price` ASC

### 3.3. Chats (Koleksiyon)
İki kullanıcı arasındaki sohbet odası üst verileridir. Sohbet listesinin hızlıca yüklenmesi için denormalize edilmiş veriler içerir.
*   **Doküman ID:** `chatId` (SellersId_BuyersId_ListingId kombinasyonu)
*   **Alanlar:**
    ```json
    {
      "chatId": "string",
      "listingId": "string (Listings.listingId referansı)",
      "listingTitle": "string",
      "listingImageUrl": "string",
      "sellerId": "string (Users.uid)",
      "buyerId": "string (Users.uid)",
      "lastMessage": {
        "text": "string",
        "senderId": "string",
        "timestamp": "timestamp",
        "isRead": "boolean"
      },
      "typingStatus": {
        "sellerTyping": "boolean",
        "buyerTyping": "boolean"
      },
      "createdAt": "timestamp",
      "updatedAt": "timestamp"
    }
    ```

### 3.4. Messages (Alt Koleksiyon - Chats/{chatId}/messages)
Gerçek zamanlı gönderilen mesajların detaylarını tutar.
*   **Doküman ID:** `messageId` (Otomatik artan veya UUID)
*   **Alanlar:**
    ```json
    {
      "messageId": "string",
      "senderId": "string (Users.uid)",
      "text": "string",
      "imageUrl": "string?",
      "location": {
        "latitude": "double",
        "longitude": "double",
        "name": "string"
      }?,
      "offer": {
        "amount": "double",
        "status": "string (pending | accepted | rejected)"
      }?,
      "timestamp": "timestamp",
      "isRead": "boolean"
    }
    ```

### 3.5. Transactions (Koleksiyon)
Uygulama üzerinden gerçekleştirilen kiralama, takas veya satın alma işlemlerinin kayıt defteridir.
*   **Doküman ID:** `transactionId`
*   **Alanlar:**
    ```json
    {
      "transactionId": "string",
      "listingId": "string",
      "buyerId": "string",
      "sellerId": "string",
      "transactionType": "string (sell | rent | trade)",
      "status": "string (initiated | escow_pending | completed | cancelled)",
      "financials": {
        "amount": "double",
        "commission": "double"
      }?,
      "rentalPeriod": {
        "startDate": "timestamp",
        "endDate": "timestamp"
      }?,
      "tradeListingId": "string (takas edilen karşı ilan)?",
      "createdAt": "timestamp"
    }
    ```

---

## 4. KULLANICI ROLLERİ VE YETKİ MATRİSİ (RBAC)

| Yetenekler | Misafir | Normal Kullanıcı | Doğrulanmış Kullanıcı (KYC) | Premium Kullanıcı | Kurumsal Kullanıcı | Moderator | Admin |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **İlanları Görüntüleme/Arama**| ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |
| **İlan Verme (Sınırlı)** | ✖ | ✔ (Max 3) | ✔ (Max 10) | ✔ (Sınırsız) | ✔ (Sınırsız) | ✔ | ✔ |
| **Kirala & Takas Teklif Etme**| ✖ | ✖ | ✔ | ✔ | ✔ | ✔ | ✔ |
| **Sohbet Başlatma** | ✖ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |
| **Yorum & Puan Verme** | ✖ | ✖ | ✔ | ✔ | ✔ | ✔ | ✔ |
| **KYC Rozeti Alabilme** | ✖ | ✔ | ✔ (Sahip) | ✔ (Sahip) | ✔ (Sahip) | ✔ | ✔ |
| **Öncelikli Listeleme** | ✖ | ✖ | ✖ | ✔ (Sürekli) | ✔ (Sürekli) | ✔ | ✔ |
| **İlan Onaylama/Kaldırma** | ✖ | ✖ | ✖ | ✖ | ✖ | ✔ | ✔ |
| **Kullanıcı Engelleme/Ban** | ✖ | ✖ | ✖ | ✖ | ✖ | ✖ | ✔ |

---

## 5. AUTHENTICATION & KYC DOĞRULAMA AKIŞLARI

### 5.1. Çoklu Giriş (Omni-Auth) ve 2FA Akışı
1.  **Giriş:** Kullanıcı E-posta/Sifre, Google veya Apple Sign-In kullanarak sisteme kaydolur/giriş yapar.
2.  **Oturum Kontrolü:** Firebase ID Token alınır, JWT geçerliliği doğrulanır.
3.  **2FA Güvenlik Adımı (Seçmeli):** Kritik işlemler veya yüksek bütçeli kiralama/takas süreçlerinde, Firebase Phone Auth API entegrasyonuyla SMS OTP kodu gönderilerek iki aşamalı doğrulama zorunlu kılınır.

### 5.2. KYC (Müşterini Tanı) Doğrulama Akışı
Güvenli bir pazar yeri oluşturmak amacıyla doğrulanmış kimlik akışı şu adımları izler:
1.  **Kimlik Yükleme:** Kullanıcı, cihaz kamerasını kullanarak kimlik kartının ön/arka yüz fotoğraflarını çekip güvenli Firebase Storage klasörüne yükler.
2.  **Selfie Canlılık Kontrolü (Liveness Check):** ML Kit Face Detection ve Camera API yardımıyla kullanıcının canlılığı (göz kırpma, başı sağa/sola çevirme) anlık doğrulanır, fotoğraf kaydı alınır.
3.  **Onay Süreci:** Belgeler şifreli bir şekilde saklanır. Admin/Moderator onay ekranına düşer. Onaylandığında `role` değeri `verified_user` olarak güncellenir ve profile "Güvenli Satıcı" rozeti eklenir. Reddedilirse gerekçesiyle birlikte Push Bildirim gönderilir ve tekrar başvuru hakkı tanımlanır.

---

## 6. GÜVENLİK PLANI VE KURALLARI (SECURITY SPECIFICATION)

### 6.1. Firestore Security Rules (Güvenlik Kuralları)
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Yardımcı Fonksiyonlar
    function isSignedIn() {
      return request.auth != null;
    }
    function isOwner(userId) {
      return request.auth.uid == userId;
    }
    function getUserData() {
      return get(/databases/$(database)/documents/Users/$(request.auth.uid)).data;
    }
    function isAdmin() {
      return isSignedIn() && (getUserData().role == 'admin' || getUserData().role == 'super_admin');
    }
    
    // Users Koleksiyon Kuralları
    match /Users/{userId} {
      allow read: if isSignedIn();
      allow create: if isSignedIn() && isOwner(userId);
      allow update: if isSignedIn() && (isOwner(userId) || isAdmin()) && (request.resource.data.role == resource.data.role); // Rol değişikliği admin dışı engellenir.
    }
    
    // Listings Koleksiyon Kuralları
    match /Listings/{listingId} {
      allow read: if true; // Misafirler de görebilir
      allow create, update: if isSignedIn() && (isOwner(request.resource.data.userId) || isAdmin());
      allow delete: if isSignedIn() && (isOwner(resource.data.userId) || isAdmin());
    }

    // Chats & Messages Kuralları
    match /Chats/{chatId} {
      allow read, write: if isSignedIn() && (request.auth.uid == resource.data.sellerId || request.auth.uid == resource.data.buyerId || isAdmin());
      
      match /messages/{messageId} {
        allow read, write: if isSignedIn() && (request.auth.uid == get(/databases/$(database)/documents/Chats/$(chatId)).data.sellerId || request.auth.uid == get(/databases/$(database)/documents/Chats/$(chatId)).data.buyerId || isAdmin());
      }
    }
  }
}
```

### 6.2. Firebase Storage Rules (Dosya Yükleme Kuralları)
```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    
    // İlan fotoğrafları kuralları
    match /listings/{listingId}/{allPaths=**} {
      allow read: if true;
      allow write: if request.auth != null 
                   && request.resource.size < 5 * 1024 * 1024 // Maksimum 5MB resim boyutu
                   && request.resource.contentType.matches('image/.*'); // Sadece resim formatı
    }
    
    // KYC Kimlik belgeleri kuralları
    match /kyc/{userId}/{allPaths=**} {
      allow read: if request.auth != null && (request.auth.uid == userId || firestore.get(/databases/(default)/documents/Users/$(request.auth.uid)).data.role == 'admin');
      allow write: if request.auth != null && request.auth.uid == userId && request.resource.size < 8 * 1024 * 1024;
    }
  }
}
```

### 6.3. API Güvenliği, Spam Önleme ve KVKK
*   **Rate Limiting:** Chat mesajı gönderme sıklığı cihaz tabanlı saniyede en fazla 3 mesajla sınırlandırılmıştır.
*   **Spam Koruması:** Gemini AI, yeni ilan yükleme aşamasında açıklamayı otomatik denetler. Tekrarlanan veya yanıltıcı metin saptandığında ilanı "beklemede" (`pending_ai`) statüsüne çeker.
*   **KVKK / GDPR Uyumluluğu:** KYC belgeleri doğrulama tamamlandıktan 30 gün sonra otomatik olarak Storage'dan silinecek şekilde Firebase Functions ile tasarlanmıştır. Kullanıcı silme talebi yaptığında "Hesabımı Sil" fonksiyonu tüm kişisel verileri (Users, Chats, KYC) tamamen temizler (Right to be Forgotten).

---

## 7. PERFORMANS VE ANALYTICS PLANI

### 7.1. Performans Optimizasyonu
*   **Lazy Loading ve Infinite Scroll:** listings akışı bir kerede en fazla 10 adet ilan çekilecek şekilde tasarlanmıştır. Liste kaydırıldıkça Firestore `startAfter(lastDocument)` metoduyla sonraki sayfalar yüklenir.
*   **Görsel Sıkıştırma (Coil/Thumbnail):** Uygulama, görselleri Firebase Storage'a yüklemeden önce mobil cihaz üzerinde `flutter_image_compress` kütüphanesiyle kalitesini kaybetmeden sıkıştırır (Max 1200px genişlik, %80 kalite).
*   **Çevrimdışı Desteği (Offline Cache):** Firestore yerel önbelleklemesi (Persistence) aktiftir. İnternet olmasa dahi kullanıcı favorilerini, eski sohbet mesajlarını ve profil bilgilerini anında görebilir.

### 7.2. Analytics Metrikleri (FCM & Firebase Analytics)
Uygulama içi stratejik kararlar alabilmek için şu metrikler anlık izlenir:
1.  **Günlük/Aylık Aktif Kullanıcı (DAU/MAU):** Oturum açma sıklığı takibi.
2.  **En Popüler Kategoriler ve Arama Terimleri:** Algoritmik öne çıkarmalar için.
3.  **Gemini AI Kullanım Verimliliği:** Yapay zekanın sağladığı fiyat önerilerinin ilan sahipleri tarafından kabul edilme yüzdesi.
4.  **İşlem Dönüşüm Hunisi (Conversion Funnel):** Detay Görüntüleme -> Teklif Verme -> Takas/Kiralama Tamamlama adımlarının analizi.

---

## 8. SİSTEM MİMARİSİ DIYAGRAMLARI VE AKIŞ ŞEMALARI

### 8.1. Sistem Mimarisi Diyagramı (Görsel ASCII Gösterimi)

```text
+-------------------------------------------------------------------------------+
|                                  FLUTTER UI                                   |
|   +-------------------+    +----------------------+    +-------------------+  |
|   |   Home Screen     |    |  Listing Detail Sc.  |    |    Chat Screen    |  |
|   +-------------------+    +----------------------+    +-------------------+  |
+---------------------------------------+---------------------------------------+
                                        | (ref.watch / ref.listen)
+---------------------------------------v---------------------------------------+
|                               RIVERPOD PROVIDERS                              |
|   +-------------------+    +----------------------+    +-------------------+  |
|   |  HomeNotifier     |    |   ListingNotifier    |    |   ChatNotifier    |  |
|   +-------------------+    +----------------------+    +-------------------+  |
+---------------------------------------+---------------------------------------+
                                        | (Repository Interface Calls)
+---------------------------------------v---------------------------------------+
|                            DOMAIN & REPOSITORY LAYERS                         |
|   +-----------------------------------------------------------------------+   |
|   |                     AppRepository / AppRepositoryImpl                 |   |
|   +-----------------------------------------------------------------------+   |
+---------------------------------------+---------------------------------------+
                                        | (Service Delegations)
+---------------------------------------v---------------------------------------+
|                               SERVICE LAYERS                                  |
|   +------------------+  +------------------+  +-------------+  +-----------+  |
|   |   AuthService    |  |  GeminiAIService |  | ChatDao/Db  |  | PushServ. |  |
|   +------------------+  +------------------+  +-------------+  +-----------+  |
+---------+------------------------+-------------------+---------------+--------+
          |                        |                   |               |
+---------v--------+      +--------v---------+      +--v-------+  +----v----+
|  Firebase Auth   |      | Google Gemini API|      | SQLite / |  | Firebase|
|                  |      |                  |      | Room DB  |  | Cloud M.|
+------------------+      +------------------+      +----------+  +---------+
```

### 8.2. Gemini AI Entegrasyon Akışı

```text
[Kullanıcı Fotoğraf & Eksik Bilgiler Ekler]
                   |
                   v
   [Gemini Multimodal Görsel Analizi]
                   |
   +---------------+---------------+
   |                               |
   v                               v
[Görsel Kalite / Risk]      [Ürün Tanımlama & Kataloglama]
   |                               |
   |-> (Otomatik Çıkarımlar):      |-> Kategori & Alt Kategori Belirleme
   |   - Araç Kaporta Hasarı       |-> İlan Başlığı & Özelliklerin Çıkarılması
   |   - Dolandırıcılık/Taklit     |-> Yapay Zeka Güven Puanı (AI Trust Score)
   |   - Marka/Model Tanıma        |-> Adil Fiyat Önerisi (Min - Max Range)
   |                               |
   +---------------+---------------+
                   |
                   v
[Yapay Zeka Destekli İlan Taslağı Sunulması] -> (Kullanıcı Onayı) -> [Yayınlama]
```

### 8.3. Gelecekte Eklenebilecek Modüller
1.  **Yapay Zeka Destekli Akıllı Pazarlık Asistanı:** Alıcı ile satıcı arasında fiyat tekliflerini ve takas tekliflerini otomatik arabuluculuk yaparak optimize eden otonom asistan.
2.  **Kripto Escrow Ödeme Modülü:** Güvenliği uç noktaya taşımak amacıyla blokzincir tabanlı akıllı kontrat kiralama ve takas güvence havuzu.
3.  **Gelişmiş AR (Artırılmış Gerçeklik) Vitrini:** Kiralanacak veya satın alınacak eşyaların AR teknolojisiyle kullanıcının evinde canlı konumlandırılması.
