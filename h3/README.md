# H3 · Çekirdek özellik 1 ve ilk imzalı sürüm (Rapor 3)

> Kılavuzdaki Rapor 3 şablonu. Commit'ler, sürüm numaraları ve imza bilgisi depodan ve dosyalardan doğrulandı. Play Console ekran görüntüsü ve o haftanın AI satırları yalnızca sende olabilir: `[doldur]`.

**Öğrenci:** [doldur] **No:** [doldur] **Proje:** YemekhaneApp **Tarih:** 3. hafta (30.11–06.12.2026 [teyit et])

## 1. Bu hafta hedefim neydi?

Problemi çözen ana işlevi (günün ve haftanın menüsünü Room'dan göstermek) çalıştırmak, kişisel kısıtın en küçük hâlini denemek ve ilk imzalı sürümü Play iç test kanalına koymak.

## 2. Ne tamamladım?

- **Çekirdek özellik 1, menü:** [`7a69396`](https://github.com/Erentalhaokan/YemekhaneApp/commit/7a69396) (03.12.2026, sürüm 0.3-beta / versionCode 2). Room veritabanı (`MenuDatabase`, `MenuRepository`, şema sürüm 1), Bugün ve Haftalık Menü ekranları, Hesabım, demo öğrenci/yetkili girişi ve yetkilinin menüyü düzenlediği Menü Yönetimi. İlk birim testi: `MenuRepositoryTest`.
- **Ekran görüntüleri (1.0'daki hâli):** [Bugün](../ekran-goruntuleri/1-bugun.png), [Haftalık Menü](../ekran-goruntuleri/3-haftalik-menu.png). [doldur: 3. haftadaki 1 dakikalık ekran kaydı ya da o günkü ekran görüntüleri]

## 3. Kişisel kısıtın çalıştığını gösteren kanıt

- Widget ilk olarak [`dbd2985`](https://github.com/Erentalhaokan/YemekhaneApp/commit/dbd2985) ile 07.12.2026'da (4. haftanın ilk günü) depoya girdi: `TodayWidgetProvider` veriyi `MenuRepository` üzerinden doğrudan Room'dan okur, dokununca Bugün açılır; `TodayWidgetProviderTest` görünümü bellek içi veritabanıyla gerçekten çizer.
- Bugünkü hâli, hizmet saatinde: [8-widget.png](../ekran-goruntuleri/8-widget.png) ("BUGÜN Pazartesi", 740 kcal, 40 / 80 ₺, "Yoğun · %90 · 12:00–12:20"). İnternetsiz release sürümünde: [release-widget-ucak-modu.png](../h6/kanit/release-widget-ucak-modu.png).

[teyit et: 3. haftada kısıt prototipini (ör. yerel deneme) commit'lemeden gösterdiysen burada belirt.]

## 4. Play Console: iç test kanalı

[doldur: Play Console → Test ve yayın → Dahili test sayfasının ekran görüntüsü (`h3/play-ic-test.png`). Hesabı kimin açtığını (öğrenci / bölüm) yaz.]

## 5. İmzalama adımlarının kısa notu

| Adım | Ne yapıldı | Kanıt |
|---|---|---|
| Anahtar (keystore) | Depo dışında, `~/.yemekhane-signing/keystore.properties` ya da `YEMEKHANE_KEYSTORE_PROPERTIES` ortam değişkeni (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`). `.gitignore` `*.jks`, `*.keystore`, `*.aab`, `*.apk` dosyalarını dışarıda tutar | [README "İmzalı release" bölümü](../README.md), `app/build.gradle` |
| Gradle ayarı | `signingConfigs.release` yalnızca anahtar dosyası varsa bağlanır; yoksa release imzasız üretilir (CI ve başka bilgisayar kırılmasın diye). R8 küçültme (`minifyEnabled true`) açık | [`c91a75f`](https://github.com/Erentalhaokan/YemekhaneApp/commit/c91a75f) (0.4-beta / versionCode 3) |
| **Sorun 1: paket adı** | İlk paket adı `com.example.yemekhane` idi; Play `com.example` ile başlayan paket adlarını kabul etmez | Çözüm: `applicationId` `com.erentalhaokan.yemekhane` yapıldı, [`4052512`](https://github.com/Erentalhaokan/YemekhaneApp/commit/4052512). Kotlin paketi ve `namespace` iç ad olarak kaldı |
| **Sorun 2: release'te R8** | Küçültülmüş sürümün çökmediğinin denenmesi gerekiyordu | 1.0 release sürümü uçak modunda kuruldu; ekranlar, giriş, Menü Yönetimi ve widget çalıştı, logcat'te çökme yok ([h6 prova](../h6/README.md#prova-6-hafta-madde-4)) |
| İmzalı çıktı | `YemekhaneApp-0.4-beta.aab` ve `.apk` (17.12.2026). 21.12.2026'da doğrulandı: `apksigner verify` ve `jarsigner -verify` geçerli; sertifika `O=YemekhaneApp, OU=Mobil, C=TR`; paket `com.erentalhaokan.yemekhane`, versionCode 3 | Dosyalar depoda değil (`.gitignore`); geliştiricinin bilgisayarında |
| Yedek | [doldur: anahtarın ve şifrelerin yedeğini nerede tuttuğun (yerini yazma, yalnızca "yedeklendi" de)] | |

[doldur: imzalarken senin yaşadığın başka bir sorun varsa ekle.]

## 6. Hafta içi commit'ler (en az 3)

| Commit | Tarih | İş |
|---|---|---|
| [`7a69396`](https://github.com/Erentalhaokan/YemekhaneApp/commit/7a69396) | 03.12.2026 | Android projesi, Room, menü ekranları, Menü Yönetimi |

**Dürüst not:** Bu hafta tek commit var; haftada 3 commit kuralı tutturulamadı. [doldur: nedeni]

## 7. AI günlüğü (en az 6 satır, en az 1'i AI'nin yanlış/eksik çıktısı)

Günlükte bu haftaya ait tek satır var ([`7a69396`](../h5/ai-gunlugu.md), içeriği `[teyit et]`). [doldur: 3. haftada AI'den aldığın kod parçaları (Room, ekranlar, giriş) ve AI'nin yanlış çıktısını düzelttiğin en az bir durum.]

## 8. Kontrol listesi (Rapor 3'te olması gerekenler)

- [x] Çekirdek özelliğin ekran görüntüleri: bölüm 2 (o haftanın kaydı [doldur])
- [x] Kişisel kısıtın çalıştığını gösteren kanıt: bölüm 3
- [ ] Play Console iç test ekran görüntüsü: bölüm 4, [doldur]
- [x] İmzalama adımlarının kısa notu: bölüm 5
- [ ] Hafta içi en az 3 commit: 1 commit (bölüm 6)
- [ ] AI günlüğü en az 6 satır: bölüm 7, [doldur]
