# Haftalık Rapor – Hafta 5 (test, mağaza sayfası, pazarlama)

> Kılavuzdaki rapor şablonu. Bu haftanın çıktıları `h5/` klasöründedir; bu dosya onları zorunlu kanıt listesine bağlar. `[doldur]` alanları gerçek cihaz, testçi ve Play Console sonuçlarıdır ve yalnızca sen doldurabilirsin.

**Öğrenci:** [doldur] **No:** [doldur] **Proje:** YemekhaneApp **Tarih:** 5. hafta (14–20.12.2026 [teyit et])

## 1. Bu hafta hedefim neydi?

Uygulamanın sağlam çalıştığını test planıyla göstermek, bulunan hataları düzeltmek ve Play mağaza sayfasını, gizlilik politikasını, ASO'yu ve tanıtım planını hazırlamak.

## 2. Ne tamamladım?

- Favoriler, alerjen tercihleri ve bildirimler: PR #1, [`c91a75f`](https://github.com/Erentalhaokan/YemekhaneApp/commit/c91a75f) (15.12)
- Play paket adı [`4052512`](https://github.com/Erentalhaokan/YemekhaneApp/commit/4052512) ve gizlilik politikası [`c75638b`](https://github.com/Erentalhaokan/YemekhaneApp/commit/c75638b) (17.12)
- Test, mağaza ve pazarlama belgeleri [`1862198`](https://github.com/Erentalhaokan/YemekhaneApp/commit/1862198), [`0b40bed`](https://github.com/Erentalhaokan/YemekhaneApp/commit/0b40bed) (18.12)
- Hocanın isteğiyle 20 dakikalık dilimlerde tahmini yoğunluk [`3c1fee9`](https://github.com/Erentalhaokan/YemekhaneApp/commit/3c1fee9), [`4cd246a`](https://github.com/Erentalhaokan/YemekhaneApp/commit/4cd246a); paylaşım, puanlama, İngilizce, 2026 ücretleri ve hata düzeltmeleri (19.12, 15 commit)
- Kod donması öncesi 1.0 (versionCode 4) ve final paketi [`6c3499a`](https://github.com/Erentalhaokan/YemekhaneApp/commit/6c3499a) (20.12)

Bu hafta 23 commit atıldı (`git log --since=2026-12-14 --until=2026-12-21`).

## 3. Bu haftanın zorunlu kanıtları (Rapor 5 listesi)

- [x] **Test planı tablosu (8+ senaryo, beklenen/gerçek sonuç):** 15 senaryo; giriş (S8), ağ yok (S1), izin reddi (S5), ekran döndürme (S15), boş/hafta sonu verisi (S1, S11) dahil. [test-senaryolari.md](test-senaryolari.md). Emülatör sütunu dolu; **gerçek cihaz sütunu [doldur]**
- [x] **Düzeltilen 3 hata ve commit bağlantıları:** önem sıralı hata listesinde 9 düzeltme, her biri commit bağlantısıyla: [Hata listesi](test-senaryolari.md#hata-listesi-önem-sırasına-göre)
- [ ] **Mağaza sayfası metinleri ve görselleri:** kısa ad "Yemekhane: Kampüs Menüsü" (24/30), kısa ve tam açıklama, 512×512 simge, 1024×500 öne çıkan grafik, 8 ekran görüntüsü: [magaza-kaydi.md](magaza-kaydi.md#grafik-öğeler). **Play Console'daki taslak sayfanın ekran görüntüsü [doldur]**
- [x] **Gizlilik politikası bağlantısı:** https://erentalhaokan.github.io/YemekhaneApp/ (`docs/index.html`). Veri güvenliği ve içerik derecelendirmesi cevapları: [magaza-kaydi.md](magaza-kaydi.md#uygulama-içeriği-formları) ([doldur]: Play Console'a girildi mi?)
- [x] **ASO: 10 anahtar kelime ve gerekçe:** 11 kelime/ifade; her biri için arayanın niyeti ve başlık/açıklamada yeri: [aso.md](aso.md)
- [x] **4 haftalık tanıtım planı ve ölçüm kriteri:** personalara göre haftalık içerik takvimi, gelir modeli (ücretsiz, reklamsız): [tanitim-plani.md](tanitim-plani.md#4-haftalık-içerik-takvimi)
- [ ] **3 testçi geri bildirimi ve yaptığın değişiklik:** anket ve süreç hazır; **yanıtlar [doldur]**: [testci-geri-bildirimi.md](testci-geri-bildirimi.md)
- [x] **AI günlüğü, bu hafta en az 5 yeni satır (pazarlama metinleri dahil):** 21 satır; mağaza metni, ASO ve tanıtım planı satırı dahil: [ai-gunlugu.md](ai-gunlugu.md)

## 4. AI'dan ne istedim, ne aldım, ben ne yaptım? (AI günlüğüne eklenen satır sayısı: 21)

[doldur: kendi cümlenle 2–3 cümle. Günlükten gerçekler: mağaza metni ve tanıtım planı AI taslağıydı; ayrı bir AI incelemesi metinlerin "personelin girdiği menü herkese ulaşır" diye yanıltıcı bir vaat taşıdığını buldu ve metinler düzeltildi (`0b40bed`).]

## 5. AI'ın yanlış ya da zayıf çıktısı ve düzeltmem (en az 1)

- Mağaza metni, uygulamada olmayan bir özelliği ima ediyordu: personelin girdiği menü ve doluluk diğer kullanıcılara ulaşmıyor (uygulama ağa bağlanmaz). Kılavuzun "Sık yapılan hata" uyarısıyla aynı durum; metin düzeltildi (`0b40bed`).
- Hafta sonu düzeltmesini yalnızca Bugün ekranına uyguladı; widget ve Menü Yönetimi gözden kaçtı ([AI hataları 1–2](ai-gunlugu.md#ai-hataları)).

## 6. Engel ve çözümüm / çözemediğim nokta

- Çözülen: Bu bilgisayarda Android SDK yoktu; SDK ve emülatör kuruldu, senaryolar emülatörde adb ile sürüldü.
- Çözülemeyen: imza anahtarı bu bilgisayarda olmadığı için 1.0 imzalı AAB bu hafta üretilemedi; gerçek cihaz testi ve testçi yanıtları bekleniyor. [doldur]

## 7. Gelecek hafta planım (en fazla 3 madde)

1. Kodu 1.0'da dondurmak; yalnızca hata düzeltmek.
2. 1.0 imzalı AAB'yi iç teste yüklemek, imzalı APK'yı gerçek telefonda denemek.
3. Final oturumuna hazırlanmak ([h6/savunma-hazirligi.md](../h6/savunma-hazirligi.md)).

## 8. Hocadan beklentim / karar vermem gereken nokta

[doldur: ör. personel ücretinin (80 ₺, tahmin) teyidi; kapalı testin bonus olarak sayılıp sayılmayacağı]

## 9. Mağaza/pazarlama adımı

Mağaza sayfası taslağı, gizlilik politikası, ASO ve tanıtım planı hazır. Play Console'a girilmesi ve taslak sayfanın ekran görüntüsü: [doldur].
