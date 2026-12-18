# Test senaryoları (emülatör + gerçek cihaz)

Bu belge, uygulamanın elle tekrarlanabilir 13 test senaryosunu ve sonuçlarını tutar. Her senaryo hem emülatörde hem **en az bir gerçek Android cihazda** çalıştırılır. Sonuç hücrelerine `✅ Geçti`, `❌ Kaldı (bulgu no.)` veya `— Uygulanamaz (neden)` yazılır; bulgular en alttaki tabloya eklenir.

## Test cihazları

| Cihaz | Model | Android sürümü (API) | Tarih | Test eden |
|---|---|---|---|---|
| Emülatör | Pixel_7 (AVD) | Android 17 (API 37) | [doldur] | [doldur] |
| Gerçek cihaz 1 | [doldur] | [doldur] | [doldur] | [doldur] |
| Gerçek cihaz 2 (isteğe bağlı) | [doldur] | [doldur] | [doldur] | [doldur] |

Gerçek cihaza kurulum: telefonda **Geliştirici seçenekleri → USB hata ayıklama** açılır, telefon USB ile bağlanır ve proje kökünde `gradlew.bat installDebug` çalıştırılır. Ya da Play Console kapalı test bağlantısından yüklenir (bu durumda kurulum yolu da not edilir).

## Sonuç özeti

| No | Senaryo | Öncelik | Emülatör | Gerçek cihaz |
|---|---|---|---|---|
| S1 | Çevrimdışı ilk açılış ve Bugün ekranı | Yüksek | [doldur] | [doldur] |
| S2 | Haftalık menü ve bugünün vurgulanması | Orta | [doldur] | [doldur] |
| S3 | Favori ekleme/çıkarma, geri alma, sekme rozeti | Orta | [doldur] | [doldur] |
| S4 | Alerjen tercihi ve uyarılar | Yüksek | [doldur] | [doldur] |
| S5 | Bildirim izni (Android 13+) verme ve reddetme | Yüksek | [doldur] | [doldur] |
| S6 | Günün menüsü bildirimi ayarlı saatte gelir | Yüksek | [doldur] | [doldur] |
| S7 | Yeniden başlatma sonrası bildirim alarmı sürer | Yüksek | [doldur] | [doldur] |
| S8 | Yetkili girişi ile menü ve alerjen düzenleme | Yüksek | [doldur] | [doldur] |
| S9 | Yoğunluk eşik altına inince "sakin" bildirimi | Orta | [doldur] | [doldur] |
| S10 | Favori yemek menüye eklenince bildirim | Orta | [doldur] | [doldur] |
| S11 | Ana ekran widget'ı ve dokununca uygulamanın açılması | Orta | [doldur] | [doldur] |
| S12 | Karanlık tema (uygulama + widget) | Düşük | [doldur] | [doldur] |
| S13 | Büyük yazı tipi ve TalkBack | Düşük | [doldur] | [doldur] |

## Senaryo ayrıntıları

### S1 · Çevrimdışı ilk açılış ve Bugün ekranı
- **Ön koşul:** Uygulama yeni kurulmuş; telefon uçak modunda.
- **Adımlar:** Uygulamayı aç. Hafta içi bir gün olduğundan emin ol.
- **Beklenen:** Bugün ekranında tarih ve gün, 4 yemek (çorba, ana yemek, yan yemek, tatlı), her yemekte kalori ve öğrenci/personel ücreti, altta toplam kalori ve toplam ücretler, yoğunluk kartı görünür. İnternet olmadığı hâlde hiçbir hata mesajı çıkmaz. Hafta sonu açılırsa "Bugün için menü bulunamadı (hafta sonu olabilir)." mesajı görünür.

### S2 · Haftalık menü
- **Adımlar:** Alt menüden **Haftalık Menü**'ye geç.
- **Beklenen:** Pazartesi–Cuma 5 gün listelenir, bu haftanın tarih aralığı yazar, bugün vurgulanır. Favori varsa "Bu hafta menüde N favori yemeğin var" özeti görünür.

