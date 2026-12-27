# Test senaryoları (emülatör + gerçek cihaz)

Bu belge, uygulamanın elle tekrarlanabilir 17 test senaryosunu ve sonuçlarını tutar. Her senaryo hem emülatörde hem **en az bir gerçek Android cihazda** çalıştırılır. Sonuç hücrelerine `✅ Geçti`, `❌ Kaldı (bulgu no.)` veya `— Uygulanamaz (neden)` yazılır; bulgular en alttaki tabloya eklenir.

## Test cihazları

| Cihaz | Model | Android sürümü (API) | Tarih | Test eden |
|---|---|---|---|---|
| Emülatör | Pixel_7 (AVD, Google APIs x86_64) | Android 17 (API 37) | 18.12.2026 (S1–S6 için emülatör saati Perşembe 17.12.2026 10:20'ye çekildi, saat dilimi İstanbul); 19.12.2026 yoğunluk dilimleri için S1, S8, S9 yeniden (saat Pazartesi 14.12.2026'ya çekildi) | Claude Code ile adb otomasyonu; ekran metinleri ve görüntüler kontrol edildi |
| Gerçek cihaz 1 | [doldur] | [doldur] | [doldur] | [doldur] |
| Gerçek cihaz 2 (isteğe bağlı) | [doldur] | [doldur] | [doldur] | [doldur] |

Gerçek cihaza kurulum: telefonda **Geliştirici seçenekleri → USB hata ayıklama** açılır, telefon USB ile bağlanır ve proje kökünde `gradlew.bat installDebug` çalıştırılır. Ya da Play Console kapalı test bağlantısından yüklenir (bu durumda kurulum yolu da not edilir).

## Sonuç özeti

