# H6 · Kod donması ve final teslim paketi

Bu klasör, final projesi kılavuzunun 6. haftasında istenenleri toplar. Uygulamanın kendisi için bkz. [ana README](../README.md).

| Belge | İçerik |
|---|---|
| [guvenlik.md](guvenlik.md) | Hocanın üç güvenlik notu ve 1.1'deki karşılıkları: sunucuda yetki, sunucuda bakiye, şifreli Room; testler ve sınırlar |
| [mimari.md](mimari.md) | Mimari diyagramın son hâli, katmanlar, veri modeli, neden Room ve Firebase |
| [rapor-6.md](rapor-6.md) | Kapanış raporu (Rapor 6) |
| [savunma-hazirligi.md](savunma-hazirligi.md) | 5 dakikalık sunum ve demo akışı, savunma soruları ve kodun yerleri, olası Change Request'ler, prova sonuçları, Change Request sonuç notu şablonu |
| [kanit/](kanit/) | Prova ekran görüntüleri |

## Kod donması

Sürüm **1.0 (versionCode 4)** ile kod dondu. 6. haftanın ilk gününden (21.12.2026 [teyit et: hocanın duyurduğu gün]) sonra yeni özellik eklenmez; yalnızca hata düzeltilir ve her düzeltme [CHANGELOG](../CHANGELOG.md)'da "Düzeltildi" altına yazılır.

Tek istisna **1.1 (versionCode 5)**: ders hocasının güvenlik notları (sunucuda yetki ve bakiye, şifreli veritabanı) için 27.12.2026'da hazırlandı.

## Final teslim paketi kontrol listesi

