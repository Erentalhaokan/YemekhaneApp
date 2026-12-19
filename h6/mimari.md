# Mimari (son hâli, v1.0)

YemekhaneApp tek modüllü bir Android uygulamasıdır (Kotlin, View + viewBinding, Navigation, Room). Sunucusu ve ağ izni yoktur; bütün veri cihazdadır. Diyagram GitHub'da çizim olarak görünür.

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
        SF["SettingsFragment<br/>dil, alerjen, bildirim"]
        MA --> HF & WF & FF & AF
        HF --> SF
        AF --> SL & MM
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
        DS["DemoSession"]
        AR["AccountRepository<br/>bellek içi örnek bakiye"]
        OS["OccupancySchedule + Campus<br/>saf fonksiyonlar, İstanbul saati"]
        DB[("Room · yemekhane.db<br/>meals tablosu, sürüm 3")]
        SP[("SharedPreferences<br/>favori, puan, alerjen, dil,<br/>dilim tahminleri, menü ücreti")]
        SS[("SharedPreferences<br/>demo_session")]
        MR --> DB
        UP --> SP
        DS --> SS
    end

    HF & WF & FF & MM --> MR
    HF & WF & FF & SF & MM --> UP
    AF & SL --> DS
    AF --> AR
    HF & W --> OS
    W --> MR & UP
    NT --> MR & UP
    MM -. "requestUpdate()" .-> W
    MA -. "requestUpdate()" .-> W
    W -. "dokununca Bugün<br/>(NavDeepLinkBuilder)" .-> HF
```

## Katmanlar

| Katman | Dosyalar | Görevi |
|---|---|---|
| Arayüz | `MainActivity`, `ui/home`, `ui/weekly`, `ui/favorites`, `ui/account`, `ui/settings` | Ekranlar; veriyi `lifecycleScope` içinde doğrudan depodan okur |
| Widget ve arka plan | `ui/widget/TodayWidgetProvider`, `ui/widget/WidgetRefresh`, `notify/MenuReminder`, `notify/Notifier` | Uygulama kapalıyken widget'ı ve bildirimleri üretir |
| Veri | `data/MenuRepository`, `data/MenuDatabase`, `data/UserPreferences`, `data/DemoSession`, `data/AccountRepository` | Room ve SharedPreferences erişimi |
| Kurallar (Android'siz) | `data/OccupancySchedule`, `data/Campus`, `data/MealPrices`, `data/MealRatings`, `data/MenuInsights`, `ui/account/AccountSections` | Saf Kotlin fonksiyonları; JVM birim testleriyle sınanır |

Ayrı bir ViewModel katmanı yoktur. Ekranlar küçük olduğu ve veri tek bir yerel kaynaktan geldiği için fragment'lar depoyu doğrudan çağırır. İş kuralları saf fonksiyonlara ayrıldığı için yine de test edilebilir. Bunun bedeli: ekran döndürülünce veri yeniden okunur (Room'dan okunduğu için hızlıdır).

## Veri modeli

| Veri | Nerede | Kim yazar | Kim okur |
|---|---|---|---|
| Menü: `meals` tablosu (`menuKey`, `position`, `name`, `category`, `calorie`, `allergens`); `weekday:1..5` temel hafta, `2026-12-07` gibi tarih anahtarı o güne özel düzenleme | Room `yemekhane.db` | `MenuRepository` (ilk açılışta örnek hafta; yetkili düzenlemesi) | Bugün, Haftalık, Favoriler, widget, bildirim |
| `studentPrice` / `staffPrice` sütunları | Room | 0 yazılır | Kullanılmaz (geçiş gerekmesin diye duruyor) |
| Menü ücreti (öğrenci 40 ₺, personel 80 ₺) | SharedPreferences `meal_prices` | Yetkili (Menü Yönetimi) | Bugün, Haftalık, widget, paylaşım, bildirim |
| 9 dilimin tahmini doluluğu (%) | SharedPreferences `slot_percents` | Yetkili | Yoğunluk kartı, widget, "sakinleşiyor" bildirimi |
| Favoriler, puanlar, alerjenler, bildirim ayarları, dil | SharedPreferences | Kullanıcı | İlgili ekranlar |
| Demo oturumu (öğrenci / yetkili) | SharedPreferences `demo_session` | Giriş ekranı | Hesabım, Menü Yönetimi |
| Bakiye ve işlemler | Bellekte (`AccountRepository`) | Bakiye Yükle (deneme) | Hesabım (yalnızca öğrenci) |

Hiçbir veri cihazdan çıkmaz. Yetkilinin düzenlemeleri yalnızca o cihazda görünür.

## Neden Room (üç mimari karşılaştırması)

| Seçenek | Artısı | Eksisi |
|---|---|---|
| Firebase | Yetkili düzenlemesi bütün telefonlara anında gider | İnternet ve Google hesabı gerekir; widget'ın internetsiz açılması için yine yerel önbellek gerekir; gizlilik formu ağırlaşır |
| REST API + sunucu | Gerçek yemekhane sistemine bağlanabilir | Bu projede sunucu yok; ağ kesilince widget ve Bugün ekranı boş kalır; bakım maliyeti |
| **Room (seçilen)** | Widget veriyi doğrudan veritabanından okur, internetsiz çalışır; test için bellek içi veritabanı kurulur | Veri cihazlar arasında paylaşılmaz; gerçek menü için ileride senkronizasyon gerekir |

Kişisel kısıt (ana ekran widget'ı veriyi doğrudan Room'dan okusun) bu seçimi belirledi. Ayrıntı için [README'deki kısıt bölümüne](../README.md#kişisel-kısıt-ana-ekran-widgetı) bakın.