| No | Senaryo | Öncelik | Emülatör | Gerçek cihaz |
|---|---|---|---|---|
| S1 | Çevrimdışı ilk açılış ve Bugün ekranı | Yüksek | ✅ Geçti (yoğunluk kartı 19.12'de dilim sürümüyle yeniden kontrol edildi) | [doldur] |
| S2 | Haftalık menü ve bugünün vurgulanması | Orta | ✅ Geçti | [doldur] |
| S3 | Favori ekleme/çıkarma, geri alma, sekme rozeti; yemek puanlama | Orta | ✅ Geçti (puanlama 19.12'de eklendi ve denendi) | [doldur] |
| S4 | Alerjen tercihi ve uyarılar | Yüksek | ✅ Geçti | [doldur] |
| S5 | Bildirim izni (Android 13+) verme ve reddetme | Yüksek | ✅ Geçti | [doldur] |
| S6 | Günün menüsü bildirimi ayarlı saatte gelir | Yüksek | ✅ Geçti (1 dk 46 sn gecikme) | [doldur] |
| S7 | Yeniden başlatma sonrası bildirim alarmı sürer | Yüksek | ◐ Kısmen: alarm açılışta yeniden kuruldu, bildirimin gelişi beklenmedi | [doldur] |
| S8 | Yetkili girişi ile menü, alerjen ve yoğunluk tahmini düzenleme | Yüksek | ✅ Geçti | [doldur] |
| S9 | Tahmini doluluğu eşiğin altına inen dilimin başında "sakinleşiyor" bildirimi | Orta | ✅ Geçti (19.12, saat ileri alınarak) | [doldur] |
| S10 | Favori yemek menüye eklenince bildirim | Orta | ✅ Geçti | [doldur] |
| S11 | Ana ekran widget'ı ve dokununca uygulamanın açılması | Orta | ✅ Geçti (18.12, sayaç sürümü; 21.12 dilim sürümü elle: Pazartesi 12:10'da "Yoğun · %90 · 12:00–12:20", [8-widget.png](../ekran-goruntuleri/8-widget.png)) | [doldur] |
| S12 | Karanlık tema (uygulama + widget) | Düşük | ✅ Geçti | [doldur] |
| S13 | Büyük yazı tipi ve TalkBack | Düşük | ◐ Kısmen: büyük yazı geçti (B2), TalkBack sesli denenmedi | [doldur] |
| S14 | Uygulama dili (Sistem / Türkçe / English) | Orta | ✅ Geçti (19.12; widget ve bildirimin İngilizcesi cihaz testiyle) | [doldur] |
| S15 | Ekran döndürme: Menü Yönetimi'nde kaydedilmemiş değişiklik korunur | Orta | ✅ Geçti (21.12, [kanıt](../h4/kanit/dondurme-menu-yonetimi.png)) | [doldur] |
| S16 | Bakiye yükleme talebi ve yetkili onayı (1.1) | Yüksek | ✅ Geçti (27.12, bilgisayardaki Firebase emülatörüyle) | [doldur] |
| S17 | İnternetsiz kullanım ve eski sürümden güncelleme (1.1) | Yüksek | ✅ Geçti (27.12, bilgisayardaki Firebase emülatörüyle) | [doldur] |

## Emülatör gözlemleri (18.12.2026)

Uygulama kaldırılıp yeniden kuruldu (temiz kurulum). Testler adb ile sürüldü; her adımda ekrandaki metinler okundu, gerekli yerlerde ekran görüntüsü alındı. adb Türkçe karakter yazamadığı için düzenlenen yemek adları ASCII yazıldı ("Yayla Corbasi").

| No | Gözlenen |
|---|---|
| S1 | Uçak modunda Perşembe menüsü: 4 yemek, kalori ve ücretler; toplam 710 kcal, 23,00 ₺ / 41,00 ₺ (elle toplanarak doğrulandı); yoğunluk %66 "Orta"; hata mesajı yok |
| S2 | "14 Aralık – 18 Aralık", Pazartesi–Cuma; Perşembe kartı çerçeveli ve "Bugün" rozetli |
| S3 | Kalp → sekmede rozet 1, haftalıkta "Bu hafta menüde 1 favori yemeğin var", Favoriler'de "Bu hafta menüde: Perşembe"; çıkarınca "… favorilerden çıkarıldı" + Geri al ile geri geldi; uygulama kapatılıp açılınca korundu |
| S4 | Süt seçilince uyarı kartı "Seçtiğin alerjenleri içeren yemek var: Yayla Corbasi (Süt)", etiket "Süt içerir"; diğer yemeklerde "Alerjen bilgisi mevcut değil · Seçtiğin alerjenler kontrol edilemedi" |
| S5 | Anahtar açılınca sistem izin penceresi; "Don't allow" → anahtar kapalı kaldı, "Bildirim izni verilmedi…" + "Ayarları aç"; izin verilince anahtar açık kaldı |
| S6 | 10:30'a kurulan alarm sistemde görüldü; uygulama arka planda ve ekran kapalıyken "Bugünün menüsü hazır" 10:31:46'da geldi, uzun metinde "Alerjen uyarısı: Yayla Corbasi (Süt)"; dokununca Bugün açıldı; sonraki alarm ertesi güne kuruldu |
| S7 | Yeniden başlatmada emülatör saati gerçek saate (Cuma 23:13) döndü; uygulama açılmadan alarm yeniden kuruldu ve hafta sonunu atlayarak Pazartesi 21.12 10:30'a ayarlandı. Bildirimin gelişi beklenmedi |
| S8 | Yanlış şifrede "Numara veya şifre yanlış."; 1001/4321 ile giriş; çorba adı ve kalorisi (100 → 150) değiştirildi, Süt işaretlendi, "Menü bu cihazda kaydedildi."; Bugün ekranında yeni ad, 150 kcal, toplam 760 kcal ve "Süt" etiketi; Cumartesi seçilince alanlar kilitlendi, "Menü düzenlemek için bir hafta içi günü seçin." |
| S9 | Yeni günde sayaç 0/100; 45 giriş → bildirim yok; çıkışlarla %40'a kadar bildirim yok, %39'da tek "Yemekhane şu an sakin" (Doluluk %39), %38–37'de tekrar gelmedi; sıfırda "Çıkış kaydedilemedi. Sayaç zaten boş." |
| S10 | "Makarna" favorilendi; Cuma tatlısının adı "Makarna" yapılınca "Favori yemeğin menüde – Makarna, Cuma, 18 Aralık menüsüne eklendi."; dokununca Favoriler açıldı ("Bu hafta menüde: Çarşamba, Cuma") |
| S11 | Widget seçicide "Yemekhane – Bugünün Menüsü 4 × 2"; ana ekranda gün, 4 yemek, 820 kcal, 23,00 ₺ / 41,00 ₺, yeşil "Sakin · %0" ve saat; dokununca Bugün açıldı. 15 dakika beklenmediği için "Eski" etiketi gözlenmedi (cihaz testiyle kapsanıyor) |
| S12 | Karanlık modda uygulama ve widget koyu renklere geçti, "Sakin" yeşili korundu |
| S13 | Yazı ölçeği 2,0'da widget'ta başlık gizlendi, yemekler tek satıra indi, tüm değerler sığdı; uygulamada metinler üst üste binmedi (B2). TalkBack sesli denenmedi; ekran okuyucu etiketleri arayüz ağacından kontrol edildi: kalp "Favorilere ekle: …", yoğunluk kartı "Orta yoğunluk · %66", widget günün tam özetini veriyor |

## Emülatör gözlemleri (19.12.2026, 20 dakikalık dilim sürümü)

Hocanın isteğiyle yoğunluk, giriş/çıkış sayacı yerine 11:00–14:00 arasındaki 20 dakikalık dilimlerin tahmini yüzdesiyle gösteriliyor. Değişen senaryolar emülatör saati Pazartesi 14.12.2026'ya çekilerek yeniden denendi.

| No | Gözlenen |
|---|---|
| S1 | 12:05'te yoğunluk kartı "Yoğun", halkada %90, "12:00–12:20 · tahmini", "En sakin: 13:40–14:00 (%20)"; 9 çubuklu grafikte 12:00 çubuğu koyu kırmızı ve üstünde %90. 10:30'da halka boş, "11:00'de açılıyor". Kartın ekran okuyucu metni 9 dilimin tamamını sayıyor. Tavuk Sote favorilenince kartta "Favorin Tavuk Sote bugün menüde. Kalabalık olmadan yemek için 13:40–14:00 arasına git." çıktı. Paylaş düğmesi sistem paylaşım penceresini açtı; önizlemede 4 yemek ve kalorileri, "Toplam 740 kcal · Öğrenci 21,00 ₺ · Personel 39,00 ₺" ve "En sakin saat: 13:40–14:00 (tahmini %20)" göründü |
| S3 | Tavuk Sote satırında "Puan ver" → "Tavuk Sote nasıldı?" penceresi, 5 yıldız seçilip Kaydet → satırda "★ 5/5" (ekran okuyucu: "Tavuk Sote için puanın 5 üzerinden 5. Değiştirmek için dokun."); Haftalık Menü'de "Bu hafta sevdiklerin: Tavuk Sote ★5 (Pazartesi)" |
| S8 | Yoğunluk tahminleri bölümünde 9 dilim varsayılan değerlerle (25, 40, 65, 90, 95, 80, 60, 40, 20) geldi. 13:40–14:00'e 150 yazılınca alanda "0–100" hatası ve "Her dilim için 0 ile 100 arasında bir sayı girin." çıktı, kayıt yapılmadı. 30 yazılınca "Tahminler bu cihazda kaydedildi."; Bugün kartında en sakin dilim "11:00–11:20 (%25)" oldu |
| S9 | Eşik %40, saat 10:55: alarm 11:00'e 10 dakikalık pencereyle kuruldu. Saat 11:09:50'ye alınınca "Yemekhane sakinleşiyor · 11:00–11:20 arası tahmini doluluk %25. Yemek için uygun bir zaman." geldi; sonraki alarm 13:40'a kuruldu |
| S14 | Cihaz dili İngilizce. "Sistem" seçiliyken uygulama İngilizce açıldı ("Saturday", "19 DECEMBER 2026", "CAFETERIA OCCUPANCY", "Quietest: 13:40–14:00 (20%)"). Ayarlar → Dil → Türkçe: ekran hemen Türkçeye döndü ("DİL", "BİLDİRİMLER", "Eşik: %40"). English seçilip uygulama yeniden kurulunca seçim korundu. Pazartesi 12:05'te Bugün ve Haftalık'ta "Monday", "21 December", "Student 3.00 ₺ · Staff 6.00 ₺", "Today" rozeti, "Total · 740 kcal · Student: 21.00 ₺ / Staff: 39.00 ₺"; yemek adları ve kategoriler Türkçe ("Mercimek Çorbası", "ÇORBA"). Hesabım'da "Balance Top-up", "Lunch", "14 Nov 2026", "187.50 ₺". İlk denemede "Telefonun dili" düğmesi dar ekranda "Telefon…" diye kesildi; etiket "Sistem" yapıldı |
| S1 (hafta sonu) | Cumartesi 19.12'de Bugün ekranı "Sıradaki menü · 21 Aralık Pazartesi" başlığıyla 4 yemeği, 740 kcal toplamı ve paylaş düğmesini gösterdi; yoğunluk kartında "Pazartesi 11:00'de açılıyor" ve "En sakin: 13:40–14:00 (%20)". İngilizcede "Next menu · Monday, 21 December", "Opens Monday at 11:00". Önceden hafta sonu yalnızca "Bugün için menü bulunamadı" yazıyordu |
| S1 (ücret ve bakiye) | Yemek satırlarında ayrı fiyat yok; Bugün'de "740 kcal · 40,00 ₺ · 80,00 ₺", Haftalık'ta "Toplam · 740 kcal · Öğrenci: 40,00 ₺ / Personel: 80,00 ₺". Hesabım'da bakiye 120,00 ₺, örnek geçmişte +100/+200 ₺ yükleme ve -40 ₺ öğünler; Bakiye Yükle → "200,00 ₺" seçilince bakiye 320,00 ₺ oldu, yükleme listenin başına eklendi |
| S8 (menü ücreti) | Menü Yönetimi'nde yeni "Menü ücreti" bölümü 40 / 80 ile geldi; personel ücretine 0 yazılınca "İki ücret için de sıfırdan büyük bir tutar girin (ör. 40 ya da 42,50)." çıktı, kayıt yapılmadı; 80 yazılınca "Menü ücreti bu cihazda kaydedildi." |
| S11 (hafta sonu) | Cihaz testlerinden sonra uygulama kaldırıldığı için widget ana ekrandan silinmişti; Widget'lar → Yemekhane → Bugünün Menüsü ile yeniden eklendi. Cumartesi 19.12'de önce "Bugün yemekhane hizmet vermiyor." / "Bugün hizmet yok" yazıyor, menü ve yoğunluk görünmüyordu. Düzeltmeden sonra "SIRADAKİ Pazartesi 21 Aralık", 4 yemek, 740 kcal · 40,00 ₺ · 80,00 ₺, "Pazartesi 11:00'de açılıyor" ve "En sakin 13:40–14:00" göründü |
| S8 (hafta sonu) | Cumartesi 19.12'de Menü Yönetimi "Tarih: 19 Aralık 2026" ile açıldı, alanlar boş ve kilitliydi; yetkili hiçbir şey değiştiremiyordu. Düzeltmeden sonra "Tarih: 21 Aralık 2026" (pazartesi) ile açıldı; Mercimek Çorbası 120 → 125 kcal kaydedildi ("Menü bu cihazda kaydedildi."), ekran yeniden açılınca 125 göründü, sonra 120'ye geri alındı |
| S1 (öğrenci girişi) | Çıkış yapılınca Hesabım'da yalnızca "Bakiyen ve harcamaların" kartı, Öğrenci Girişi ve Yetkili Girişi kaldı; bakiye ve işlemler görünmedi. 2026001 / 1234 ile girişten sonra "Öğrenci No: 2026001", 120,00 ₺, Bakiye Yükle ve Son İşlemler göründü. Yetkili (1001 / 4321) oturumunda Menü Yönetimi en üstte, bakiye kartı yok |

## Senaryo ayrıntıları

### S1 · Çevrimdışı ilk açılış ve Bugün ekranı
- **Ön koşul:** Uygulama yeni kurulmuş; telefon uçak modunda.
- **Adımlar:** Uygulamayı aç. Hafta içi bir gün olduğundan emin ol.
- **Beklenen:** Bugün ekranında tarih ve gün, kategori adlarıyla 4 yemek (kategoriler güne göre değişir: ör. pazartesi içecek, salı-çarşamba iki yan yemek, perşembe-cuma tatlı), her yemekte kalori, altta toplam kalori ve menü ücreti (öğrenci 40,00 ₺ / personel 80,00 ₺) görünür; yemeklerin ayrı fiyatı yoktur. Yoğunluk kartı o anki 20 dakikalık dilimin tahmini yüzdesini ve düzeyini (Sakin / Orta yoğunluk / Yoğun), günün en sakin dilimini ve 9 çubuklu grafiği gösterir; 11:00'den önce "11:00'de açılıyor", 14:00'ten sonra "Bugünkü servis bitti", hafta sonu "Pazartesi 11:00'de açılıyor" yazar. İnternet olmadığı hâlde hiçbir hata mesajı çıkmaz. Favori bir yemek bugün menüdeyse kartta "Favorin … bugün menüde. Kalabalık olmadan yemek için … arasına git." önerisi çıkar. Başlıktaki paylaş düğmesi günün menüsünü metin olarak paylaşma penceresini açar. Hafta sonu açılırsa "Sıradaki menü · … Pazartesi" başlığıyla pazartesinin menüsü görünür. Hesabım'da giriş yapılmadan bakiye görünmez, "Bakiyen ve harcamaların" kartında Öğrenci Girişi düğmesi çıkar; `2026001` / `1234` ile girişten sonra kartta "Öğrenci No: 2026001", bakiye 120,00 ₺ ve son işlemler görünür, öğünler -40,00 ₺; yetkili girişinde bakiye ve işlemler gizlidir; Bakiye Yükle → 200 ₺ seçilince bakiye 320,00 ₺ olur ve işlem listenin başına eklenir.

### S2 · Haftalık menü
- **Adımlar:** Alt menüden **Haftalık Menü**'ye geç.
- **Beklenen:** Pazartesi–Cuma 5 gün listelenir, bu haftanın tarih aralığı yazar, bugün vurgulanır. Favori varsa "Bu hafta menüde N favori yemeğin var" özeti görünür.

### S3 · Favoriler
- **Adımlar:** Bugün ekranında bir yemeğin kalp simgesine dokun → **Favoriler** sekmesine geç → yemeği listeden çıkar → çıkan uyarıda **Geri al**'a dokun. Uygulamayı kapatıp yeniden aç. Sonra bir yemeğin **Puan ver** düğmesine dokunup 5 yıldız ver, **Haftalık Menü**'ye geç; aynı yemeğe yeniden dokunup **Puanı kaldır**'ı dene.
- **Beklenen:** Favoriler sekmesinde rozet sayısı artar. Liste, yemeğin bu hafta hangi günlerde menüde olduğunu gösterir. Geri al yemeği geri getirir. Uygulama yeniden açıldığında favoriler korunur. Puan verilen satırda "★ 5/5" yazar; Haftalık Menü'de "Bu hafta sevdiklerin: … ★5 (gün)" satırı çıkar (yalnız 4+ puanlar, en fazla 3 yemek). Puan kaldırılınca satırda yeniden "Puan ver" yazar.

### S4 · Alerjen tercihi ve uyarılar
- **Adımlar:** **Ayarlar → Alerjen tercihlerim**'den örneğin "Süt"ü seç. Bugün ekranına dön. (Alerjen bilgisi girilmiş bir yemek yoksa önce S8'i uygula.)
- **Beklenen:** Alerjen bilgisi girilmemiş yemeklerde "Alerjen bilgisi mevcut değil · Seçtiğin alerjenler kontrol edilemedi" yazar. Süt içerdiği girilen yemekte uyarı kartı ve "Süt içerir" etiketi görünür. Uygulama alerjeni hiçbir zaman tahmin etmez.

