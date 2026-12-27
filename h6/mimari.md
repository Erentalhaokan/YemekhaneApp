# Mimari (son hâli, v1.1)

YemekhaneApp tek modüllü bir Android uygulamasıdır (Kotlin, View + viewBinding, Navigation, Room). Roller, bakiye ve yayımlanan menü Firebase'dedir; ekranlar ve widget ise yalnızca cihazdaki şifreli Room kopyasını okur, bu yüzden internetsiz de çalışır. Güvenlik kararları: [guvenlik.md](guvenlik.md). Diyagram GitHub'da çizim olarak görünür.

```mermaid
flowchart TB
    subgraph UI["Arayüz · tek Activity + Navigation"]
        MA["MainActivity<br/>alt gezinme"]
        HF["HomeFragment<br/>Bugün + yoğunluk kartı"]
        WF["WeeklyMenuFragment<br/>Haftalık Menü"]
        FF["FavoritesFragment<br/>Favoriler"]
        AF["AccountFragment<br/>Hesabım"]
        SL["StudentLoginFragment<br/>öğrenci / yetkili girişi"]
        MM["MenuManagementFragment<br/>menü, ücret, dilim tahminleri"]
        TR["TopUpRequestsFragment<br/>yükleme talepleri"]
        SF["SettingsFragment<br/>dil, alerjen, bildirim"]
        MA --> HF & WF & FF & AF
        HF --> SF
        AF --> SL & MM & TR
    end

    subgraph SYS["Uygulama açık değilken çalışanlar"]
        W["TodayWidgetProvider<br/>ana ekran widget'ı"]
        RR["ReminderReceiver + MenuReminder<br/>AlarmManager, açılışta yeniden kurulur"]
        NT["Notifier<br/>yerel bildirimler"]
        RR --> NT
    end

    subgraph DATA["Veri katmanı · data/"]
        MR["MenuRepository<br/>Room'a tek giriş noktası"]
        UP["UserPreferences"]
        AR["AccountRepository<br/>oturum, son bilinen bakiye"]
        CS["CafeteriaSync<br/>menü, ücret, tahmin eşitleme"]
        FS["FirebaseServer<br/>CafeteriaServer arayüzü"]
        KEY["EncryptedDatabase + DatabaseKey<br/>SQLCipher, Android Keystore"]
        OS["OccupancySchedule + Campus<br/>saf fonksiyonlar, İstanbul saati"]
        DB[("Şifreli Room · yemekhane.db<br/>meals, account, sürüm 4")]
        SP[("SharedPreferences<br/>favori, puan, alerjen, dil,<br/>dilim tahminleri, menü ücreti")]
        MR --> DB
        UP --> SP
        AR --> DB
        KEY --- DB
        CS --> MR & UP & FS
        AR --> FS
    end

    subgraph SRV["Google sunucusu"]
        RULES{{"firestore.rules<br/>yetki, bakiye, doğrulama"}}
        CLOUD[("Firebase Auth + Firestore")]
        RULES --> CLOUD
    end
    FS == "HTTPS" ==> RULES

    HF & WF & FF & MM --> MR
    HF & WF & FF & SF & MM --> UP
    AF & SL --> AR
    TR --> FS
    MM & MA --> CS
    W -. "15 dakikada bir" .-> CS
    HF & W --> OS
    W --> MR & UP
    NT --> MR & UP
    CS -. "değişince requestUpdate()" .-> W
    MA -. "requestUpdate()" .-> W
    W -. "dokununca Bugün<br/>(NavDeepLinkBuilder)" .-> HF
```

## Katmanlar

| Katman | Dosyalar | Görevi |
|---|---|---|
| Arayüz | `MainActivity`, `ui/home`, `ui/weekly`, `ui/favorites`, `ui/account`, `ui/settings` | Ekranlar; veriyi `lifecycleScope` içinde doğrudan depodan okur |
| Widget ve arka plan | `ui/widget/TodayWidgetProvider`, `ui/widget/WidgetRefresh`, `notify/MenuReminder`, `notify/Notifier` | Uygulama kapalıyken widget'ı ve bildirimleri üretir |
| Veri | `data/MenuRepository`, `data/AccountRepository`, `data/MenuDatabase`, `data/EncryptedDatabase`, `data/DatabaseKey`, `data/UserPreferences` | Şifreli Room ve SharedPreferences erişimi |
| Sunucu | `data/CafeteriaServer` (arayüz), `data/FirebaseServer`, `data/CafeteriaSync`, [`firebase/`](../firebase/README.md) | Giriş, talepler, yayımlama ve eşitleme; yetki ve bakiye kuralları |
| Kurallar (Android'siz) | `data/OccupancySchedule`, `data/Campus`, `data/MealPrices`, `data/MealRatings`, `data/MenuInsights`, `ui/account/AccountSections` | Saf Kotlin fonksiyonları; JVM birim testleriyle sınanır |

Ayrı bir ViewModel katmanı yoktur. Ekranlar küçük olduğu ve veri tek bir yerel kaynaktan geldiği için fragment'lar depoyu doğrudan çağırır. İş kuralları saf fonksiyonlara ayrıldığı için yine de test edilebilir. Bunun bedeli: ekran döndürülünce veri yeniden okunur (Room'dan okunduğu için hızlıdır).

