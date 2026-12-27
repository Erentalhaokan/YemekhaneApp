# Yapay zekâ (AI) kullanım günlüğü

Bu günlük, projede yapay zekâ araçlarının hangi işte, nasıl kullanıldığını; hangi kararların geliştiriciye ait olduğunu ve AI çıktısının nasıl doğrulandığını kayıt altına alır. Yalnızca gerçekten olan işler yazılır. Kaydı bulunmayan eski işler **[teyit et]** olarak işaretlidir ve geliştirici tarafından doldurulur.

## Kullanılan araçlar

| Araç | Nerede | Ne için |
|---|---|---|
| Claude Code (VS Code eklentisi; model: Claude Opus 5.5) | Proje klasöründe, geliştiricinin bilgisayarında | Kod inceleme, ortam kurulumu, belge taslakları, komut çalıştırma |
| Proje yönergeleri (`CLAUDE.md`, `AGENTS.md`) | Yerel; depoya gönderilmez | AI'nin proje kurallarına (Türkçe, İstanbul saat dilimi, test komutları, commit kuralları) uyması |
| Graphify | Yerel `graphify-out/` | Kod yapısının grafiğini çıkarıp AI'ye mimariyi hızlı anlatmak |
| [teyit et] Diğer araçlar (ör. ChatGPT, Gemini, Copilot) | [teyit et] | [teyit et] |

## Haftalara göre satır sayısı

Kılavuz her raporda o haftanın en az belirli sayıda günlük satırını istiyor. Haftalar 16.11.2026 Pazartesi'den başlar [teyit et: hocanın duyurduğu takvim].

| Hafta | Tarihler | Kılavuzun istediği en az | Günlükte | Durum |
|---|---|---|---|---|
| 1 | 16.11–22.11 | 3 | 0 | ⏳ [doldur]: o haftanın AI kullanımı geliştiricide |
| 2 | 23.11–29.11 | 3 | 0 | ⏳ [doldur]: o haftanın AI kullanımı geliştiricide |
| 3 | 30.11–06.12 | 6 | 1 | ⏳ [doldur]: o haftanın AI kullanımı geliştiricide |
| 4 | 07.12–13.12 | 6 | 1 | ⏳ [doldur]: o haftanın AI kullanımı geliştiricide |
| 5 | 14.12–20.12 | 5 | 21 | ✅ |
| 6 | 21.12–27.12 | — | 6 | — |
| **Toplam** | | | **29** | |

## Günlük