### S5 · Bildirim izni (Android 13 ve üstü)
- **Ön koşul:** Uygulamanın bildirim izni henüz sorulmamış (yeni kurulum).
- **Adımlar:** **Ayarlar → Bildirimler → Günün menüsü** anahtarını aç → izin penceresinde önce **İzin verme**'yi seç. Sonra sistem ayarlarından izni ver ve anahtarı tekrar aç.
- **Beklenen:** Anahtar açılırken sistem izin penceresi çıkar. Reddedilince "Bildirim izni verilmedi…" mesajı ve **Ayarları aç** düğmesi görünür, anahtar açık kalmaz. İzin verildikten sonra anahtar açık kalır. Android 12 ve altında izin penceresi çıkmaz (bu durum not edilir).

### S6 · Günün menüsü bildirimi (AlarmManager)
- **Adımlar:** **Ayarlar → Bildirimler**'de saati şu andan 2 dakika sonraya ayarla. Saat **İstanbul saatine (UTC+3)** göre girilir: uygulama cihazın saat diliminden bağımsız olarak İstanbul saatini kullanır. Saat dilimi UTC olan bir emülatörde önce **Ayarlar → Sistem → Tarih ve saat**'ten saat dilimini İstanbul yap. Uygulamayı arka plana al ve ekranı kilitle.
- **Beklenen:** Hafta içi, ayarlanan saatte (pil tasarrufu nedeniyle birkaç dakika gecikmeyle) "Bugünün menüsü hazır" bildirimi gelir. Alerjen tercihiyle çakışan yemek varsa bildirimde alerjen uyarısı da yer alır. Bildirime dokununca Bugün ekranı açılır. Hafta sonu bildirim gelmez.
- **Gerçek cihaz notu:** Üreticinin pil tasarrufu (ör. Xiaomi, Samsung uygulama uyutma) alarmı geciktirebilir veya engelleyebilir. Gözlenen gecikme dakika olarak yazılır.

