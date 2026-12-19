# Final oturumu hazırlığı

Kılavuzdaki akış: 5 dk sunum, 5 dk canlı demo (gerçek cihaz, imzalı APK), 30–40 dk Change Request, 10 dk kod savunması.

## 5 dakikalık sunum

1. **Problem (1 dk):** Muş Alparslan Üniversitesi yemekhanesinde 11:00–14:00 arası kalabalık; öğrenci menüyü, ücreti ve ne zaman gitmesi gerektiğini önceden bilmiyor.
2. **Kullanıcı (30 sn):** Öğrenci (menü, bakiye, ne zaman gideyim), personel (yemek ücreti), yemekhane yetkilisi (menüyü ve yoğunluk tahminini girer). Personalar: Rapor 1 [teyit et].
3. **Çözüm (1 dk):** Bugün ve Haftalık menü, kalori, tek menü ücreti (öğrenci 40 ₺), 20 dakikalık dilimlerin tahmini yoğunluğu, favoriler, alerjen uyarısı, bildirimler; internetsiz.
4. **Kişisel kısıt (1 dk):** Uygulamayı açmadan ana ekran widget'ı; veriyi doğrudan Room'dan okur, dokununca Bugün açılır, menü/yoğunluk değişince güncellenir ([README](../README.md#kişisel-kısıt-ana-ekran-widgetı)).
5. **Mimari ve AI (1 dk):** Room seçimi ([mimari.md](mimari.md)); AI'nin 5 hatası ve nasıl yakalandı ([ai-gunlugu.md](../h5/ai-gunlugu.md#ai-hataları)).
6. **Dürüst sınırlar (30 sn):** Yoğunluk gerçek ölçüm değil, tahmini; yetkili düzenlemesi yalnızca o cihazda; bakiye deneme verisi.

## 5 dakikalık demo (gerçek telefonda, imzalı APK)

1. Telefonu **uçak moduna** al (internetsiz çalıştığını göstermek için).
2. Ana ekrandaki widget: menü, kalori, 40 ₺ / 80 ₺, o anki dilimin yoğunluğu. Widget'a dokun → Bugün ekranı açılır.
3. Bugün: yoğunluk kartı, en sakin dilim, 9 çubuklu grafik; bir yemeği favorile, "ne zaman gideyim?" önerisi.
4. Hesabım → Öğrenci Girişi (`2026001` / `1234`) → bakiye, 200 ₺ deneme yüklemesi.
5. Çıkış → Yetkili Girişi (`1001` / `4321`) → Menü Yönetimi → bir yemeğin adını değiştir, kaydet → ana ekrana dön, **widget yeni adı gösterir** (kısıtın "değişince güncellenir" kısmı).
6. Yedek: Ayarlar → Dil → English (her şey İngilizce, widget dahil).

Demo öncesi: saat 11:00–14:00 dışındaysa widget "11:00'de açılıyor" gösterir; yoğunluk çubuğunu göstermek için Menü Yönetimi'nden tahmin değiştirmek ya da grafiği göstermek yeterli.

## Savunma soruları: cevap ve kodun yeri

| Soru | Kısa cevap | Kod |
|---|---|---|
| Giriş işlemi kodun neresinde? | Giriş ekranı numara ve şifreyi `DemoSession.signIn`'e verir; doğruysa rol SharedPreferences'a (`demo_session`) yazılır. Deneme girişidir, sunucu yok. Hesabım'da kimin neyi gördüğü `accountSections(role)` ile belirlenir | [`StudentLoginFragment`](../app/src/main/java/com/example/yemekhane/ui/account/StudentLoginFragment.kt), [`DemoSession.signIn`](../app/src/main/java/com/example/yemekhane/data/DemoSession.kt), [`AccountSections`](../app/src/main/java/com/example/yemekhane/ui/account/AccountSections.kt) |
| Bu veriyi neden böyle saklıyorsunuz? | Menü ilişkisel ve widget aynı veritabanını okumalı → Room. Küçük ayarlar (favori, puan, dil, tahminler, ücret) → SharedPreferences. Bakiye gerçek değil → bellekte | [mimari.md "Veri modeli"](mimari.md#veri-modeli) |
| İnternet yokken bu ekran ne yapıyor? | Aynı şeyi; uygulamanın ağ izni bile yok (birleştirilmiş release manifestinde INTERNET izni yok; yalnızca bildirim ve açılışta alarmı yeniden kurma izni var). Uçak modunda denendi | [kanıt](kanit/internetsiz-ucak-modu.png), `AndroidManifest.xml` |
| API çağrısı başarısız olursa ne olur? | API yok. Karşılığı veritabanı hatası: `SQLException` yakalanır, ekranda "Menü açılamadı." mesajı çıkar, widget da aynı mesajı gösterir; uygulama çökmez | `HomeFragment` (`catch (_: SQLException)`), `TodayWidgetProvider.buildViews` |
| Widget veriyi nasıl okuyor, ne zaman güncelleniyor? | `onUpdate` → `goAsync()` → `Dispatchers.IO` → `MenuRepository.getDayMenu`. Güncelleme: yetkili kaydedince `requestUpdate()`, her dilim sınırında ve gece yarısı `AlarmManager`, uygulama açılınca | [`TodayWidgetProvider`](../app/src/main/java/com/example/yemekhane/ui/widget/TodayWidgetProvider.kt), [`WidgetRefresh.kt`](../app/src/main/java/com/example/yemekhane/ui/widget/WidgetRefresh.kt) |
| Yoğunluk nasıl hesaplanıyor? | Ölçülmüyor. 9 dilimin (11:00–14:00, 20'şer dk) tahmini yüzdesi yetkilinin girdiği değerlerden okunur; saat İstanbul saatine göre dilime çevrilir; <%50 sakin, <%80 orta, üstü yoğun | [`OccupancySchedule.kt`](../app/src/main/java/com/example/yemekhane/data/OccupancySchedule.kt) (`serviceStatus`, `levelOf`, `quietestSlot`) |
| Bu kodu AI mı yazdı? Neyi neden değiştirdiniz? | AI günlüğü ve AI hataları tablosu; her düzeltmenin commit'i ve testi | [ai-gunlugu.md](../h5/ai-gunlugu.md) |
| Şu fonksiyonu başka şekilde yazabilir misiniz? | Örnek: `Campus.nextServiceDay` şimdi `generateSequence(date) { it.plusDays(1) }.first(::servesOn)`; döngüyle: `var d = date; while (!servesOn(d)) d = d.plusDays(1); return d`. Test: `OccupancyScheduleTest.nextServiceDaySkipsTheWeekend` | [`Campus.kt`](../app/src/main/java/com/example/yemekhane/data/Campus.kt) |
| Mağaza sayfasındaki iddiaları uygulama karşılıyor mu? | Her iddia koddan kontrol edildi; "tahmini", "deneme bakiyesi", "değişiklik yalnızca bu cihazda" uyarıları metinde var | [magaza-kaydi.md](../h5/magaza-kaydi.md) |

## Olası Change Request'ler

Kılavuzdaki örnekler ve bu projede nereden başlanacağı:

| İstek | Nereden başlanır | Dikkat |
|---|---|---|
| "Temel işlev internetsiz çalışsın" | Zaten öyle; uçak modunda göster | — |
| "Bir ekran kamerayla çalışsın" (ör. yetkili yemeğin fotoğrafını çeksin) | `MenuManagementFragment`'a `registerForActivityResult(ActivityResultContracts.TakePicturePreview())`; bitmap'i `filesDir`'e menü anahtarı + sıra adıyla kaydet; `MealRows` satırında göster | Sistem kamera uygulamasını çağırmak `CAMERA` izni istemez; Room şeması değişirse sürüm 4 ve yeni geçiş gerekir, dosya adıyla tutmak bunu önler |
| "Kullanıcının son davranışına göre içerik değişsin" | Puan ve favori verisi zaten var: `bestRatedThisWeek` ([`MealRatings.kt`](../app/src/main/java/com/example/yemekhane/data/MealRatings.kt)), favori önerisi `HomeFragment` (yoğunluk kartındaki "ne zaman gideyim?"). Örn. Bugün'de 4+ puan verdiği yemek varsa üstte vurgula | Saf fonksiyon olarak yaz, JVM birim testi ekle |
| Dilim süresi 15 dakika olsun | `ServiceHours.SLOT_MINUTES` ve `SLOT_COUNT` ([`OccupancySchedule.kt`](../app/src/main/java/com/example/yemekhane/data/OccupancySchedule.kt)); `DEFAULT_PERCENTS` 12 değer olmalı | Kayıtlı 9 değerlik tahminler otomatik olarak varsayılana döner (sayı uymazsa); widget yenileme saatleri `nextWidgetRefresh`'ten gelir |
| Yeni bir ekran / sekme | `res/navigation/nav_graph.xml`, `res/menu/bottom_nav_menu.xml`, yeni fragment; Türkçe ve İngilizce metin (`values/` ve `values-en/`) | Lint, çevirisi olmayan metinde hata verir |

## Prova alıştırmaları ("bu kodu ben nasıl değiştiririm?")

Kılavuz prova için "uygulamayı internetsiz açın, bir ekranı çıkarın" diyor. Bunları bir dalda dene, sonra dalı sil:

1. **Favoriler sekmesini çıkar:** `bottom_nav_menu.xml`'den `favoritesFragment` öğesini, `nav_graph.xml`'den hedefi sil; derleyici `MainActivity`'deki rozet kodunu (`removeBadge`, `getOrCreateBadge`) ve `Notifier`'daki favori bildirimini gösterecek. Hangi testlerin kırıldığına bak.
2. **Hafta sonunu değiştir:** `Campus.servesOn` cumartesiyi de kapsasın; hangi testler kırılıyor, widget ve Bugün ne gösteriyor?
3. **Yoğun eşiğini %70 yap:** `levelOf`; `OccupancyScheduleTest`'te hangi beklenti değişmeli?

## Change Request sonuç notu (oturumdan sonra 24 saat içinde)

```text
Change Request sonuç notu · YemekhaneApp · [tarih]

İstenen değişiklik: [doldur: hocanın verdiği cümle]
Anladığım: [doldur: 1–2 cümle]
Değiştirdiğim dosyalar: [doldur: dosya → ne değişti]
AI'dan ne aldım, neyi değiştirdim: [doldur]
Nasıl test ettim: [doldur: komut / senaryo, sonuç]
Bitmeyen / sonra yapılacak: [doldur]
Commit: [doldur]
```
