# H5 · Test, mağaza ve pazarlama belgeleri

Bu klasör, 5. hafta (H5) değerlendirmesinde istenen test, mağaza ve pazarlama çıktılarını toplar. Uygulamanın kendisi için bkz. [ana README](../README.md).

| Belge | İçerik |
|---|---|
| [test-senaryolari.md](test-senaryolari.md) | 13 elle test senaryosu; emülatör ve gerçek cihaz sonuçları, bulgular |
| [magaza-kaydi.md](magaza-kaydi.md) | Play mağaza metinleri (başlık, kısa/uzun açıklama, sürüm notu), ekran görüntüleri, Veri güvenliği ve içerik formları |
| [aso.md](aso.md) | Anahtar kelimeler, metin kararları, görsel ASO, ölçüm |
| [tanitim-plani.md](tanitim-plani.md) | Hedef kitle, mesaj, kanallar, takvim, hedefler, riskler |
| [testci-geri-bildirimi.md](testci-geri-bildirimi.md) | Kapalı test süreci, testçi mesajı, anket, yanıtlar, bulgu → düzeltme |
| [ai-gunlugu.md](ai-gunlugu.md) | Yapay zekâ kullanım günlüğü ve doğrulama ilkeleri |

## Değerlendirmedeki maddelerin durumu

| Madde | Durum | Kanıt |
|---|---|---|
| Paket adı `com.example` → gerçek ID | ✅ `com.erentalhaokan.yemekhane` | Commit `4052512`, `app/build.gradle` |
| 4. ve 5. hafta işlerinin GitHub'a gönderilmesi | ✅ | `dbd2985` (widget, 07.12), PR #1 (`c91a75f`, 15.12), `4052512`, `c75638b` |
| İmzalı AAB (R8) | ✅ 0.4-beta, versionCode 3 | README "İmzalı release" bölümü |
| Gizlilik politikası | ✅ Yayında | https://erentalhaokan.github.io/YemekhaneApp/ (`docs/index.html`) |
| Play'e yükleme | [doldur] Dahili / kapalı test durumu | Play Console ekran görüntüsü |
| Emülatörde test | ✅ 14 senaryo çalıştırıldı: 12 geçti, 2 kısmen (S7, S13); 2 bulgu (B1, B2), ikisi de düzeltildi. Yoğunluk dilimleri için S1, S8, S9 19.12'de yeniden denendi; S14 (dil seçimi) 19.12'de eklendi | [test-senaryolari.md](test-senaryolari.md) |
| Ek istek: yoğunluk 11:00–14:00 arası 20 dakikalık dilimlere göre % | ✅ Bugün kartı, grafik, widget, bildirim ve personel düzenlemesi | [CHANGELOG](../CHANGELOG.md), [test-senaryolari.md](test-senaryolari.md) S1, S8, S9, S11 |
| Gerçek cihazda test | ⏳ Senaryolar hazır, gerçek cihaz sütunu bekleniyor | [test-senaryolari.md](test-senaryolari.md) |
| Mağaza metni | ✅ Hazır | [magaza-kaydi.md](magaza-kaydi.md) |
| ASO | ✅ Hazır | [aso.md](aso.md) |
| Tanıtım planı | ✅ Hazır | [tanitim-plani.md](tanitim-plani.md) |
| Testçi geri bildirimi | ⏳ Anket hazır, yanıtlar bekleniyor | [testci-geri-bildirimi.md](testci-geri-bildirimi.md) |
| AI günlüğü | ✅ Başladı; eski kayıtlar teyit bekliyor | [ai-gunlugu.md](ai-gunlugu.md) |

## Geliştiricinin tamamlayacakları

Belgelerde `[doldur]` ve `[teyit et]` ile işaretli alanlar, yalnızca gerçek veriyle doldurulabilecek yerlerdir:

1. Uygulamayı en az bir gerçek Android telefona kurup 14 senaryoyu çalıştırmak; sonuçları ve cihaz bilgisini [test-senaryolari.md](test-senaryolari.md) dosyasına yazmak (özellikle S5–S7 ve S9–S10: bildirim izni, alarm, yeniden başlatma).
2. Kapalı testi Play Console'da başlatıp opt-in bağlantısını testçilere göndermek; anket yanıtlarını ve bulguları [testci-geri-bildirimi.md](testci-geri-bildirimi.md) dosyasına işlemek, düzeltmeleri commit'le bağlamak.
3. [magaza-kaydi.md](magaza-kaydi.md) içindeki metinleri ve form cevaplarını Play Console'a girmek; 512×512 simge ve 1024×500 öne çıkan grafiği hazırlamak.
4. [ai-gunlugu.md](ai-gunlugu.md) içindeki 03.12–17.12 satırlarını doldurmak.
5. Play Console'daki kapalı test durumunun ekran görüntüsünü almak (yukarıdaki "Play'e yükleme" satırı).
6. B1, B2 düzeltmelerini ve yoğunluk dilimlerini Play'e göndermek için `versionCode` 4 (1.0; kod içinde hazır, bkz. [../h6/](../h6/)) ile yeni imzalı AAB üretmek (imza anahtarı bu bilgisayarda yok). S11'deki widget dilim görünümünü elle yeniden denemek.

Not: H5 kılavuzunun başlık ve biçim şartları bu belgeler yazılırken elde değildi; kılavuzdaki maddelerle (T1–T5, R5) birebir eşleşmesi için başlıklar gerekirse uyarlanır.