### S7 · Yeniden başlatma sonrası alarm
- **Adımlar:** S6'daki ayar açıkken telefonu yeniden başlat, uygulamayı **açmadan** bildirim saatini bekle (saati yeniden başlatmadan önce birkaç dakika sonraya kur).
- **Beklenen:** Uygulama açılmadan da bildirim gelir (alarm, açılışta çalışma izniyle yeniden kurulur).

### S8 · Yetkili girişi ile menü ve alerjen düzenleme
- **Ön koşul (1.1):** İnternet açık; yöneticinin açtığı bir yetkili hesabı var ([firebase/README.md](../firebase/README.md)).
- **Adımlar:** **Hesabım → Yetkili Girişi** → yetkili numarası ve parolası → **Menü Yönetimi**. Bugünün bir yemeğinin adını ve kalorisini değiştir, **Alerjen bilgisi doğrulandı**'yı açıp "Süt"ü işaretle, **Kaydet**. Hafta sonu bir gün seçmeyi dene. Aşağıdaki **Yoğunluk tahminleri** bölümünde bir dilime 150 yazıp **Tahminleri kaydet**'e dokun; sonra 0–100 arası bir değer yazıp yeniden kaydet. **Menü ücreti** bölümünde personel ücretine 0 yazıp **Ücreti kaydet**'e dokun; sonra 80 yazıp yeniden kaydet.
- **Beklenen:** "Menü kaydedildi ve yayımlandı." mesajı çıkar. İnternet kapalıysa kaydedilmez, "Sunucuya ulaşılamadı…" yazar. Bugün ekranında yeni ad, kalori, toplam kalori ve "Süt" etiketi görünür (Ayarlar'da Süt seçiliyse etiket "Süt içerir" olur, bkz. S4); ana ekrandaki widget da hemen güncellenir. Ekran hafta sonu da sıradaki iş günüyle (ör. cumartesi açılınca pazartesi) açılır ve alanlar düzenlenebilir; hafta sonu bir gün elle seçilince alanlar kilitlenir ve "Menü düzenlemek için bir hafta içi günü seçin." yazar. Yanlış şifrede "Numara veya şifre yanlış." görünür. 150 kaydedilmez, alanda "0–100" hatası çıkar; geçerli değerde "Tahminler kaydedildi." yazar, Bugün kartı ve widget yeni tahmini gösterir. Menü ücreti 40 / 80 ile gelir; 0 kaydedilmez ve "İki ücret için de sıfırdan büyük bir tutar girin" uyarısı çıkar; geçerli tutarda "Menü ücreti kaydedildi." yazar, Bugün, Haftalık ve widget yeni ücreti gösterir (personel ücreti 80 ₺ tahminidir [teyit et]). Değişiklikler 1.1'den itibaren sunucuya yazılır; başka bir telefonda uygulama açılınca ya da widget yenilenince görünür.

### S9 · "Yemekhane sakinleşince" bildirimi
- **Ön koşul:** Ayarlar'da bu bildirim açık, eşik %40; bildirim izni verilmiş; tahminler varsayılan (25, 40, 65, 90, 95, 80, 60, 40, 20).
- **Adımlar:** Hafta içi 11:00'den önce uygulamayı aç ve kapat. 11:00'i bekle (emülatörde saat ileri alınabilir). Sonra eşiği değiştir ya da Menü Yönetimi'nde tahminleri kaydet.
- **Beklenen:** Tahmini doluluğun eşiğin altına indiği dilimin başında (en fazla ~10 dakika gecikmeyle) tek bir "Yemekhane sakinleşiyor" bildirimi gelir: "11:00–11:20 arası tahmini doluluk %25. …". Eşiğin altında kalan art arda dilimler için yeni bildirim gelmez; bir sonraki bildirim, doluluk yeniden eşiğin altına inen dilime (varsayılanlarla 13:40) kurulur. Eşik ya da tahmin değişince alarm yeni değerlere göre yeniden kurulur. Hafta sonu bildirim gelmez.

### S10 · Favori yemek menüye eklenince bildirim
- **Ön koşul:** Bu bildirim açık, bildirim izni verilmiş; favorilerde en az bir yemek var.
- **Adımlar:** Menü Yönetimi'nde bugün ya da sonraki bir günün herhangi bir yemeğinin adını favori yemeğin adıyla değiştirip kaydet (Menü Yönetimi'nde silme yoktur; yemek, ad değiştirilerek eklenir).
- **Beklenen:** "Favori yemeğin menüde" bildirimi gelir ve yemeğin hangi güne eklendiğini yazar. Dokununca Favoriler sekmesi açılır. Geçmiş bir güne eklenirse bildirim gelmez.