### S3 · Favoriler
- **Adımlar:** Bugün ekranında bir yemeğin kalp simgesine dokun → **Favoriler** sekmesine geç → yemeği listeden çıkar → çıkan uyarıda **Geri al**'a dokun. Uygulamayı kapatıp yeniden aç.
- **Beklenen:** Favoriler sekmesinde rozet sayısı artar. Liste, yemeğin bu hafta hangi günlerde menüde olduğunu gösterir. Geri al yemeği geri getirir. Uygulama yeniden açıldığında favoriler korunur.

### S4 · Alerjen tercihi ve uyarılar
- **Adımlar:** **Ayarlar → Alerjen tercihlerim**'den örneğin "Süt"ü seç. Bugün ekranına dön. (Alerjen bilgisi girilmiş bir yemek yoksa önce S8'i uygula.)
- **Beklenen:** Alerjen bilgisi girilmemiş yemeklerde "Alerjen bilgisi mevcut değil · Seçtiğin alerjenler kontrol edilemedi" yazar. Süt içerdiği girilen yemekte uyarı kartı ve "Süt içerir" etiketi görünür. Uygulama alerjeni hiçbir zaman tahmin etmez.

### S5 · Bildirim izni (Android 13 ve üstü)
- **Ön koşul:** Uygulamanın bildirim izni henüz sorulmamış (yeni kurulum).
- **Adımlar:** **Ayarlar → Bildirimler → Günün menüsü** anahtarını aç → izin penceresinde önce **İzin verme**'yi seç. Sonra sistem ayarlarından izni ver ve anahtarı tekrar aç.
- **Beklenen:** Anahtar açılırken sistem izin penceresi çıkar. Reddedilince "Bildirim izni verilmedi…" mesajı ve **Ayarları aç** düğmesi görünür, anahtar açık kalmaz. İzin verildikten sonra anahtar açık kalır. Android 12 ve altında izin penceresi çıkmaz (bu durum not edilir).

### S6 · Günün menüsü bildirimi (AlarmManager)
- **Adımlar:** **Ayarlar → Bildirimler**'de saati şu andan 2 dakika sonraya ayarla. Uygulamayı arka plana al ve ekranı kilitle.
- **Beklenen:** Hafta içi, ayarlanan saatte (pil tasarrufu nedeniyle birkaç dakika gecikmeyle) "Bugünün menüsü hazır" bildirimi gelir. Alerjen tercihiyle çakışan yemek varsa bildirimde alerjen uyarısı da yer alır. Bildirime dokununca Bugün ekranı açılır. Hafta sonu bildirim gelmez.
- **Gerçek cihaz notu:** Üreticinin pil tasarrufu (ör. Xiaomi, Samsung uygulama uyutma) alarmı geciktirebilir veya engelleyebilir. Gözlenen gecikme dakika olarak yazılır.

### S7 · Yeniden başlatma sonrası alarm
- **Adımlar:** S6'daki ayar açıkken telefonu yeniden başlat, uygulamayı **açmadan** bildirim saatini bekle (saati yeniden başlatmadan önce birkaç dakika sonraya kur).
- **Beklenen:** Uygulama açılmadan da bildirim gelir (alarm, açılışta çalışma izniyle yeniden kurulur).

### S8 · Yetkili girişi ile menü ve alerjen düzenleme
- **Adımlar:** **Hesabım → Yetkili Girişi** → numara `1001`, şifre `4321` → **Menü Yönetimi**. Bugünün bir yemeğinin adını ve kalorisini değiştir, **Alerjen bilgisi doğrulandı**'yı açıp "Süt"ü işaretle, **Kaydet**. Hafta sonu bir gün seçmeyi dene.
- **Beklenen:** Bugün ekranında yeni ad, kalori, toplamlar ve "Süt içerir" görünür; ana ekrandaki widget da hemen güncellenir. Hafta sonu için kayıt kabul edilmez. Yanlış şifrede "Numara veya şifre yanlış." görünür.

