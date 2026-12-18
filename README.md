# YemekhaneApp · v0.4-beta (versionCode 3)

Kampüs yemekhanesinin günlük ve haftalık menüsünü, kalori ve ücret bilgilerini, canlı (örnek) doluluğunu çevrimdışı gösterir. Ana ekran widget'ı, favoriler, alerjen uyarıları ve yerel bildirimler içerir.

## Özellikler

- **Bugün / Haftalık Menü:** Günün menüsü, öğrenci/personel toplamı, doluluk halkası, bu haftanın tarih aralığı. Haftalıkta bugün vurgulanır, favori yemek sayısı özetlenir.
- **Favoriler:** Kalp ile ekle/çıkar, Favoriler sekmesinde liste (bu hafta hangi günlerde menüde olduğu), geri alma, sekmede rozet. Cihazda saklanır.
- **Alerjenler:** 14 alerjen grubu. Alerjen bilgisi yalnızca yetkili tarafından doğrulanarak girilir; girilmemişse "Alerjen bilgisi mevcut değil" gösterilir (tahmin edilmez). Ayarlar'da seçtiğin alerjeni içeren yemekler uyarıyla işaretlenir. Uygulama tıbbi güvenlik garantisi vermez; ambalaj/yemekhane bilgisini esas al.
- **Bildirimler (yerel, sunucusuz):** Günün menüsü (hafta içi, ayarlı saatte), yemekhane sakinleşince (eşik altına inişte bir kez), favori yemek menüye eklenince. Ayarlar'dan türe göre açılıp kapanır; Android 13+ izni anahtar açılırken istenir. Bildirime dokunmak ilgili ekranı açar. FCM yoktur: sunucu/Firebase projesi olmadığı için sakin ve favori bildirimleri, verinin değiştirildiği cihazda (Menü Yönetimi) üretilir.
- **Widget "Bugünün Menüsü":** Menü, toplamlar ve doluluk; açık/koyu tema.
- **Tema:** "Sofra" paleti (terrakota, zeytin, krem), Material 3, açık/koyu, uyarlanabilir simge.

## Çalıştırma ve test

```
gradlew.bat assembleDebug installDebug
gradlew.bat testDebugUnitTest
gradlew.bat connectedDebugAndroidTest   # açık emülatör/cihaz gerekir
gradlew.bat lintDebug
```

Demo girişleri: öğrenci `2026001` / `1234`, yetkili `1001` / `4321` (Hesabım → Yetkili Girişi → Menü Yönetimi; menü, alerjen ve sayaç düzenleme).

Veri Room (sürüm 2, `1→2` geçişi `meals.allergens` ekler) ve SharedPreferences ile cihazda tutulur; ağ gerekmez. Saat ve yerel ayar her zaman İstanbul / tr-TR'dir.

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