### S11 · Ana ekran widget'ı
- **Adımlar:** Ana ekrana uzun bas → **Widget'lar → Yemekhane → Bugünün Menüsü**'nü ekle (4×2). Boyutunu değiştir. Widget'a dokun.
- **Beklenen:** Gün, yemekler, toplam kalori, ücretler, o anki dilimin renkli yoğunluk çubuğu ve dilim saati (ör. "12:00–12:20") görünür. Hizmet saatleri dışında "11:00'de açılıyor" ya da "Bugünkü servis bitti" ve sağda tahmini en sakin dilim ("En sakin 13:40–14:00") yazar. Hafta sonu "SIRADAKİ" etiketiyle pazartesinin menüsü, ücretleri ve "Pazartesi 11:00'de açılıyor" görünür. Widget her dilim sınırında (11:00, 11:20 … 14:00) kendini yeniler. Dokununca uygulama Bugün ekranında açılır.

### S12 · Karanlık tema
- **Adımlar:** Sistemde karanlık temayı aç; uygulamayı ve widget'ı kontrol et, sonra açık temaya dön.
- **Beklenen:** Uygulama ve widget karanlık renklere geçer; yazılar okunur, yoğunluk renkleri (yeşil/turuncu/kırmızı) doğru kalır.

### S13 · Büyük yazı tipi ve TalkBack
- **Adımlar:** **Ayarlar → Ekran → Yazı tipi boyutu**'nu en büyüğe al; uygulamayı ve widget'ı kontrol et. Sonra TalkBack'i açıp Bugün ekranında gezin.
- **Beklenen:** Metinler kesilmez veya üst üste binmez; widget'ta başlık gizlenir, yemekler tek satıra iner. TalkBack kalp düğmesini "Favorilere ekle: …" olarak, widget'ı menü ve yoğunluk özetiyle okur.

