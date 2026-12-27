# YemekhaneApp · v1.1 (versionCode 5)

[![Android CI](https://github.com/Erentalhaokan/YemekhaneApp/actions/workflows/android.yml/badge.svg)](https://github.com/Erentalhaokan/YemekhaneApp/actions/workflows/android.yml)

Kampüs yemekhanesinin günlük ve haftalık menüsünü, kalori ve ücret bilgilerini, 11:00–14:00 arasındaki 20 dakikalık dilimlerin tahmini yoğunluğunu gösterir. Menü sunucudan yenilenir, internet yokken son hâliyle açılır. Ana ekran widget'ı, favoriler, alerjen uyarıları ve yerel bildirimler içerir.

## Problem

Muş Alparslan Üniversitesi'nde öğrenciler ve personel, yemekhaneye gitmeden o günün menüsünü, kalorisini ve ücretini kolayca öğrenemiyor. Öğle arası kısa olduğu için en kalabalık 20 dakikaya denk gelen kişi sırada vakit kaybediyor. Alerjisi olanlar yemeğin neyi içerdiğini önceden bilemiyor.

**Hedef kullanıcı:** öğle yemeğini kampüs yemekhanesinde yiyen öğrenciler (birincil), akademik ve idari personel, alerjisi ya da diyeti olanlar; menüyü ve yoğunluk tahminini giren yemekhane yetkilisi. Personalar: [h1/](h1/README.md#4-üç-persona).

## Kişisel kısıt: ana ekran widget'ı

Hocanın atadığı kısıt: kullanıcı uygulamayı açmadan, ana ekrana eklediği bir widget'ta bugünün yemeğini, kalorisini, öğrenci/personel ücretini ve anlık yoğunluğu tek bakışta görecek. Widget veriyi doğrudan Room veritabanından okuyacak, dokununca uygulamanın Bugün ekranı açılacak, menü ya da yoğunluk değişince widget güncellenecek.

Uygulamadaki karşılığı ("Bugünün Menüsü", 4×2):

| İstek | Nasıl yapıldı | Kod |
|---|---|---|
| Uygulamayı açmadan tek bakışta menü, kalori, ücret, yoğunluk | Widget, yemek adlarını, toplam kaloriyi, öğrenci/personel ücretini ve o anki 20 dakikalık dilimin tahmini doluluğunu (renkli çubuk + yüzde) gösterir. Servis kapalıyken açılış saatini ve en sakin dilimi, hafta sonu pazartesinin menüsünü gösterir | [`TodayWidgetProvider.buildViews`](app/src/main/java/com/example/yemekhane/ui/widget/TodayWidgetProvider.kt) |
| Veriyi doğrudan Room'dan okumak | `onUpdate` içinde `goAsync()` + `Dispatchers.IO` ile `MenuRepository.getDayMenu` çağrılır; uygulama hiç açılmamış olsa da depo örnek haftayı kendisi kurar | `TodayWidgetProvider.onUpdate`, [`MenuRepository`](app/src/main/java/com/example/yemekhane/data/MenuRepository.kt) |
| Dokununca Bugün ekranı | `NavDeepLinkBuilder` ile `homeFragment`'a giden `PendingIntent` | `TodayWidgetProvider.openToday` |
| Menü ya da yoğunluk değişince güncellenmesi | Yetkili menüyü, ücreti ya da dilim tahminlerini kaydedince `requestUpdate()`; her dilim sınırında (11:00, 11:20 … 14:00) ve gece yarısı `AlarmManager` ile; uygulama açılınca da | `TodayWidgetProvider.requestUpdate`, [`nextWidgetRefresh`](app/src/main/java/com/example/yemekhane/ui/widget/WidgetRefresh.kt) |

Widget 11 cihaz testiyle sınanır ([`TodayWidgetProviderTest`](app/src/androidTest/java/com/example/yemekhane/ui/widget/TodayWidgetProviderTest.kt)): görünüm bellek içi veritabanıyla gerçekten çizilir; dilim, hafta sonu, karanlık tema, büyük yazı, İngilizce ve dokunma kontrol edilir. İmzalı release sürümünde uçak modunda çalıştığı da görüldü ([kanıt](h6/kanit/release-widget-ucak-modu.png)).

## Güvenlik

Ders hocasının üç güvenlik notu 1.1'de uygulandı; ayrıntı, testler ve sınırlar: [h6/guvenlik.md](h6/guvenlik.md).

- **Yetki:** rol ve yazma izni sunucuda denetlenir ([`firebase/firestore.rules`](firebase/firestore.rules)); uygulamada kayıtlı parola yoktur.
- **Bakiye:** sunucuda tutulur. Öğrenci talep açar, bakiye yalnızca yetkili onayıyla ve talep tutarı kadar artar.
- **Yerel veri:** Room veritabanı SQLCipher ile şifrelidir; anahtar her cihazda rastgele üretilir ve Android Keystore ile korunur.

## Özellikler

- **Bugün / Haftalık Menü:** Günün menüsü, öğrenci/personel toplamı, yoğunluk kartı (11:00–14:00 arası 20 dakikalık dilimlerin tahmini doluluk yüzdesi, en sakin dilim ve çubuk grafik), bu haftanın tarih aralığı. Favori yemeğin bugün menüdeyse kartta en sakin kalan dilim önerilir; günün menüsü tek dokunuşla WhatsApp/Telegram'a metin olarak paylaşılır. Haftalıkta bugün vurgulanır, favori yemek sayısı özetlenir.
- **Ücret ve bakiye:** Menü tek fiyattır (2026: öğrenci 40 ₺, personel 80 ₺ tahmini); yetkili Menü Yönetimi'nden değiştirir. Bakiye yalnızca öğrenci girişinden sonra görünür. Öğrenci 100/200 ₺ için talep açar, yetkili Yükleme Talepleri ekranında onaylar ya da reddeder (gerçek ödeme alınmaz).
- **Yemek puanlama:** Her yemeğe 1–5 yıldız verilir (cihazda saklanır). Haftalık menüde bu hafta menüde olan ve 4+ puan verdiğin yemekler "Bu hafta sevdiklerin" satırında günleriyle listelenir.
- **Favoriler:** Kalp ile ekle/çıkar, Favoriler sekmesinde liste (bu hafta hangi günlerde menüde olduğu), geri alma, sekmede rozet. Cihazda saklanır.
- **Alerjenler:** 14 alerjen grubu. Alerjen bilgisi yalnızca yetkili tarafından doğrulanarak girilir; girilmemişse "Alerjen bilgisi mevcut değil" gösterilir (tahmin edilmez). Ayarlar'da seçtiğin alerjeni içeren yemekler uyarıyla işaretlenir. Uygulama tıbbi güvenlik garantisi vermez; ambalaj/yemekhane bilgisini esas al.
- **Bildirimler (yerel):** Günün menüsü (hafta içi, ayarlı saatte), yemekhane sakinleşince (tahmini doluluğun eşiğin altına indiği dilimin başında), favori yemek menüye eklenince. Ayarlar'dan türe göre açılıp kapanır; Android 13+ izni anahtar açılırken istenir. Bildirime dokunmak ilgili ekranı açar. Anlık bildirim (FCM) kullanılmaz: menü eşitlenince (uygulama ya da widget yenilenirken) değişiklik cihazda fark edilir ve bildirim orada üretilir.
- **Widget "Bugünün Menüsü":** Kişisel kısıt; yukarıdaki bölüme bakın.
- **Dil:** Türkçe ve İngilizce. Ayarlar → Dil'den Sistem / Türkçe / English seçilir; widget ve bildirimler de seçilen dilde. Yemek adları ve kategoriler girildiği gibi Türkçe kalır.
- **Tema:** "Sofra" paleti (terrakota, zeytin, krem), Material 3, açık/koyu, uyarlanabilir simge.

## Kurulum

**Telefona (demo):** İmzalı `app-release.apk` dosyasını telefona kopyalayıp açın; Android "bilinmeyen kaynaklardan yükleme" iznini sorarsa o uygulama için izin verin. Bilgisayardan: `adb install app-release.apk`. Play iç test daveti varsa Play Store bağlantısından kurun.

**İlk kullanım:** Menü girişsiz ve internetsiz de açılır. Ana ekrana uzun basın → Widget'lar → Yemekhane → Bugünün Menüsü. Bakiye için Hesabım → Öğrenci Girişi, menüyü düzenlemek ve talepleri onaylamak için Yetkili Girişi; ikisi de internet ve yöneticinin açtığı bir hesap ister.

**Kaynaktan derleme:** Android Studio (JDK 17+), Android SDK 36. Depoyu açın, Gradle eşitlemesi bitince aşağıdaki komutları kullanın. Gradle sürümü bilerek 8.14.3'tür (AGP 8.13 Gradle 9 ile çalışmaz). Giriş ve eşitleme için `app/google-services.json` gerekir; dosya olmadan da derlenir, menü örnek veriyle çalışır. Sunucuyu kurma ve bilgisayardaki emülatörle deneme: [firebase/README.md](firebase/README.md).

## Mimari

Katmanlar, veri modeli ve neden Room seçildiği: [h6/mimari.md](h6/mimari.md).

## Çalıştırma ve test

```
gradlew.bat assembleDebug installDebug
gradlew.bat testDebugUnitTest
gradlew.bat connectedDebugAndroidTest   # açık emülatör/cihaz gerekir
gradlew.bat lintDebug
```

GitHub Actions ([`.github/workflows/android.yml`](.github/workflows/android.yml)) her gönderimde birim testlerini ve lint'i, [`firebase-rules.yml`](.github/workflows/firebase-rules.yml) ise `firebase/` değişince sunucu kurallarını Linux üzerinde çalıştırır; sonuç üstteki rozette görünür. Cihaz testleri emülatör gerektirdiği için yerelde çalıştırılır.

Sunucu kuralları ayrı sınanır: `cd firebase`, `npm ci`, `npm test`. Hesap parolaları depoda yazmaz; yalnızca bilgisayardaki emülatörde geçerli deneme hesapları [firebase/README.md](firebase/README.md) içindedir.

Test sayısı: 40 birim testi (JVM), 58 cihaz testi ve 22 sunucu kuralı testi. `FirebaseServerTest` emülatör sunucusu açık değilse atlanır. `connectedDebugAndroidTest` bitince uygulamayı kaldırır, bu da ana ekrandaki widget'ı siler; widget'ı korumak için `installDebug installDebugAndroidTest` ve ardından `adb shell am instrument -w com.erentalhaokan.yemekhane.test/androidx.test.runner.AndroidJUnitRunner` kullanın.

Cihazdaki veri şifreli Room'da (sürüm 4; `1→2` `meals.allergens` ekler, `2→3` eski sayaç tablosunu siler, `3→4` hesabın çevrimdışı kopyasını ekler) ve SharedPreferences'tadır (tercihler, ücret, yoğunluk tahminleri). Saat ve yerel ayar her zaman İstanbul / tr-TR'dir.

## İmzalı release (AAB / APK)

İmza anahtarı depoda **yoktur**. `build.gradle`, `YEMEKHANE_KEYSTORE_PROPERTIES` ortam değişkeninin gösterdiği ya da `~/.yemekhane-signing/keystore.properties` dosyasını okur (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`). Dosya yoksa release imzasız üretilir.

```
gradlew.bat assembleRelease bundleRelease
```

Çıktılar: `app/build/outputs/apk/release/app-release.apk`, `app/build/outputs/bundle/release/app-release.aab`. R8 küçültme açıktır. Anahtar klasörünü yedekleyin; kaybolursa Play App Signing olmadan güncelleme yayımlanamaz.

### Play iç test (manuel)

1. Play Console → uygulamayı oluştur → **Test ve yayın → Test → Dahili test → Yeni sürüm oluştur**.
2. Play Uygulama İmzalama'yı kabul et, `app-release.aab` dosyasını yükle.
3. Test kullanıcıları listesi oluştur (e-postalar), kaydet; sürümü incele ve yayına al; opt-in bağlantısını testçilere gönder.
4. H4/R4 kanıtı için **Dahili test** sayfasının "Etkin" durumunu gösteren ekran görüntüsünü al.

**Paket adı:** Play'deki paket adı (`applicationId`) `com.erentalhaokan.yemekhane`'dir; yayımlandıktan sonra değiştirilemez. Kaynak kodun Kotlin paketi ve `namespace` hâlâ `com.example.yemekhane`'dir; bu yalnızca iç addır, Play'deki kimliği etkilemez.

## Haftalık raporlar ve teslim belgeleri

Her hafta kılavuzdaki rapor şablonuyla bir klasördedir. Depodan doğrulanabilen bilgiler doludur; `[doldur]` alanları geliştiricinin kişisel değerlendirmesi ve yalnızca onun elindeki kanıtlardır.

| Hafta | Konu | Belge |
|---|---|---|
| 1 | Problem, kullanıcı, persona, fikir, kişisel kısıt | [h1/](h1/README.md) |
| 2 | Ekran akışı, wireframe, rakip incelemesi, mimari, veri modeli | [h2/](h2/README.md) |
| 3 | Çekirdek özellik 1, kısıt kanıtı, imzalama notu | [h3/](h3/README.md) |
| 4 | Çekirdek özellik 2, AI kodunu sorgulama, hata yönetimi ve offline | [h4/](h4/README.md) |
| 5 | Test planı, hata listesi, mağaza sayfası, gizlilik, ASO, tanıtım, testçi | [h5/rapor-5.md](h5/rapor-5.md), [h5/](h5/) |
| 6 | Kod donması, final paketi, savunma, Rapor 6 | [h6/](h6/) |

AI kullanım günlüğü ve "AI hataları": [h5/ai-gunlugu.md](h5/ai-gunlugu.md). Mağaza ekran görüntüleri: [ekran-goruntuleri/](ekran-goruntuleri/); simge ve öne çıkan grafik: [magaza-gorselleri/](magaza-gorselleri/).
