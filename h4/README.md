# H4 · Çekirdek özellik 2 ve AI kodunu sorgulama (Rapor 4)

> Kılavuzdaki Rapor 4 şablonu. Kontrol sorularının cevapları 21.12.2026'da kodun 1.0 hâli üzerinde yeniden kontrol edildi: her cevap bir dosya ve satıra bağlıdır, döndürme davranışı emülatörde denendi. Play ekran görüntüsü ve o haftanın AI satırları `[doldur]`.

**Öğrenci:** [doldur] **No:** [doldur] **Proje:** YemekhaneApp **Tarih:** 4. hafta (07–13.12.2026 [teyit et])

> **1.1 notu (27.12.2026):** Aşağıdaki cevaplar 1.0'ı anlatır. Hocanın güvenlik notlarından sonra giriş, yetki ve bakiye sunucuya taşındı, Room şifrelendi: güncel cevap [h6/guvenlik.md](../h6/guvenlik.md).

## 1. Bu hafta hedefim neydi?

İkinci önemli özelliği eklemek, AI'nin yazdığı kodu kontrol sorularıyla sorgulamak, hata ve internetsiz durumda uygulamanın çökmediğini göstermek.

## 2. Çekirdek özellik 2: yoğunluk ve ana ekran widget'ı

- [`dbd2985`](https://github.com/Erentalhaokan/YemekhaneApp/commit/dbd2985) (07.12.2026): ana ekran widget'ı (kişisel kısıt) ve yoğunluk göstergesi. [teyit et: Rapor 4'te çekirdek özellik 2 olarak bunu mu yazdın?]
- Yoğunluk sonra hocanın isteğiyle 11:00–14:00 arası 20 dakikalık dilimlerin tahminine çevrildi (`3c1fee9`, `4cd246a`, 19.12).
- Demo, 1.0: [yoğunluk kartı](../ekran-goruntuleri/2-yogunluk.png), [widget](../ekran-goruntuleri/8-widget.png). [doldur: 4. haftadaki demo videosu / ekran görüntüsü]

## 3. AI kodunu sorgulama: kılavuzun kontrol soruları

| Soru | Cevap (kodun yeri) | Durum |
|---|---|---|
| **Veri doğrulanıyor mu?** | Menü Yönetimi kaydetmeden önce boş ad/kategoriyi ve 0–9999 dışı kaloriyi reddeder ("meal_invalid"), `MenuManagementFragment.save` ([satır 214](../app/src/main/java/com/example/yemekhane/ui/account/MenuManagementFragment.kt#L214)). Dilim tahminleri yalnızca 0–100 ([satır 293](../app/src/main/java/com/example/yemekhane/ui/account/MenuManagementFragment.kt#L293)); ücret sıfırdan büyük olmalı ([satır 254](../app/src/main/java/com/example/yemekhane/ui/account/MenuManagementFragment.kt#L254)). Alan uzunlukları sınırlı: ad 70, kategori 35, kalori 4, ücret 9 karakter (`fragment_menu_management.xml`). Girişte boş numara/şifre alan hatası verir (`StudentLoginFragment`, satır 26–28). Tercihlerde bozuk kayıt varsayılana döner (`UserPreferences.slotPercents`, `MealRatingsTest`) | ✅ |
| **Güvenlik kuralları var mı?** | Menü Yönetimi'ne yalnızca yetkili rolüyle gidilir ([`AccountFragment.kt:53`](../app/src/main/java/com/example/yemekhane/ui/account/AccountFragment.kt#L53)). Dışa açık tek bileşen başlatıcı aktivitedir; widget ve alarm alıcıları `exported="false"`. INTERNET izni yok; veri cihazdan çıkmaz. **Bilinen sınır:** giriş bir demodur; numara ve şifre kodda sabittir ve ekranda ipucu olarak yazar. **1.1'de giderildi:** kimlik ve rol sunucuda, bkz. [guvenlik.md](../h6/guvenlik.md) | ✅ 1.1 |
| **Hata durumunda ne oluyor?** | Bütün Room çağrıları `SQLException` yakalar ve çökme yerine mesaj gösterir: Bugün (`HomeFragment.kt:99`), Haftalık (`WeeklyMenuFragment.kt:78`), Favoriler (`FavoritesFragment.kt:59`), Menü Yönetimi okuma/kaydetme (`:138`, `:235`, "Menü açılamadı." / "Menü kaydedilemedi. Tekrar deneyin."), widget (`TodayWidgetProvider.kt:112`), bildirim (`MenuReminder.kt:56`) | ✅ |
| **Gereksiz veritabanı çağrısı var mı?** | Her depo çağrısı tek bir `withTransaction` içinde `seedIfNeeded()` ile başlar ([`MenuRepository.kt:19–33`](../app/src/main/java/com/example/yemekhane/data/MenuRepository.kt#L19)); yani her okumada fazladan küçük bir "örnek hafta var mı?" sorgusu çalışır. Bilinçli tercih: widget ve bildirim, uygulama hiç açılmamışken de veriyi kurabilsin. Kaydetmede `getDayMenu` önce ve sonra çağrılır; önceki okuma favori bildirimi için eski adı karşılaştırır. Ölçülen etki yok denecek kadar az (9 satırlık tablo) | ◐ Bilinçli |
| **Ekran döndürülünce ne oluyor?** | Menü Yönetimi taslağı (tarih, seçili yemek, kaydedilmemiş alanlar, dilim tahminleri) `onSaveInstanceState` ile korunur ([satır 85](../app/src/main/java/com/example/yemekhane/ui/account/MenuManagementFragment.kt#L85)). **21.12.2026 emülatör denemesi:** kalori alanı kaydetmeden 120 → 135 yapıldı, ekran yataya ve geri döndürüldü; değer 135 olarak korundu, çökme kaydı yok; kaydedilmeden çıkılınca menü 120 kaldı ([kanıt](kanit/dondurme-menu-yonetimi.png)). Diğer ekranlar döndürülünce veriyi Room'dan yeniden okur (ViewModel yok; bedeli [mimari.md](../h6/mimari.md#katmanlar)) | ✅ |

## 4. "AI hataları": bulunan sorunlar, neden sorun, düzeltme (önce/sonra)

AI'nin yazdığı kodda bulunan 6 sorun; her biri dosya ve fonksiyon, neden sorun olduğu, önce/sonra kodu, commit ve mümkünse önce başarısız olan bir testle: [ai-gunlugu.md "AI hataları"](../h5/ai-gunlugu.md#ai-hataları).

Not: Bu 5 hata 19.12.2026'da (5. hafta) bulundu ve düzeltildi. [doldur: 4. haftada kendi Rapor 4'ünde yazdığın 3 sorun farklıysa onları buraya ekle.]

## 5. Hata yönetimi ve offline davranış

- Uygulama ağa hiç bağlanmaz (INTERNET izni yok), bu yüzden "ağ kesilince" durumu yoktur: menü, ücret ve yoğunluk tahmini cihazdaki Room ve tercihlerden gelir.
- Uçak modunda ekranlar ve widget: [internetsiz-ucak-modu.png](../h6/kanit/internetsiz-ucak-modu.png), [release-widget-ucak-modu.png](../h6/kanit/release-widget-ucak-modu.png).
- Veritabanı hatasında kullanıcıya gösterilen mesaj: "Menü açılamadı." (`menu_unavailable`), kaydetmede "Menü kaydedilemedi. Tekrar deneyin." (`menu_save_failed`). Uygulama çökmez; bölüm 3'teki satırlar.
- Hafta sonu ve servis dışı saat: boş ekran yerine sıradaki iş gününün menüsü ve "Pazartesi 11:00'de açılıyor" (`3b48358`, `a6457f2`).

## 6. Play: güncel sürüm iç testte

[doldur: versionCode artırılmış AAB'nin iç test kanalındaki ekran görüntüsü, sürüm numarası görünür hâlde. Depoda doğrulanan: 0.4-beta (versionCode 3) imzalı AAB 17.12.2026'da üretildi, bkz. [H3 imzalama notu](../h3/README.md) (bölüm 5).]

## 7. Hafta içi commit'ler (en az 3)

| Commit | Tarih | İş |
|---|---|---|
| [`dbd2985`](https://github.com/Erentalhaokan/YemekhaneApp/commit/dbd2985) | 07.12.2026 | Ana ekran widget'ı ve yoğunluk |

**Dürüst not:** Bu hafta tek commit var. Favoriler, alerjen ve bildirimler 15.12'de (5. hafta) PR #1 ile geldi. [doldur: nedeni]

## 8. AI günlüğü (bu hafta en az 6 yeni satır)

Günlükte bu haftaya ait tek satır var (`dbd2985`, içeriği `[teyit et]`). [doldur]

## 9. Kontrol listesi (Rapor 4'te olması gerekenler)

- [x] Çekirdek özellik 2'nin demosu: bölüm 2 (o haftanın videosu [doldur])
- [x] "AI hataları" tablosu: 3+ sorun, neden, önce/sonra: bölüm 4
- [x] Hata yönetimi ve offline davranış kanıtı: bölüm 3 ve 5
- [ ] İç test kanalında güncel sürüm (numara görünür): bölüm 6, [doldur]
- [ ] Hafta içi en az 3 commit: 1 commit (bölüm 7)
- [ ] AI günlüğü en az 6 satır: bölüm 8, [doldur]
