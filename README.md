# YemekhaneApp · v0.4-beta (versionCode 3)

[![Android CI](https://github.com/Erentalhaokan/YemekhaneApp/actions/workflows/android.yml/badge.svg)](https://github.com/Erentalhaokan/YemekhaneApp/actions/workflows/android.yml)

Kampüs yemekhanesinin günlük ve haftalık menüsünü, kalori ve ücret bilgilerini, 11:00–14:00 arasındaki 20 dakikalık dilimlerin tahmini yoğunluğunu çevrimdışı gösterir. Ana ekran widget'ı, favoriler, alerjen uyarıları ve yerel bildirimler içerir.

## Özellikler

- **Bugün / Haftalık Menü:** Günün menüsü, öğrenci/personel toplamı, yoğunluk kartı (11:00–14:00 arası 20 dakikalık dilimlerin tahmini doluluk yüzdesi, en sakin dilim ve çubuk grafik), bu haftanın tarih aralığı. Favori yemeğin bugün menüdeyse kartta en sakin kalan dilim önerilir; günün menüsü tek dokunuşla WhatsApp/Telegram'a metin olarak paylaşılır. Haftalıkta bugün vurgulanır, favori yemek sayısı özetlenir.
- **Ücret ve bakiye:** Menü tek fiyattır (2026: öğrenci 40 ₺, personel 80 ₺ tahmini); yetkili Menü Yönetimi'nden değiştirir. Bakiye yalnızca öğrenci girişinden sonra görünür; Hesabım'da 100/200 ₺ deneme yüklemesi ve her öğünde -40 ₺ düşen örnek geçmiş.
- **Yemek puanlama:** Her yemeğe 1–5 yıldız verilir (cihazda saklanır). Haftalık menüde bu hafta menüde olan ve 4+ puan verdiğin yemekler "Bu hafta sevdiklerin" satırında günleriyle listelenir.
- **Favoriler:** Kalp ile ekle/çıkar, Favoriler sekmesinde liste (bu hafta hangi günlerde menüde olduğu), geri alma, sekmede rozet. Cihazda saklanır.
- **Alerjenler:** 14 alerjen grubu. Alerjen bilgisi yalnızca yetkili tarafından doğrulanarak girilir; girilmemişse "Alerjen bilgisi mevcut değil" gösterilir (tahmin edilmez). Ayarlar'da seçtiğin alerjeni içeren yemekler uyarıyla işaretlenir. Uygulama tıbbi güvenlik garantisi vermez; ambalaj/yemekhane bilgisini esas al.
- **Bildirimler (yerel, sunucusuz):** Günün menüsü (hafta içi, ayarlı saatte), yemekhane sakinleşince (tahmini doluluğun eşiğin altına indiği dilimin başında), favori yemek menüye eklenince. Ayarlar'dan türe göre açılıp kapanır; Android 13+ izni anahtar açılırken istenir. Bildirime dokunmak ilgili ekranı açar. FCM yoktur: sunucu/Firebase projesi olmadığı için favori bildirimi verinin değiştirildiği cihazda (Menü Yönetimi), sakin bildirimi o cihazdaki tahminlerden üretilir.
- **Widget "Bugünün Menüsü":** Menü, toplamlar ve o anki dilimin tahmini yoğunluğu; her dilim sınırında yenilenir; açık/koyu tema.
- **Dil:** Türkçe ve İngilizce. Ayarlar → Dil'den Sistem / Türkçe / English seçilir; widget ve bildirimler de seçilen dilde. Yemek adları ve kategoriler girildiği gibi Türkçe kalır.
- **Tema:** "Sofra" paleti (terrakota, zeytin, krem), Material 3, açık/koyu, uyarlanabilir simge.

## Çalıştırma ve test

```
gradlew.bat assembleDebug installDebug
gradlew.bat testDebugUnitTest
gradlew.bat connectedDebugAndroidTest   # açık emülatör/cihaz gerekir
gradlew.bat lintDebug
```

GitHub Actions ([`.github/workflows/android.yml`](.github/workflows/android.yml)) her gönderimde birim testlerini ve lint'i Linux üzerinde çalıştırır; sonuç üstteki rozette görünür. Cihaz testleri emülatör gerektirdiği için yerelde çalıştırılır.

Demo girişleri: öğrenci `2026001` / `1234`, yetkili `1001` / `4321` (Hesabım → Yetkili Girişi → Menü Yönetimi; menü, alerjen ve yoğunluk tahmini düzenleme).

Veri Room (sürüm 3; `1→2` geçişi `meals.allergens` ekler, `2→3` eski sayaç tablosunu siler) ve SharedPreferences (tercihler, yoğunluk tahminleri) ile cihazda tutulur; ağ gerekmez. Saat ve yerel ayar her zaman İstanbul / tr-TR'dir.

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

## H5 teslim belgeleri

Test senaryoları (gerçek cihaz dahil), Play mağaza kaydı, ASO, tanıtım planı, testçi geri bildirimi ve AI kullanım günlüğü [h5/](h5/) klasöründedir. Mağaza ekran görüntüleri: [ekran-goruntuleri/](ekran-goruntuleri/).