## Veri modeli

| Veri | Nerede | Kim yazar | Kim okur |
|---|---|---|---|
| Menü: `meals` tablosu (`menuKey`, `position`, `name`, `category`, `calorie`, `allergens`); `weekday:1..5` temel hafta, `2026-12-07` gibi tarih anahtarı o güne özel düzenleme | Room `yemekhane.db` | `MenuRepository` (ilk açılışta örnek hafta), `CafeteriaSync` (sunucuda yayımlanan menü) | Bugün, Haftalık, Favoriler, widget, bildirim |
| `studentPrice` / `staffPrice` sütunları | Room | 0 yazılır | Kullanılmaz (geçiş gerekmesin diye duruyor) |
| Menü ücreti (öğrenci 40 ₺, personel 80 ₺) | SharedPreferences `meal_prices` | Yetkili (Menü Yönetimi) | Bugün, Haftalık, widget, paylaşım, bildirim |
| 9 dilimin tahmini doluluğu (%) | SharedPreferences `slot_percents` | Yetkili | Yoğunluk kartı, widget, "sakinleşiyor" bildirimi |
| Favoriler, puanlar, alerjenler, bildirim ayarları, dil | SharedPreferences | Kullanıcı | İlgili ekranlar |
| Hesabın kopyası: `account`, `account_transactions` | Şifreli Room | `AccountRepository` (yalnızca sunucudan gelen değer; çıkışta silinir) | Hesabım, çevrimdışıyken |

### Sunucudaki kayıtlar (Firestore)

| Kayıt | İçerik | Kim okur | Kim yazar |
|---|---|---|---|
| `accounts/{uid}` | rol, numara | Hesabın sahibi | Yalnızca yönetici betiği |
| `balances/{uid}` ve `transactions` | bakiye (kuruş), hareketler | Hesabın sahibi | Yalnızca bir talebin onayı; öğün için yönetici betiği |
| `topUpRequests/{uid}` | tutar, durum, kararı veren | Sahibi ve yetkili | Öğrenci açar, yetkili karar verir |
| `menus/{tarih}` | o günün yemekleri | Herkes | Yetkili |
| `settings/prices`, `settings/occupancy` | menü ücreti, 9 dilimin yüzdesi | Herkes | Yetkili |

Cihazdan yalnızca giriş bilgisi, yükleme talebi ve yetkilinin kayıtları çıkar. Favoriler, puanlar, alerjenler ve ayarlar cihazda kalır.

## Neden Room ve Firebase birlikte

| Seçenek | Artısı | Eksisi |
|---|---|---|
| Yalnızca Firebase | Yetki ve bakiye sunucuda denetlenir, menü bütün telefonlara gider | Widget'ın internetsiz açılması için yine yerel kopya gerekir; Firestore'un kendi disk önbelleği şifresizdir |
| Kendi REST sunucumuz | Gerçek yemekhane sistemine bağlanabilir | Barındırma, güncelleme ve parola saklama sorumluluğu bize kalır |
| Yalnızca Room (1.0) | Widget veriyi doğrudan veritabanından okur, internetsiz çalışır | Yetki ve bakiye telefona güvenir; menü cihazlar arasında paylaşılmaz |
| **Şifreli Room + Firebase (1.1, seçilen)** | Widget yine doğrudan Room'u okur; yetki ve bakiye sunucuda; menü paylaşılır | İki kopyayı eşitlemek gerekir; giriş ve kayıt internet ister |

Room'u kişisel kısıt (ana ekran widget'ı veriyi doğrudan Room'dan okusun), sunucuyu hocanın güvenlik notları belirledi. Ayrıntı için [README'deki kısıt bölümüne](../README.md#kişisel-kısıt-ana-ekran-widgetı) bakın.