| Hafta | Tarih | Aşama (commit / iş) | AI'a verilen görev ve AI çıktısı | Benim yaptığım ve neden | Kanıt |
|---|---|---|---|---|---|
| 3 | 2026-12-03 | `7a69396` 3. hafta Android projesi | [teyit et] | [teyit et] | Commit |
| 4 | 2026-12-07 | `dbd2985` Ana ekran widget'ı | [teyit et] | [teyit et] | Commit, widget testleri (`TodayWidgetProviderTest`) |
| 5 | 2026-12-15 | `c91a75f` Favoriler, alerjen tercihleri, bildirimler | [teyit et] | [teyit et] | Commit, PR #1, CHANGELOG 0.4-beta |
| 5 | 2026-12-17 | `4052512` Play için paket adı değişikliği | [teyit et] | [teyit et] | Commit |
| 5 | 2026-12-17 | `c75638b` Gizlilik politikası (GitHub Pages) | [teyit et] | [teyit et] | Commit, yayındaki sayfa |
| 5 | 2026-12-18 | Proje incelemesi | Graphify raporu, README, CHANGELOG ve git geçmişini okuyup projenin durumunu özetledi; README'deki eski paket adı uyarısı ile `CLAUDE.md`'deki eski veritabanı sürümü bilgisi gibi tutarsızlıkları listeledi | Sonraki adıma geliştirici karar verdi | Bu oturum |
| 5 | 2026-12-18 | Android SDK ve emülatör kurulumu | Bu bilgisayarda SDK olmadığını tespit etti; Google'ın resmî deposundan komut satırı araçlarını indirip SHA-1 sağlama toplamını doğruladı; platform 36.1, build-tools 36.0.0 ve API 37 sistem imajını kurdu; `Pixel_7` sanal cihazını oluşturdu; `local.properties` dosyasını yeni SDK yoluna çevirdi | Kurulumu geliştirici onayladı. Uygulama derlendi, emülatöre kuruldu ve ekran görüntüsüyle açıldığı doğrulandı | Bu oturum; `local.properties` (depoya gönderilmez) |
| 5 | 2026-12-18 | Emülatör penceresinin ekrana sığmaması | Pencerenin ekranın dışına taştığını ölçtü (881 px yükseklik, 816 px kullanılabilir alan); emülatörün pencere ölçeği ayarını düzeltti | Sorunu geliştirici bildirdi; pencere ölçüsü yeniden ölçülerek doğrulandı | Bu oturum |
| 5 | 2026-12-18 | H5 teslim belgeleri (`h5/`) | Hocanın değerlendirmesini repo durumuyla karşılaştırdı; mağaza kaydı, ASO, tanıtım planı, test senaryoları, testçi anketi ve bu günlüğün taslağını yazdı. İddiaları koddan doğruladı (izinler, metinler, davranışlar) ve belgeleri komutla kontrol etti (karakter sınırları, `[doldur]` alanları, e-posta adresi olmaması) | Belge yapısını ve kapsamını geliştirici onayladı. Gerçek cihaz sonuçları, testçi yanıtları ve eski AI kullanımı AI tarafından **doldurulmadı**; geliştirici dolduracak | `1862198` |
| 5 | 2026-12-18 | H5 belgelerinin bağımsız incelemesi | Ayrı bir AI gözden geçiricisi belgelerdeki her iddiayı uygulamanın koduyla karşılaştırdı. Önemli bulgu: mağaza metni ve tanıtım planı, personelin girdiği menü ve doluluğun diğer kullanıcılara ulaştığını ima ediyordu; uygulama ağa bağlanmadığı için bu değişiklikler yalnızca o cihazda kalıyor. Metinler buna göre düzeltildi; test senaryolarındaki yanlış beklentiler (S1, S6, S9, S10) giderildi | Düzeltmeler komutla yeniden kontrol edildi | `0b40bed` |
| 5 | 2026-12-18 | 13 senaryonun emülatörde çalıştırılması | Temiz kurulumla 13 senaryoyu adb ile sürdü, ekran metinlerini ve görüntülerini kontrol etti, sonuçları ve 2 bulguyu (B1 Türkçe büyük harf, B2 büyük yazıda fiyat satırı) [test-senaryolari.md](test-senaryolari.md) dosyasına yazdı. S7'de bildirimin gelişi ve S13'te TalkBack'in sesli denenmesi yapılamadı; "kısmen" olarak işaretlendi | Gerçek cihaz sütunu geliştiriciye bırakıldı | `0b40bed` |
| 5 | 2026-12-18 | B1 ve B2 düzeltmeleri | Önce başarısız olan bir cihaz testi yazdı (`TurkishTextTest`: İngilizce cihazda "BİLDİRİMLER" ve fiyatta bölünmeyen boşluk), sonra 12 başlığı Türkçe büyük harf kuralı kullanan `OverlineTextView`'a geçirdi ve fiyat biçimlerinde "₺"den önce U+00A0 kullandı | Geliştirici düzeltmeyi istedi; 13 birim + 15 cihaz testi geçti, lint 0 hata; emülatörde "BAKİYENİZ" ve büyük yazıda bölünmeyen fiyat gözlendi | `56e20f9`, `5ae1877` |
| 5 | 2026-12-19 | 20 dakikalık dilimlere göre yoğunluk (hocanın isteği) | Gerçek ölçüm olmadığı için yaklaşımları karşılaştırdı (sabit dilim tahmini, sayacın dilim ortalaması, sunucu) ve tahmin tablosunu önerdi. Önce başarısız olan testler yazdı (`OccupancyScheduleTest`, `WidgetRefreshTest`, 2→3 geçiş testi, widget testleri), sonra giriş/çıkış sayacını kaldırıp 11:00–14:00 arasında 9 dilim, Bugün kartında çubuk grafik, Menü Yönetimi'nde tahmin düzenleme, dilim sınırlarında widget yenilemesi ve dilim başında "sakinleşiyor" bildirimi ekledi. Emülatörde inexact alarmın ~20 dakikaya kadar kayabildiğini gördü ve dilim alarmını 10 dakikalık pencereye çevirdi | Tasarımı ve varsayılan tahminleri (25, 40, 65, 90, 95, 80, 60, 40, 20) geliştirici onayladı; değerler gerçek ölçüm değil, ekranda "tahmini" yazar. 16 birim + 16 cihaz testi geçti, lint 0 hata; emülatörde kart, personel düzenleme ve bildirim gözlendi | `3c1fee9`, `4cd246a`, `d01e64f`, `f1d2ab1` |
| 5 | 2026-12-19 | Paylaş düğmesi, "ne zaman gideyim?" önerisi, GitHub Actions | Projeyi geliştirmek için öneriler sıraladı; geliştirici "önemli gördüklerini ekleyelim" deyince ilk üçünü yaptı. Önce başarısız olan testleri yazdı (`quietestSlotFrom` birim testleri, `MenuShareTest`), sonra Bugün ekranına paylaş düğmesini ve kartta favori yemeğe göre en sakin kalan dilim önerisini, depoya birim testi ve lint çalıştıran iş akışını ekledi. Emülatörde önerinin dar sütunda sıkıştığını görüp tam genişliğe taşıdı | 18 birim + 17 cihaz testi geçti, lint 0 hata; emülatörde öneri satırı ve paylaşım önizlemesi gözlendi | `c5de8eb` |
| 5 | 2026-12-19 | Yemek puanlama | Geliştiricinin isteğiyle önce başarısız olan testleri yazdı (`MealRatingsTest`: Türkçe küçük harfle eşleştirme, bozuk kayıtlar, "bu hafta sevdiklerin" seçimi; `MealRowsRatingTest`; tercih kalıcılığı), sonra yemek satırına puan düğmesini, 1–5 yıldızlık pencereyi ve haftalık menü özetini ekledi | 22 birim + 19 cihaz testi geçti, lint 0 hata; emülatörde pencere, satırdaki "★ 5/5" ve haftalık özet gözlendi | `3927a30` |
| 5 | 2026-12-19 | İngilizce dil desteği ve uygulama içi dil seçimi | Geliştirici İngilizcenin zorlanmadan eklenip eklenemeyeceğini sordu; kapsamı (yaklaşık 175 metin, tarih/sayı biçimleri, widget ve bildirimler) ve iki yolu (yalnızca telefon dili / uygulama içi seçim) anlattı, geliştirici uygulama içi seçimi istedi. Önce başarısız olan testleri yazdı (`LanguageTest`, `LanguageTextTest`, widget'ın İngilizce testi), sonra İngilizce çeviriyi, Ayarlar'a Sistem / Türkçe / English seçimini, tarih ve sayıların arayüz diline göre biçimlenmesini, widget ve bildirimlerin seçilen dilde yazılmasını ekledi; Play'in dil bölmesini kapattı. Emülatörde "Telefonun dili" düğmesinin kesildiğini görüp etiketi "Sistem" yaptı | Yemek adlarının Türkçe kalması bilinçli tercih. 24 birim + 23 cihaz testi geçti, lint 0 hata; emülatörde iki dilde Bugün, Haftalık, Hesabım ve Ayarlar gözlendi | `14e777a` |
| 5 | 2026-12-19 | Hafta sonu menüsü ve emülatör yavaşlığı | Geliştiricinin ekran görüntüsündeki "menü ve yoğunluk görünmüyor, çok yavaş" şikâyetini inceledi: hafta sonu Bugün ekranı boş kalıyordu. Yavaşlığın uygulamadan değil emülatörden geldiğini, sistem Ayarlar'ının da 4–5 sn'de açılmasıyla gösterdi. `Campus.nextServiceDay` için birim testini ve fonksiyonu yazdı, Bugün ekranını sıradaki iş gününe bağladı; emülatör ayarlarını (çekirdek, RAM, geçici veri bölümü) düzeltti | Düzeltme yalnızca Bugün ekranına yapıldı; widget ve Menü Yönetimi gözden kaçtı (aşağıda AI hataları 1 ve 2) | `3b48358`, `4fa23b7` |
| 5 | 2026-12-19 | 2026 ücretleri ve bakiye yükleme | Geliştirici Muş Alparslan Üniversitesi'nde öğünün 40 ₺ olduğunu, bakiyenin genelde 100/200 ₺ yüklendiğini söyledi. Uygulamadaki yemek başı fiyatın gerçek yemekhaneye uymadığını belirtip üç soru sordu (fiyat yapısı, personel ücreti, bakiye); geliştirici tek menü fiyatını, tahmini personel ücretini ve 100/200 ₺ deneme yüklemesini seçti. Önce başarısız olan testleri yazdı (`MealPricesTest`, `AccountRepositoryTest`, widget testinde yetkili ücreti), sonra yemek başı fiyatları kaldırıp menü ücretini tercihlere, Menü Yönetimi'ne ve bütün ekranlara bağladı; veritabanı sütunlarına dokunmadı (geçiş gerekmedi) | Personel ücreti (80 ₺) tahmindir, teyit edilecek. 32 birim + 24 cihaz testi geçti, lint 0 hata; emülatörde ekranlar ve 200 ₺ yükleme gözlendi | `a905fff` |
| 5 | 2026-12-19 | Widget hafta sonu boş | Geliştirici "simge kayboldu, ortam yoğunluğu gözükmüyor" dedi. AI iki ayrı neden buldu: cihaz testleri uygulamayı kaldırdığı için widget ana ekrandan silinmişti; yeniden eklenince hafta sonu menü ve yoğunluk göstermediği görüldü. Önce başarısız olan widget testleri yazıldı, sonra widget sıradaki iş gününü ve en sakin dilimi gösterecek hâle getirildi | 24 cihaz testi geçti; emülatörde "SIRADAKİ Pazartesi" ve "En sakin 13:40–14:00" görüldü | `a6457f2` |
| 5 | 2026-12-19 | Menü Yönetimi hafta sonu kilitli | Geliştirici yetkili girişinde hiçbir şeyi değiştiremediğini söyledi. AI hatayı emülatörde tekrarladı: tarih bugüne (cumartesi) ayarlı olduğundan alanlar kilitliydi. Varsayılan tarihi sıradaki iş gününe çekti | Emülatörde 120 → 125 kcal kaydedildi, yeniden açılınca korundu, sonra geri alındı. Ekran testi altyapısı olmadığı için yalnızca elle doğrulandı | `d4b2237` |
| 5 | 2026-12-19 | Öğrenci girişinin anlamı | Geliştirici öğrenci girişinin bir farkı olup olmadığını sordu. Yapay zekâ kodu inceleyip tek farkın Hesabım'daki bir yazı olduğunu, bakiyenin girişsiz de göründüğünü tabloyla gösterdi ve kişisel bilgileri öğrenci girişine bağlamayı önerdi; geliştirici onayladı. Önce başarısız olan `AccountSectionsTest` yazıldı, sonra Hesabım düzeni (giriş kartı, Öğrenci No, yetkilide Menü Yönetimi en üstte) değiştirildi | Menü ve yoğunluk bilerek girişsiz bırakıldı. 35 birim + 24 cihaz testi geçti; emülatörde girişsiz, öğrenci ve yetkili hâlleri gözlendi | `787a178` |
| 5 | 2026-12-19 | Ayarlar iki yerde | Geliştirici Ayarlar'ın hem Bugün'de hem Hesabım'da olmasını sorguladı; AI Hesabım'daki düğmeyi kaldırdı, Bugün'deki dişli simgesi kaldı | Hesabım'ın yalnızca hesap işlerini içermesi; emülatörde üç oturum hâli kontrol edildi | `fc4c491` |
| 5 | 2026-12-20 | 6. hafta final paketi | Kılavuzu (PDF) depoyla karşılaştırdı; sürümü 1.0 (versionCode 4) yaptı; README'ye kurulum ve kişisel kısıt bölümünü, `h6/` klasörüne mimari diyagramı, kontrol listesini, kapanış raporu taslağını ve savunma hazırlığını ekledi; uçak modunda prova ve geçici bir test anahtarıyla imzalanmış release sürümünde çökme kontrolü yaptı | Kişisel kısıtın metnini geliştirici verdi (AI depoda bulamayıp sordu). Gerçek imzalı AAB/APK, Play Console ekran görüntüsü ve rapordaki kişisel değerlendirmeler geliştiriciye bırakıldı | `6c3499a` |
| 6 | 2026-12-21 | Emülatör "closed unexpectedly" uyarısı | Geliştirici Android Studio'daki çökme uyarısını gösterdi. AI çökme dökümünü ve AVD klasörünü inceledi: emülatör 20.12 04:41'de hızlı açılış görüntüsünü yazarken çökmüş, `snapshot.pb` 12 bayt kalmıştı ve her açılış bu bozuk görüntüyü yükleyip çöküyordu. Bozuk görüntüyü silip emülatörü bir kez sıfırdan açtı | Uygulama verisi ve widget korundu; geliştiriciye emülatörü pencereden kapatması söylendi | Bu oturum |
| 6 | 2026-12-21 | Kılavuza göre 1–6. haftaların eksik kontrolü | Geliştirici kılavuzdaki her haftanın istediklerinin projede olmasını istedi. AI kılavuzu depoyla hafta hafta karşılaştırdı ve eksikleri buldu: 1–4. haftaların rapor belgeleri yoktu; mağaza ekran görüntüleri 1.0'dan önceki sürümü gösteriyordu (yemek başına fiyat); simge, öne çıkan grafik, gelir modeli, 4 haftalık içerik takvimi, önem sıralı hata listesi ve ekran döndürme senaryosu eksikti; README'de problem tanımı yoktu; gizlilik politikası puan ve dil tercihini saymıyordu. `h1/`–`h4/` belgelerini ve `h5/rapor-5.md`'yi kılavuz şablonuyla yazdı; 8 ekran görüntüsünü emülatörde yeniden çekti; döndürmeyi denedi (S15); Play'de iki rakip uygulama buldu ama mağaza sayfalarını okuyamadı (404) | Geçmiş haftaların asıl içerikleri (kâğıt tasarımı, fikir tablosu, o haftaların AI kullanımı, Play ekran görüntüleri) AI tarafından **doldurulmadı**; `[doldur]` olarak bırakıldı. AI'nin hatası: ekran otomasyonunda uygulama beklenenden farklı ekranda (Ayarlar) açıldı, dokunuşlardan biri sakin bildirimi eşiğini %40'tan %35'e kaydırdı; ekran ağacından fark edilip %40'a geri alındı | `3e3bd9b` |
| 6 | 2026-12-21 | Son kontrol: iki hata düzeltmesi (kod donmasından sonra) | Geliştirici projedeki eksiklerin titizlikle düzeltilmesini istedi. AI birim testlerini, lint'i ve release derlemesini temiz kurulumla çalıştırdı, lint uyarılarını tek tek inceledi ve emülatörün saatini cumartesiye alıp ekranları gezdi. İki hata buldu: (1) Haftalık Menü hafta sonu geçen haftayı gösteriyordu, Bugün ekranı ise sıradaki pazartesiyi; (2) bildirim izni uyarısındaki "Ayarları aç" Android 7'de var olmayan bir ekranı açmaya çalışıyordu (lint `InlinedApi`). Önce başarısız olan testleri yazdı (`MenuRepositoryTest.onTheWeekendTheWeeklyMenuIsNextWeek`: `expected:<…Hafta Sonu Provası…> but was:<…Mercimek Çorbası…>`; `menuWeekIsTheWeekOfTheNextServiceDay` ve `NotificationSettingsTest` fonksiyon yokken derlenmedi), sonra `Campus.menuWeekStart` ve API düzeyine göre ayar ekranı ekledi | (1), 1. ve 2. AI hatasıyla aynı kökten: AI hata 6. 38 birim + 25 cihaz testi geçti, lint 0 hata; emülatörde cumartesi "28 Aralık – 1 Ocak" ve Android 16'da "Ayarları aç" → Yemekhane bildirim ayarları gözlendi. Android 7 yolu gerçek cihazda **denenmedi** (emülatörde API 24 imajı yok) | `fad43e8` |
| 6 | 2026-12-25 | Rapor 6 (PDF) ve Play kapalı test durumu | Geliştirici Rapor 6'nın PDF'ini ve `[doldur]` alanlarının projeye uygun doldurulmasını istedi. AI depodan doğrulanan bölümleri doldurdu; yalnızca geliştiricinin bilebileceği üç konuyu sordu (Play durumu, Git'in geç açılma nedeni, AI'nin en çok yardım ettiği yer). "Yeniden yapsaydım", gelecek plan ve hocadan beklenti bölümlerini günlükteki gerçeklerden taslak olarak yazdı. Geliştiricinin gönderdiği Play Console görüntüsünden adres çubuğunu ve kişisel öğeleri kırpıp rapora ekledi; PDF'i headless Edge ile üretti (2 sayfa) | Geliştirici cevapları verdi ve taslağı onayladı. AI ilk taslakta Play durumunu "incelemede" yazmıştı (geliştiricinin seçtiği seçenek); ekran görüntüsü sürümün 22.12'den beri yayında olduğunu gösterince düzeltildi. Öğrenci numarası yalnızca PDF'te, depoda yok | `6a168d8`, [kanit/play-kapali-test-1.0.png](../h6/kanit/play-kapali-test-1.0.png) |
| 6 | 2026-12-27 | Hocanın üç güvenlik notu (sürüm 1.1) | Geliştirici hocanın yetkilendirme, bakiye ve veri gizliliği notlarının projeye eklenmesini istedi. AI sunucu seçeneklerini ve bakiye yükleme akışını karşılaştırıp iki soru sordu. Sonra sunucu kurallarını (`firebase/firestore.rules`), hesap açan yönetici betiğini, uygulamanın giriş/talep/onay/eşitleme kodunu ve şifreli Room'u (SQLCipher + Android Keystore) yazdı; uygulamadaki sabit deneme parolalarını kaldırdı. Emülatörde yanlış parola, 200 ₺ talep, yetkili onayı, internetsiz kayıt ve 0.4-beta'dan güncelleme denendi | Geliştirici Firebase'i ve "talep + yetkili onayı" akışını seçti. 40 birim, 58 cihaz ve 22 sunucu kuralı testi geçti, lint 0 hata. Testler bilgisayardaki emülatörde çalıştı. Aynı gün gerçek proje kuruldu: Google girişini, şartların onayını, yönetici anahtarını ve hesap parolalarını geliştirici yaptı; veritabanı ve kuralları AI komutla yükledi. Geliştirici talep ve onayı gerçek hesaplarla release sürümünde denedi (120 → 320 ₺). AI'nin üç hatası aşağıda (7, 8, 9) | Bu commit, [h6/guvenlik.md](../h6/guvenlik.md) |
| 6 | 2026-12-27 | 1.1'in Play kapalı testine gönderilmesi | Geliştirici kalan yayın adımlarının tamamlanmasını istedi. AI Google parolasını almadı; Play Console adımlarını geliştiricinin gönderdiği ekran görüntülerine bakarak tek tek anlattı, Veri güvenliği cevaplarını ve İngilizce mağaza metnini hazırladı. Göndermeden önceki kontrolde İngilizce sayfanın kısa açıklamasının Türkçe ve "demosu" diyen eski metin olduğu görüldü | Geliştirici formları doldurdu, AAB'yi yükledi, iki dildeki kısa açıklamayı düzeltti ve 7 değişikliği incelemeye gönderdi. Onay bekleniyor | Bu commit, [magaza-kaydi.md](magaza-kaydi.md#yayın-kanalları) |

## AI hataları

AI'nin yanlış ya da eksik çıktısının fark edilip düzeltildiği durumlar. Her biri bir dosya ve fonksiyona, bir commit'e ve mümkünse önce başarısız olan bir teste bağlıdır.

| # | Nerede | AI'nin hatası | Neden sorun | Nasıl fark edildi | Düzeltme | Commit |
|---|---|---|---|---|---|---|
| 1 | `TodayWidgetProvider.buildViews` | Hafta sonu sorununu yalnızca `HomeFragment`'ta çözdü; aynı tarihi kullanan widget'ı kontrol etmedi | Cumartesi widget "Bugün hizmet yok" yazıp menüyü ve yoğunluğu gizledi; kişisel kısıt (tek bakışta menü ve yoğunluk) hafta sonu karşılanmıyordu | Geliştirici: "ortam yoğunluğu gözükmüyor" | Widget sıradaki iş gününün menüsünü, açılış saatini ve en sakin dilimi gösterir | `a6457f2` |
| 2 | `MenuManagementFragment.selectedDate` | Aynı eksik: ekran tarihi `Campus.today()` ile açıyordu | Hafta sonu bütün alanlar boş ve kilitliydi; uyarı sayfanın altında kaldığı için yetkili nedenini göremiyordu | Geliştirici: "menü yönetiminde hiçbir düzeltme yapamıyorum" | Varsayılan tarih sıradaki iş günü | `d4b2237` |
| 3 | Test süreci (`connectedDebugAndroidTest`) | Fiyat değişikliğini doğrulamak için bu komutu çalıştırıp "hepsi geçti" dedi; komutun bitince uygulamayı kaldırdığını hesaba katmadı | Ana ekrandaki widget silindi; geliştirici uygulamanın bozulduğunu düşündü | Geliştirici: "simge kayboldu" | Cihaz testleri `installDebugAndroidTest` + `adb shell am instrument` ile çalıştırılır; README'ye yazıldı | `a6457f2` (README: bu commit) |
| 4 | `AccountFragment.renderSession` | Önceki "kısıtlar tamam mı" incelemelerinde öğrenci girişinin işlevsiz olduğunu bulmadı | Giriş yalnızca bir yazıyı değiştiriyordu; bakiye ve işlemler girişsiz de görünüyordu | Geliştirici: "öğrenci girişinin bir farkı var mı?" | Bakiye ve işlemler yalnızca öğrenciye, Menü Yönetimi yalnızca yetkiliye | `787a178` |
| 5 | Ayarlar → Dil düğmeleri | İlk etiketi "Telefonun dili" yaptı | Üç düğme yan yana sığmadı, metin kesildi | Emülatör ekran görüntüsü | Etiket "Sistem" yapıldı | `14e777a` |
| 6 | `MenuRepository.getWeeklyMenu`, `WeeklyMenuFragment` | 1. ve 2. hatadan sonra bile hafta sonu düzeltmesini haftalık menüye uygulamadı: hafta `today.with(MONDAY)` ile hesaplanıyordu | Cumartesi Bugün ekranı "Sıradaki menü · 28 Aralık" derken Haftalık Menü "21–25 Aralık"ı gösteriyordu; yetkilinin pazartesi için yaptığı değişiklik haftalıkta görünmüyordu | AI'nin son kontrolünde emülatör saati cumartesiye alınınca | Hafta, sıradaki iş gününün haftası (`Campus.menuWeekStart`) | `fad43e8` |
| 7 | `EncryptedDatabase` (düz dosyadan şifreli dosyaya geçiş) | Düz veritabanını SQLCipher ile açarken `CREATE_IF_NECESSARY` bayrağını vermedi; `ATTACH` bu bayrağı devraldığı için yeni dosya oluşturulamıyordu | Eski sürümden güncelleyen herkeste ilk açılışta "unable to open database" hatası çıkardı; eski veri bozulmuyordu ama uygulama veritabanını açamıyordu | Önce `DatabaseEncryptionTest` | Bayrak eklendi; 0.4-beta'dan güncelleme emülatörde yeniden denendi | Bu commit |
| 8 | `firestore.rules`, `isMeal` | Her yemeğin her alanını ayrı ifadeyle denetledi | Firestore istek başına 1000 ifadeye izin verir; 10 yemekli geçerli bir menü reddediliyordu | Kural testi (10 yemeklik menü) | Alanlar düzenli ifadelerle daha az adımda denetlenir, alerjenler virgüllü metin olarak tutulur | Bu commit |
| 9 | `AccountRepository.refresh` ve `signOut` | Çıkış sırasında süren bir yenilemeyi hesaba katmadı | Geç gelen sunucu cevabı, çıkış yapılmış hesabın bakiyesini telefona geri yazabilirdi | AI'nin kendi kodunu gözden geçirmesi | İki işlem aynı kilidi kullanır; cevap yalnızca aynı hesap hâlâ açıksa yazılır (`aLateAnswerDoesNotBringBackASignedOutAccount`) | Bu commit |

### 1 · Widget (önce → sonra)

```kotlin
// önce: her zaman bugünün tarihi
val dayName = today.dayOfWeek.getDisplayName(TextStyle.FULL, context.uiLocale)
renderMenu(context, views, repository.getDayMenu(today), prices)
ServiceStatus.NoService -> renderOccupancyMessage(context, views, R.string.occupancy_no_service)

// sonra: hafta sonu sıradaki iş günü
val menuDate = Campus.nextServiceDay(today)
renderMenu(context, views, repository.getDayMenu(menuDate), prices)
ServiceStatus.NoService -> renderOccupancyMessage(
    context, views, context.getString(R.string.occupancy_opens_on, dayName), percents
)
```

Test: `TodayWidgetProviderTest.weekendShowsTheNextWeekdaysMenuAndWhenItOpens` önce `expected:<[SIRADAKİ]> but was:<[BUGÜN]>` ile başarısız oldu, düzeltmeden sonra geçti.

### 2 · Menü Yönetimi (önce → sonra)

```kotlin
// önce
private var selectedDate = Campus.today()
// sonra
private var selectedDate = Campus.nextServiceDay(Campus.today())
```

Ders: bir varsayımı (burada "bugün = menü günü") değiştirirken onu kullanan bütün yerler aranmalı. 1 ve 2 aynı kökten geliyor; `grep "Campus.today()"` ilk düzeltmede bu iki yeri de gösterirdi.

### 6 · Haftalık menü (önce → sonra)

```kotlin
// önce: cumartesi geçen haftanın pazartesisi
val monday = today.with(DayOfWeek.MONDAY)
// sonra: sıradaki iş gününün haftası (Bugün ekranı ve widget ile aynı kural)
val monday = Campus.menuWeekStart(today) // = nextServiceDay(today).with(MONDAY)
```

Test: `MenuRepositoryTest.onTheWeekendTheWeeklyMenuIsNextWeek` önce `expected:<Meal(name=Hafta Sonu Provası…)> but was:<Meal(name=Mercimek Çorbası…)>` ile başarısız oldu, düzeltmeden sonra geçti. Ders yine aynı: 2. hatadan sonra yalnızca `Campus.today()` değil, haftayı hesaplayan `with(DayOfWeek.MONDAY)` da aranmalıydı.

### 4 · Öğrenci girişi (önce → sonra)

```kotlin
// önce: rol yalnızca düğmeleri ve bir yazıyı değiştiriyordu, bakiye kartı her zaman görünüyordu
binding.studentLogin.isVisible = role == null
binding.menuManagement.isVisible = role == DemoRole.STAFF

// sonra: kimin neyi gördüğü test edilen tek bir fonksiyonda
val sections = accountSections(role)
binding.walletCard.isVisible = sections.wallet
binding.transactionsRecyclerView.isVisible = sections.wallet
```

Test: `AccountSectionsTest` fonksiyon yokken derlenmedi (`Unresolved reference 'accountSections'`), sonra üç rol için geçti.

## Doğrulama ilkeleri

- AI'nin yazdığı kod, birim testleri (`gradlew.bat testDebugUnitTest`), cihaz testleri (`gradlew.bat connectedDebugAndroidTest`) ve lint (`gradlew.bat lintDebug`, 0 hata) geçmeden kabul edilmez.
- Arayüz değişiklikleri emülatörde ekran görüntüsüyle kontrol edilir.
- Mağaza metnindeki her iddia uygulamanın kodundan (manifest izinleri, `strings.xml`) doğrulanır.
- Commit mesajlarını ve depoya neyin gönderileceğini geliştirici belirler.

## AI'nin yapamadıkları

- Gerçek bir telefonda test: senaryolar [test-senaryolari.md](test-senaryolari.md) içinde; sonuçları geliştirici girer.
- Testçi geri bildirimi: yanıtlar gerçek testçilerden gelir ([testci-geri-bildirimi.md](testci-geri-bildirimi.md)).
- Play Console işlemleri (yükleme, formlar, testçi listesi): geliştirici yapar.