### S14 · Uygulama dili
- **Adımlar:** Ayarlar → Dil'de sırayla English, Türkçe ve Sistem'i seç; her seçimden sonra Bugün, Haftalık Menü, Hesabım ve widget'a bak. Uygulamayı kapatıp yeniden aç. İngilizce seçiliyken bir bildirim (ör. günün menüsü) gelsin.
- **Beklenen:** Seçim hemen uygulanır ve yeniden açılışta korunur. İngilizcede tarih ve gün adları İngilizce, ondalık ayırıcı nokta, yüzde "90%" biçiminde; Türkçede "3,00 ₺", "%90" ve "BİLDİRİMLER" gibi Türkçe büyük harf. Widget ve bildirim metinleri seçilen dilde. Yemek adları ve kategoriler iki dilde de Türkçe kalır. Sistem seçiliyken telefonun dili kullanılır (Türkçe ya da İngilizce değilse Türkçe).

### S15 · Ekran döndürme
- **Adımlar:** Yetkili girişiyle Menü Yönetimi'ni aç, bir yemeğin kalorisini **kaydetmeden** değiştir (ör. 120 → 135). Ekranı yataya, sonra yeniden dikeye döndür. Ardından Geri ile kaydetmeden çık ve Bugün ekranına bak. Bugün, Haftalık ve Favoriler'de de döndürmeyi dene.
- **Beklenen:** Döndürmede uygulama çökmez; tarih, seçili yemek ve yazılan 135 korunur (`onSaveInstanceState`). Kaydetmeden çıkınca menü değişmez (120). Diğer ekranlar veriyi Room'dan yeniden okuyup aynı içeriği gösterir.
- **Emülatör (21.12.2026):** 135 iki döndürmeden sonra korundu; logcat çökme kaydı boş; çıkıştan sonra Bugün'de 120 kcal.

### S16 · Bakiye yükleme talebi ve yetkili onayı (1.1)
- **Ön koşul:** Yöneticinin açtığı bir öğrenci ve bir yetkili hesabı; internet açık.
- **Adımlar:** Öğrenci girişinde önce yanlış parola dene, sonra doğru parolayla gir. **Bakiye Yükle → 200 ₺** seç. Çıkış yap, yetkiliyle gir, **Yükleme Talepleri**'nde talebi onayla. Yeniden öğrenciyle gir.
- **Beklenen:** Yanlış parolada "Numara veya şifre yanlış.". Talep açılınca bakiye **değişmez**, "yetkili onayı bekliyor" yazar ve ikinci talep açılamaz. Onaydan sonra bakiye tam 200 ₺ artar ve işlem listenin başında görünür.

