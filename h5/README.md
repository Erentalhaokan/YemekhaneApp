# H5 · Test, mağaza ve pazarlama belgeleri

Bu klasör, 5. hafta (H5) değerlendirmesinde istenen test, mağaza ve pazarlama çıktılarını toplar. Uygulamanın kendisi için bkz. [ana README](../README.md).

| Belge | İçerik |
|---|---|
| [rapor-5.md](rapor-5.md) | Rapor 5 (kılavuz şablonu): zorunlu kanıtların kontrol listesi |
| [test-senaryolari.md](test-senaryolari.md) | 15 elle test senaryosu; emülatör ve gerçek cihaz sonuçları, önem sırasına göre hata listesi |
| [magaza-kaydi.md](magaza-kaydi.md) | Play mağaza metinleri (başlık, kısa/uzun açıklama, sürüm notu), ekran görüntüleri, Veri güvenliği ve içerik formları |
| [aso.md](aso.md) | Anahtar kelimeler, metin kararları, görsel ASO, ölçüm |
| [tanitim-plani.md](tanitim-plani.md) | Hedef kitle ve personalar, mesaj, kanallar, 4 haftalık içerik takvimi, gelir modeli, hedefler, riskler |
| [testci-geri-bildirimi.md](testci-geri-bildirimi.md) | Kapalı test süreci, testçi mesajı, anket, yanıtlar, bulgu → düzeltme |
| [ai-gunlugu.md](ai-gunlugu.md) | Yapay zekâ kullanım günlüğü ve doğrulama ilkeleri |

## Değerlendirmedeki maddelerin durumu

| Madde | Durum | Kanıt |
|---|---|---|
| Paket adı `com.example` → gerçek ID | ✅ `com.erentalhaokan.yemekhane` | Commit `4052512`, `app/build.gradle` |
| 4. ve 5. hafta işlerinin GitHub'a gönderilmesi | ✅ | `dbd2985` (widget, 07.12), PR #1 (`c91a75f`, 15.12), `4052512`, `c75638b` |
| İmzalı AAB (R8) | ✅ 0.4-beta, versionCode 3 | README "İmzalı release" bölümü |
| Gizlilik politikası | ✅ Yayında | https://erentalhaokan.github.io/YemekhaneApp/ (`docs/index.html`) |
| Play'e yükleme | ✅ Kapalı test (Alpha): 1.0 (versionCode 4), 22.12.2026'dan beri etkin | [../h6/kanit/play-kapali-test-1.0.png](../h6/kanit/play-kapali-test-1.0.png) |
| Emülatörde test | ✅ 15 senaryo çalıştırıldı: 13 geçti, 2 kısmen (S7, S13). Yoğunluk dilimleri için S1, S8, S9 19.12'de yeniden denendi; S14 (dil seçimi) 19.12'de, S15 (ekran döndürme) 21.12'de eklendi. Hata listesi: 11 kayıt, 9'u düzeltildi | [test-senaryolari.md](test-senaryolari.md) |
| Ek istek: yoğunluk 11:00–14:00 arası 20 dakikalık dilimlere göre % | ✅ Bugün kartı, grafik, widget, bildirim ve personel düzenlemesi | [CHANGELOG](../CHANGELOG.md), [test-senaryolari.md](test-senaryolari.md) S1, S8, S9, S11 |
| Gerçek cihazda test | ⏳ Senaryolar hazır, gerçek cihaz sütunu bekleniyor | [test-senaryolari.md](test-senaryolari.md) |
| Mağaza metni ve görselleri | ✅ Metinler; 512×512 simge, 1024×500 öne çıkan grafik ve 1.0 ile yeniden çekilen 8 ekran görüntüsü (21.12) | [magaza-kaydi.md](magaza-kaydi.md#grafik-öğeler), [../magaza-gorselleri/](../magaza-gorselleri/), [../ekran-goruntuleri/](../ekran-goruntuleri/) |
| ASO | ✅ Hazır | [aso.md](aso.md) |
| Tanıtım planı | ✅ Personalara göre 4 haftalık içerik takvimi ve gelir modeli (ücretsiz, reklamsız) dahil | [tanitim-plani.md](tanitim-plani.md) |
| Testçi geri bildirimi | ⏳ Anket hazır, yanıtlar bekleniyor | [testci-geri-bildirimi.md](testci-geri-bildirimi.md) |
| AI günlüğü | ✅ Başladı; eski kayıtlar teyit bekliyor | [ai-gunlugu.md](ai-gunlugu.md) |

## Geliştiricinin tamamlayacakları

Belgelerde `[doldur]` ve `[teyit et]` ile işaretli alanlar, yalnızca gerçek veriyle doldurulabilecek yerlerdir:

1. Uygulamayı en az bir gerçek Android telefona kurup 15 senaryoyu çalıştırmak; sonuçları ve cihaz bilgisini [test-senaryolari.md](test-senaryolari.md) dosyasına yazmak (özellikle S5–S7 ve S9–S10: bildirim izni, alarm, yeniden başlatma).
2. Kapalı testi Play Console'da başlatıp opt-in bağlantısını testçilere göndermek; anket yanıtlarını ve bulguları [testci-geri-bildirimi.md](testci-geri-bildirimi.md) dosyasına işlemek, düzeltmeleri commit'le bağlamak.
3. [magaza-kaydi.md](magaza-kaydi.md) içindeki metinleri, form cevaplarını ve hazır görselleri (simge, öne çıkan grafik, 8 ekran görüntüsü) Play Console'a girmek; taslak mağaza sayfasının ekran görüntüsünü almak.
4. [ai-gunlugu.md](ai-gunlugu.md) içindeki 03.12–17.12 satırlarını doldurmak.
5. Play Console'daki kapalı test durumunun ekran görüntüsünü almak (yukarıdaki "Play'e yükleme" satırı).
6. B1, B2 düzeltmelerini ve yoğunluk dilimlerini Play'e göndermek için `versionCode` 4 (1.0; kod içinde hazır, bkz. [../h6/](../h6/)) ile yeni imzalı AAB üretmek (imza anahtarı bu bilgisayarda yok). (S11'deki widget dilim görünümü 21.12'de emülatörde elle denendi.)

Not: H5 kılavuzunun başlık ve biçim şartları bu belgeler yazılırken elde değildi; kılavuzdaki maddelerle (T1–T5, R5) birebir eşleşmesi için başlıklar gerekirse uyarlanır.
