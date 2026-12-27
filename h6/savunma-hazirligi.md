# Final oturumu hazırlığı

Kılavuzdaki akış: 5 dk sunum, 5 dk canlı demo (gerçek cihaz, imzalı APK), 30–40 dk Change Request, 10 dk kod savunması.

## 5 dakikalık sunum

1. **Problem (1 dk):** Muş Alparslan Üniversitesi yemekhanesinde 11:00–14:00 arası kalabalık; öğrenci menüyü, ücreti ve ne zaman gitmesi gerektiğini önceden bilmiyor.
2. **Kullanıcı (30 sn):** Öğrenci (menü, bakiye, ne zaman gideyim), personel (yemek ücreti), yemekhane yetkilisi (menüyü ve yoğunluk tahminini girer). Personalar: Rapor 1 [teyit et].
3. **Çözüm (1 dk):** Bugün ve Haftalık menü, kalori, tek menü ücreti (öğrenci 40 ₺), 20 dakikalık dilimlerin tahmini yoğunluğu, favoriler, alerjen uyarısı, bildirimler; menü internetsiz de açılır.
4. **Kişisel kısıt (1 dk):** Uygulamayı açmadan ana ekran widget'ı; veriyi doğrudan Room'dan okur, dokununca Bugün açılır, menü/yoğunluk değişince güncellenir ([README](../README.md#kişisel-kısıt-ana-ekran-widgetı)).
5. **Mimari ve AI (1 dk):** Room seçimi ([mimari.md](mimari.md)); 1.1'de sunucuda yetki ve bakiye, şifreli Room ([guvenlik.md](guvenlik.md)); AI'nin hataları ve nasıl yakalandı ([ai-gunlugu.md](../h5/ai-gunlugu.md#ai-hataları)).
6. **Dürüst sınırlar (30 sn):** Yoğunluk gerçek ölçüm değil, tahmini; bakiye deneme verisi, gerçek ödeme yok; root'lu telefon kendi ekranını değiştirebilir ama sunucudaki bakiyeyi değiştiremez.

## 5 dakikalık demo (gerçek telefonda, imzalı APK)

1. Telefonu **uçak moduna** al (internetsiz çalıştığını göstermek için).
2. Ana ekrandaki widget: menü, kalori, 40 ₺ / 80 ₺, o anki dilimin yoğunluğu. Widget'a dokun → Bugün ekranı açılır.
3. Bugün: yoğunluk kartı, en sakin dilim, 9 çubuklu grafik; bir yemeği favorile, "ne zaman gideyim?" önerisi.
4. Uçak modunu **kapat**. Hesabım → Öğrenci Girişi → bakiye → 200 ₺ için talep aç; bakiyenin **artmadığını** göster ("yetkili onayı bekliyor").
5. Çıkış → Yetkili Girişi → Yükleme Talepleri → onayla. Sonra Menü Yönetimi → bir yemeğin adını değiştir, kaydet → ana ekrana dön, **widget yeni adı gösterir** (kısıtın "değişince güncellenir" kısmı). İstersen öğrenciyle tekrar gir: bakiye 200 ₺ artmış.
6. Yedek: Ayarlar → Dil → English (her şey İngilizce, widget dahil).

Demo öncesi: iki deneme hesabını ve parolalarını yanında bulundur (depoda yazmaz); telefonun internetini dene. Saat 11:00–14:00 dışındaysa widget "11:00'de açılıyor" gösterir; yoğunluk çubuğunu göstermek için Menü Yönetimi'nden tahmin değiştirmek ya da grafiği göstermek yeterli.

## Savunma soruları: cevap ve kodun yeri

| Soru | Kısa cevap | Kod |
|---|---|---|
| Giriş işlemi kodun neresinde? | Giriş ekranı `AccountRepository.signIn`'i çağırır; numara ve parolayı Firebase Authentication doğrular, rol sunucudaki `accounts/{uid}` kaydından okunur. Rol giriş türüne uymuyorsa oturum kapatılır. `accountSections(role)` yalnızca hangi düğmenin görüneceğini belirler | [`StudentLoginFragment`](../app/src/main/java/com/example/yemekhane/ui/account/StudentLoginFragment.kt), [`AccountRepository.signIn`](../app/src/main/java/com/example/yemekhane/data/AccountRepository.kt), [`AccountSections`](../app/src/main/java/com/example/yemekhane/ui/account/AccountSections.kt) |
| Bu veriyi neden böyle saklıyorsunuz? | Menü ilişkisel ve widget aynı veritabanını okumalı → Room. Küçük ayarlar (favori, puan, dil, tahminler, ücret) → SharedPreferences. Roller, bakiye ve yayımlanan menü → Firestore, çünkü telefona güvenilmez; Room'daki şifreli kopya çevrimdışı gösterim için | [mimari.md "Veri modeli"](mimari.md#veri-modeli) |
| İnternet yokken bu ekran ne yapıyor? | Bugün, Haftalık, Favoriler ve widget Room'daki son menüyü gösterir. Hesabım son bilinen bakiyeyi saatiyle yazar. Giriş, talep ve kaydetme "Sunucuya ulaşılamadı" der; kayıt kuyruğa alınıp sonradan gönderilmez | [kanıt](kanit/internetsiz-ucak-modu.png), `AndroidManifest.xml` |
| API çağrısı başarısız olursa ne olur? | Bütün sunucu hataları `ServerException`'a çevrilir (çevrimdışı, reddedildi, değişti…), ekranda nedeni yazar ve cihazdaki veri değişmez. Veritabanı hatasında "Menü açılamadı." çıkar; uygulama çökmez | [`FirebaseServer.call`](../app/src/main/java/com/example/yemekhane/data/FirebaseServer.kt), [`ServerMessages.kt`](../app/src/main/java/com/example/yemekhane/ui/account/ServerMessages.kt) |
| Yetkili kontrolünü atlatırsam (değiştirilmiş APK, root) ne olur? | Ekranı görebilirsin ama sunucu kaydı reddeder: kurallar rolü her istekte sunucudaki kayıttan okur. Test: "sahte rol bilgisi taşıyan jeton menü yazma izni vermez" | [`firestore.rules`](../firebase/firestore.rules), [`rules.test.mjs`](../firebase/test/rules.test.mjs) |
| Bakiyemi telefonda değiştirsem? | Yalnızca kendi ekranın değişir; ilk yenilemede sunucudaki değer gelir. Sunucuda bakiye yalnızca onaylanan talep kadar artar | `isApproval` ([`firestore.rules`](../firebase/firestore.rules)), [`AccountRepositoryTest`](../app/src/androidTest/java/com/example/yemekhane/data/AccountRepositoryTest.kt) |
| Veritabanının anahtarı nerede? | Kodda değil. İlk açılışta rastgele üretilir, Android Keystore'daki dışarı çıkmayan anahtarla şifrelenip saklanır | [`DatabaseKey.kt`](../app/src/main/java/com/example/yemekhane/data/DatabaseKey.kt), [`EncryptedDatabase.kt`](../app/src/main/java/com/example/yemekhane/data/EncryptedDatabase.kt) |
| Widget veriyi nasıl okuyor, ne zaman güncelleniyor? | `onUpdate` → `goAsync()` → `Dispatchers.IO` → `MenuRepository.getDayMenu`. Güncelleme: yetkili kaydedince `requestUpdate()`, her dilim sınırında ve gece yarısı `AlarmManager`, uygulama açılınca | [`TodayWidgetProvider`](../app/src/main/java/com/example/yemekhane/ui/widget/TodayWidgetProvider.kt), [`WidgetRefresh.kt`](../app/src/main/java/com/example/yemekhane/ui/widget/WidgetRefresh.kt) |
| Yoğunluk nasıl hesaplanıyor? | Ölçülmüyor. 9 dilimin (11:00–14:00, 20'şer dk) tahmini yüzdesi yetkilinin girdiği değerlerden okunur; saat İstanbul saatine göre dilime çevrilir; <%50 sakin, <%80 orta, üstü yoğun | [`OccupancySchedule.kt`](../app/src/main/java/com/example/yemekhane/data/OccupancySchedule.kt) (`serviceStatus`, `levelOf`, `quietestSlot`) |
| Bu kodu AI mı yazdı? Neyi neden değiştirdiniz? | AI günlüğü ve AI hataları tablosu; her düzeltmenin commit'i ve testi | [ai-gunlugu.md](../h5/ai-gunlugu.md) |
| Şu fonksiyonu başka şekilde yazabilir misiniz? | Örnek: `Campus.nextServiceDay` şimdi `generateSequence(date) { it.plusDays(1) }.first(::servesOn)`; döngüyle: `var d = date; while (!servesOn(d)) d = d.plusDays(1); return d`. Test: `OccupancyScheduleTest.nextServiceDaySkipsTheWeekend` | [`Campus.kt`](../app/src/main/java/com/example/yemekhane/data/Campus.kt) |
| Mağaza sayfasındaki iddiaları uygulama karşılıyor mu? | Her iddia koddan kontrol edildi; "tahmini", "deneme bakiyesi", "gerçek ödeme alınmaz" uyarıları metinde var | [magaza-kaydi.md](../h5/magaza-kaydi.md) |

## Olası Change Request'ler

Kılavuzdaki örnekler ve bu projede nereden başlanacağı:

| İstek | Nereden başlanır | Dikkat |
|---|---|---|
| "Temel işlev internetsiz çalışsın" | Menü, haftalık, favoriler ve widget zaten öyle; uçak modunda göster | Giriş ve kaydetme bilerek internet ister |
| "Bir ekran kamerayla çalışsın" (ör. yetkili yemeğin fotoğrafını çeksin) | `MenuManagementFragment`'a `registerForActivityResult(ActivityResultContracts.TakePicturePreview())`; bitmap'i `filesDir`'e menü anahtarı + sıra adıyla kaydet; `MealRows` satırında göster | Sistem kamera uygulamasını çağırmak `CAMERA` izni istemez; Room şeması değişirse sürüm 5 ve yeni geçiş gerekir, dosya adıyla tutmak bunu önler |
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