### S17 · İnternetsiz kullanım ve eski sürümden güncelleme (1.1)
- **Adımlar:** (a) Eski sürümün üstüne 1.1'i kur ve aç. (b) İnterneti kapat; Bugün, Haftalık, Favoriler, Hesabım ve widget'a bak; yetkiliyle bir yemeği kaydetmeyi dene.
- **Beklenen:** (a) Uygulama çökmeden açılır, veritabanı dosyasında okunabilir metin kalmaz. (b) Menü ve widget son eşitlenen veriyi gösterir; Hesabım "Son bilinen bakiye"yi saatiyle yazar; kayıt "Sunucuya ulaşılamadı…" ile reddedilir ve yerel menü değişmez.

## Bulgular

| No | Senaryo | Cihaz | Bulgu | Öncelik | Düzeltme (commit) |
|---|---|---|---|---|---|
| B1 | S3, S8, Ayarlar | Emülatör (cihaz dili İngilizce) | Büyük harfe çevrilen başlıklarda Türkçe "i" yanlış: "BAKIYENIZ", "KALORI", "ÖĞRENCI", "1 FAVORI · 1 TANESI…", "ALERJEN TERCIHLERIM". Büyük harf dönüşümü cihaz diline göre yapılıyor (`textAllCaps`). Uygulama dili Türkçe yapılınca doğru görünüyor ("BAKİYENİZ", "KALORİ", "ÖĞRENCİ"); yani yalnızca telefon dili Türkçe olmayan kullanıcılarda görülüyor. Hatalı mağaza ekran görüntüleri (3–5) Türkçe dille yeniden çekildi; uygulamada düzeltildi: başlıklar artık cihaz dilinden bağımsız olarak tr-TR kuralıyla büyük harfe çevriliyor (`OverlineTextView`); İngilizce dilli emülatörde "BAKİYENİZ" görüldü, `TurkishTextTest` ile güvence altında | Düşük | ✅ Düzeltildi (ekran görüntüleri ve kod) |
| B2 | S13 | Emülatör | En büyük yazı tipinde fiyat satırı tutar ile "₺" arasından bölünüyor ("3,00 / ₺"); okunabilir, görünüm sorunu | Düşük | ✅ Düzeltildi: tutar ile "₺" arasında bölünmeyen boşluk (U+00A0); büyük yazıda tekrar denendi |

## Hata listesi (önem sırasına göre)

Senaryolarda, geliştiricinin kullanımında ve AI incelemelerinde bulunan bütün hatalar. Önem: **Yüksek** = özellik ya da kişisel kısıt çalışmıyor; **Orta** = yanlış ya da yanıltıcı bilgi; **Düşük** = görünüm. Kılavuz en az 3 düzeltme istiyor: 11 hata düzeltildi.