### S9 · "Yemekhane sakinleşince" bildirimi
- **Ön koşul:** Ayarlar'da bu bildirim açık, eşik örneğin %50; bildirim izni verilmiş.
- **Adımlar:** Menü Yönetimi'nde **Çıkış kaydet (−1)** ile doluluğu eşiğin altına indir, sonra birkaç kez daha çıkış kaydet.
- **Beklenen:** Eşiğin altına **ilk inişte** tek bir "Yemekhane şu an sakin" bildirimi gelir; eşiğin altında kalındıkça tekrar gelmez. Sayaç sıfırın altına inmez ("Sayaç zaten boş").

### S10 · Favori yemek menüye eklenince bildirim
- **Ön koşul:** Bu bildirim açık; favorilerde menüde olmayan bir yemek var (ör. önce bir yemeği favorile, sonra S8 ile menüden kaldır).
- **Adımlar:** Menü Yönetimi'nde bugün ya da sonraki bir güne o yemeği ekleyip kaydet.
- **Beklenen:** "Favori yemeğin menüde" bildirimi gelir ve hangi gün eklendiğini yazar. Dokununca ilgili ekran açılır.

### S11 · Ana ekran widget'ı
- **Adımlar:** Ana ekrana uzun bas → **Widget'lar → Yemekhane → Bugünün Menüsü**'nü ekle (4×2). Boyutunu değiştir. Widget'a dokun.
- **Beklenen:** Gün, yemekler, toplam kalori, ücretler ve renkli yoğunluk çubuğu görünür. Veri 15 dakikadan eskiyse "Eski · SS:DD" yazar. Dokununca uygulama Bugün ekranında açılır.

### S12 · Karanlık tema
- **Adımlar:** Sistemde karanlık temayı aç; uygulamayı ve widget'ı kontrol et, sonra açık temaya dön.
- **Beklenen:** Uygulama ve widget karanlık renklere geçer; yazılar okunur, yoğunluk renkleri (yeşil/turuncu/kırmızı) doğru kalır.

### S13 · Büyük yazı tipi ve TalkBack
- **Adımlar:** **Ayarlar → Ekran → Yazı tipi boyutu**'nu en büyüğe al; uygulamayı ve widget'ı kontrol et. Sonra TalkBack'i açıp Bugün ekranında gezin.
- **Beklenen:** Metinler kesilmez veya üst üste binmez; widget'ta başlık gizlenir, yemekler tek satıra iner. TalkBack kalp düğmesini "Favorilere ekle: …" olarak, widget'ı menü ve yoğunluk özetiyle okur.

## Bulgular

| No | Senaryo | Cihaz | Bulgu | Öncelik | Düzeltme (commit) |
|---|---|---|---|---|---|
| B1 | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] |

## Otomatik testlerle ilişki

Elle yapılan senaryoların bir kısmı otomatik testlerle de güvence altındadır:

| Komut | Sayı | Kapsam |
|---|---|---|
| `gradlew.bat testDebugUnitTest` | 13 birim testi | Yoğunluk eşikleri ve eskime (S1, S11), widget yenileme zamanı, bildirim saati ve hafta sonu atlama (S6), "sakin" bildiriminin yalnızca eşik geçişinde gelmesi (S9), alerjen eşleştirme (S4), favori günleri (S3) |
| `gradlew.bat connectedDebugAndroidTest` | 13 cihaz testi | Room verisi ve 1→2 geçişi, alerjenlerin kaydedilmesi (S8), tercihlerin kalıcılığı (S3, S4), widget içeriği, hafta sonu, karanlık tema, büyük yazı ve widget'a dokunma (S11–S13) |
| `gradlew.bat lintDebug` | — | 0 hata |

Bildirim izni, AlarmManager zamanlaması ve üretici pil tasarrufu gibi davranışlar emülatörde gerçeği tam yansıtmaz; bu yüzden S5–S7 ve S9–S10 gerçek cihazda mutlaka çalıştırılmalıdır.