| Kılavuzdaki madde | Durum | Nerede |
|---|---|---|
| Git deposu (commit geçmişiyle) | ✅ | https://github.com/Erentalhaokan/YemekhaneApp · her gönderimde GitHub Actions birim testleri ve lint'i çalıştırır |
| README: kurulum, özellikler, kişisel kısıtın açıklaması | ✅ | [README](../README.md): "Kişisel kısıt: ana ekran widget'ı", "Kurulum", "Özellikler" |
| Mimari diyagram (son hâli) | ✅ | [mimari.md](mimari.md) |
| AI günlüğü ve "AI hataları" bölümü (en az 3 hata) | ✅ 29 satır, kılavuzdaki gibi Hafta sütunlu tek tablo; 9 hata · ⏳ 1–4. hafta satırları geliştirici tarafından doldurulacak ([haftalara göre sayım](../h5/ai-gunlugu.md#haftalara-göre-satır-sayısı)) | [../h5/ai-gunlugu.md](../h5/ai-gunlugu.md) |
| İmzalı APK (demo) ve AAB (mağaza) | ✅ AAB: geliştiricinin anahtarıyla imzalandı, Play kabul etti (versionCode 4) · ⏳ APK'nın gerçek telefonda denenmesi | Aşağıdaki "Geliştiricinin yapacakları" 1 |
| Play Console iç test (ve varsa kapalı test) ekran görüntüleri | ✅ Kapalı test (Alpha): 1.0 (versionCode 4), 22.12.2026 01:13'te test kullanıcılarına sunuldu, kanal etkin · ⏳ 1.1 (versionCode 5): 27.12.2026'da incelemeye gönderildi | [kanit/play-kapali-test-1.0.png](kanit/play-kapali-test-1.0.png) |
| Mağaza sayfası ve pazarlama paketi | ✅ Metinler, 1.0 sürüm notu, 512×512 simge, 1024×500 öne çıkan grafik, 1.0 ile yeniden çekilen 8 ekran görüntüsü, 4 haftalık içerik takvimi ve gelir modeli · ✅ 1.1 metinleri (Türkçe, İngilizce) ve ekran görüntüleri Play Console'a girildi, incelemede (27.12.2026) | [../h5/magaza-kaydi.md](../h5/magaza-kaydi.md), [../h5/aso.md](../h5/aso.md), [../h5/tanitim-plani.md](../h5/tanitim-plani.md), gizlilik politikası https://erentalhaokan.github.io/YemekhaneApp/ |
| 6 haftalık raporların tamamı | ✅ Kılavuz şablonuyla 6 rapor belgesi; depodan doğrulanan kanıtlar bağlı; Rapor 6 tamamlandı (25.12.2026) · ⏳ geçmiş haftaların (Rapor 1–5) asıl içerikleri `[doldur]` | [Rapor 1](../h1/README.md), [Rapor 2](../h2/README.md), [Rapor 3](../h3/README.md), [Rapor 4](../h4/README.md), [Rapor 5](../h5/rapor-5.md), [Rapor 6](rapor-6.md) |

## Prova (6. hafta, madde 4)

| Kontrol | Sonuç | Kanıt |
|---|---|---|
| Uygulamayı internetsiz açmak (uçak modu, emülatör) | ✅ Bugün, Haftalık, Favoriler, Hesabım açıldı; hata mesajı ya da çökme yok | [kanit/internetsiz-ucak-modu.png](kanit/internetsiz-ucak-modu.png) |
| Release sürümü (R8 küçültme açık) çöküyor mu? | ✅ Geçici bir test anahtarıyla imzalanan `app-release.apk` (versionCode 4, 1.0) uçak modunda kuruldu: dört sekme, öğrenci girişi, bakiye yükleme penceresi, yetkili Menü Yönetimi, Ayarlar ve widget çalıştı; çökme kaydı yok. Play'e gidecek sürüm geliştiricinin kendi anahtarıyla yeniden üretilmeli | [kanit/release-widget-ucak-modu.png](kanit/release-widget-ucak-modu.png) |
| 1.1 release sürümü (R8 açık, 27.12.2026) | ✅ Deneme anahtarıyla imzalı `app-release.apk` emülatörde eski şifresiz veritabanının dönüştürülmüş hâlini açtı, dört sekme çalıştı, çökme yok. Gerçek Firebase projesiyle giriş, yükleme talebi ve yetkili onayı da bu sürümde denendi (120 ₺ + 200 ₺ = 320 ₺) | [guvenlik.md](guvenlik.md) |
| Gerçek cihazda imzalı APK | ⏳ [doldur] | Final günü demo gerçek cihazda yapılır |
| "Bu kodu ben nasıl değiştiririm?" | Alıştırmalar | [savunma-hazirligi.md](savunma-hazirligi.md) "Prova alıştırmaları" |

Otomatik testler: 1.0'da (21.12.2026) 38 birim ve 25 cihaz testi; 1.1'de (27.12.2026) 40 birim, 58 cihaz ve 22 sunucu kuralı testi geçti. İkisinde de `lintDebug` 0 hata.

## Geliştiricinin yapacakları

Bunlar yalnızca senin yapabileceğin işler; belgelerde `[doldur]` ve `[teyit et]` olarak işaretli.

1. ✅ AAB (Play kabul etti) · ⏳ APK gerçek telefonda. **Son imzalı sürüm.** Kendi anahtarınla (README "İmzalı release") `gradlew.bat assembleRelease bundleRelease`. Çıktılar: `app/build/outputs/bundle/release/app-release.aab` (Play) ve `app/build/outputs/apk/release/app-release.apk` (demo). APK'yı gerçek telefona kurup aç.
2. ✅ Kapalı test (Alpha), 22.12.2026. **Play Console.** Dahili test → yeni sürüm → AAB'yi yükle → sürüm notu olarak [magaza-kaydi.md](../h5/magaza-kaydi.md)'deki 1.0 notunu yapıştır → yayınla. Sürüm numarası (4 / 1.0) görünen sayfanın ekran görüntüsünü al.
3. **Gerçek cihaz testi.** [test-senaryolari.md](../h5/test-senaryolari.md)'deki gerçek cihaz sütununu doldur.
4. **AI günlüğü.** 03.12–17.12 satırlarını kendi hatırladığınla doldur; başka AI aracı kullandıysan "Kullanılan araçlar" tablosuna ekle.
5. ✅ **Rapor 6.** [rapor-6.md](rapor-6.md) tamamlandı ve PDF olarak hocaya gönderildi.
6. **Personel ücreti.** 80 ₺ tahmindir; gerçek tutarı öğrenirsen Menü Yönetimi'nden ve `MealPrices.DEFAULT`'tan düzelt.
7. **Rapor 1–5'in `[doldur]` alanları.** O haftalarda teslim ettiğin raporlardaki içerik: kâğıt tasarımı fotoğrafı, persona düzeltmeleri, fikir tablosu, 2. haftanın wireframe'leri, Play Console ekran görüntüleri, o haftaların AI satırları. Rakip uygulamaların mağaza sayfalarını Play'de açıp [H2](../h2/README.md#4-rakip-incelemesi-2-uygulama) tablosunu teyit et.
8. **1.1'i yayına almak.** ✅ Firebase projesi, hesaplar, imzalı AAB ve yeni Hesabım görüntüsü (27.12.2026) · ✅ Veri güvenliği formu, uygulama erişimi, mağaza metinleri ve AAB kapalı teste girildi, birlikte incelemeye gönderildi (27.12.2026, [magaza-kaydi.md](../h5/magaza-kaydi.md#yayın-kanalları)) · ⏳ Google onayı; onaylanınca 1.1 sayfasının ekran görüntüsü ve gerçek telefonda deneme. İnceleme sürerken deneme hesaplarının parolalarını değiştirme.
9. **Final oturumundan sonraki 24 saat içinde** Change Request sonuç notunu yaz ([savunma-hazirligi.md](savunma-hazirligi.md) sonundaki şablon).