| Sıra | Hata | Önem | Nerede | Durum | Commit |
|---|---|---|---|---|---|
| 1 | Hafta sonu Bugün ekranı boş: menü ve yoğunluk yok | Yüksek | `HomeFragment` | ✅ Düzeltildi: sıradaki iş günü gösterilir | [`3b48358`](https://github.com/Erentalhaokan/YemekhaneApp/commit/3b48358) |
| 2 | Widget hafta sonu menü ve yoğunluğu gizliyor; kişisel kısıt karşılanmıyor | Yüksek | `TodayWidgetProvider.buildViews` | ✅ Düzeltildi | [`a6457f2`](https://github.com/Erentalhaokan/YemekhaneApp/commit/a6457f2) |
| 3 | Menü Yönetimi hafta sonu kilitli, yetkili hiçbir şeyi değiştiremiyor | Yüksek | `MenuManagementFragment.selectedDate` | ✅ Düzeltildi | [`d4b2237`](https://github.com/Erentalhaokan/YemekhaneApp/commit/d4b2237) |
| 4 | Öğrenci girişi işlevsiz: bakiye ve işlemler girişsiz de görünüyor | Orta | `AccountFragment.renderSession` | ✅ Düzeltildi | [`787a178`](https://github.com/Erentalhaokan/YemekhaneApp/commit/787a178) |
| 5 | Mağaza ekran görüntüleri eski sürümü gösteriyor (yemek başına 3,00 ₺, "11:30–14:00"); Play'de yanıltıcı olur | Orta | `ekran-goruntuleri/` | ✅ 1.0 ile yeniden çekildi (21.12) | 6. hafta belge commit'i |
| 6 | Haftalık Menü hafta sonu geçen haftayı gösteriyor; Bugün ve widget sıradaki pazartesiyi | Orta | `MenuRepository.getWeeklyMenu`, `WeeklyMenuFragment` | ✅ Düzeltildi: `Campus.menuWeekStart` | 6. hafta düzeltme commit'i |
| 7 | Android 7'de (API 24–25) "Ayarları aç" yalnızca API 26+'da olan ekranı açmaya çalışıyor; çökme riski | Orta | `SettingsFragment.showPermissionDenied` | ✅ Düzeltildi: API düzeyine göre ekran, çökme yakalanır (gerçek Android 7 cihazda denenmedi) | 6. hafta düzeltme commit'i |
| 8 | Ayarlar düğmesi hem Bugün'de hem Hesabım'da | Düşük | `fragment_account.xml` | ✅ Düzeltildi | [`fc4c491`](https://github.com/Erentalhaokan/YemekhaneApp/commit/fc4c491) |
| 9 | B1: Türkçe olmayan cihazda büyük harfli başlıklarda "I" | Düşük | `OverlineTextView` | ✅ Düzeltildi | [`56e20f9`](https://github.com/Erentalhaokan/YemekhaneApp/commit/56e20f9) |
| 10 | B2: büyük yazıda fiyat "₺" işaretinden bölünüyor | Düşük | fiyat biçimleri | ✅ Düzeltildi | [`56e20f9`](https://github.com/Erentalhaokan/YemekhaneApp/commit/56e20f9) |
| 11 | Dil düğmesinde "Telefonun dili" metni kesiliyor | Düşük | Ayarlar → Dil | ✅ Düzeltildi: "Sistem" | [`14e777a`](https://github.com/Erentalhaokan/YemekhaneApp/commit/14e777a) |
| 12 | S7: yeniden başlatmadan sonra bildirimin gelişi beklenmedi | — | `ReminderReceiver` | ⏳ Gerçek cihazda denenecek | — |
| 13 | S13: TalkBack sesli denenmedi | — | Erişilebilirlik | ⏳ Gerçek cihazda denenecek | — |

## Otomatik testlerle ilişki

Elle yapılan senaryoların bir kısmı otomatik testlerle de güvence altındadır:

| Komut | Sayı | Kapsam |
|---|---|---|
| `gradlew.bat testDebugUnitTest` | 40 birim testi (GitHub Actions her gönderimde de çalıştırır) | 9 dilim ve etiketleri, İstanbul saatine göre dilim sınırları, hafta sonu, düzey eşikleri, en sakin ve kalan en sakin dilim (S1, S11); bozuk ya da eksik tahminlerin varsayılana dönmesi (S8); widget'ın dilim sınırlarında ve gece yarısı yenilenmesi; "sakinleşiyor" bildiriminin yalnızca doluluğun eşiğin altına indiği dilimin başında gelmesi (S9); bildirim saati ve hafta sonu atlama (S6); alerjen eşleştirme (S4); favori günleri, puanların saklanması ve "bu hafta sevdiklerin" seçimi (S3); dil seçiminin okunması ve tarih/sayı biçiminin arayüz diline göre seçilmesi (S14); hafta sonu sıradaki iş günü ve haftalık menüde sıradaki hafta (S1, S2); Android sürümüne göre açılan bildirim ayarları ekranı (S6); menü ücretinin okunması, varsayılan 40/80 ₺ ve geçersiz tutarların reddi (S8); 100/200 ₺ yükleme ve -40 ₺ öğün geçmişi; Hesabım'da girişsiz, öğrenci ve yetkili için hangi bölümlerin göründüğü (S1, S8) |
| `gradlew.bat connectedDebugAndroidTest` | 58 cihaz testi (5'i Firebase emülatörü açıkken) | 1.1: şifreli veritabanı ve düz dosyadan geçiş, sunucu reddedince yerelde değişiklik olmaması, giriş/talep/onay akışı (S8, S16, S17). Önceki sürümden: Türkçe arayüzde başlıkların cihaz dilinden bağımsız Türkçe büyük harfle gösterilmesi ve fiyatlarda bölünmeyen boşluk (B1, B2); İngilizce arayüzde İngilizce metin ve büyük harf, ondalık nokta ve "90%" biçimi, Ayarlar'da dil seçeneklerinin kendi dilinde görünmesi ve widget'ın bütün metinlerinin İngilizce olması (S14); widget'ta menü ücreti ve yetkilinin değiştirdiği ücret (S8, S11); paylaşım metni (S1), yemek satırındaki puan düğmesi (S3), Room verisi, hafta sonu haftalık menünün sıradaki haftanın düzenlemesini göstermesi (S2), 1→2 ve 2→3 geçişleri (sayaç tablosunun kaldırılması), alerjenlerin kaydedilmesi (S8), tercihlerin ve tahminlerin kalıcılığı (S3, S4, S8); widget'ın o anki dilimi ve düzeyini göstermesi, hizmet saati dışı hâli ve en sakin dilim, hafta sonu sıradaki iş gününün menüsü, karanlık teması, büyük yazıda sığması ve dokununca uygulamayı açması (S11, S12 ve S13'ün widget kısmı). Uygulama ekranlarının karanlık teması ve TalkBack otomatik testle kapsanmaz; S12–S13'te elle kontrol edilir. |
| `gradlew.bat lintDebug` | — | 0 hata (GitHub Actions her gönderimde de çalıştırır) |

Bildirim izni, AlarmManager zamanlaması ve üretici pil tasarrufu gibi davranışlar emülatörde gerçeği tam yansıtmaz; bu yüzden S5–S7 ve S9–S10 gerçek cihazda mutlaka çalıştırılmalıdır.
