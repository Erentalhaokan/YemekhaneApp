# Değişiklikler

## 1.1 (versionCode 5) · 27.12.2026, güvenlik

Ders hocasının üç güvenlik notu için hazırlandı. Kod donmasından sonraki tek kapsam değişikliğidir. Ayrıntı: [h6/guvenlik.md](h6/guvenlik.md).

### Güvenlik
- Yetkili ve öğrenci girişi sunucuda (Firebase Authentication) doğrulanır. Uygulamadaki sabit deneme numaraları ve parolaları kaldırıldı.
- Rol ve yazma izni her istekte sunucu kurallarıyla denetlenir; uygulamadaki kontroller yalnızca ekranı düzenler.
- Bakiye ve hareketler sunucuda tutulur. Cihazdaki kopya yalnızca çevrimdışı gösterim içindir.
- Room veritabanı SQLCipher (AES-256) ile şifrelenir; anahtar Android Keystore ile korunur. Eski sürümden gelen veritabanı ilk açılışta, veri kaybetmeden şifrelenir.
- Android yedeğine yalnızca kişisel tercihler girer; veritabanı, anahtarı ve oturum girmez.

### Eklendi
- Yetkili için "Yükleme Talepleri" ekranı: bekleyen talepler, onay ve ret.
- Hesabım'da son güncelleme saati, talep durumu ve "Yenile" düğmesi; internet yokken son bilinen bakiye.
- Menü, ücret ve yoğunluk tahminleri sunucudan eşitlenir: yetkilinin kaydı bütün cihazlara ve widget'a ulaşır. İnternet yoksa son eşitlenen veri kullanılır.

### Değişti
- "Bakiye Yükle" artık bakiyeyi doğrudan artırmaz; 100 ₺ ya da 200 ₺ için talep açar, yetkili onaylayınca bakiyeye eklenir.
- Menü Yönetimi'nde kaydetmek internet ister. İki yetkili aynı günü düzenlerse sonraki kayıt öncekinin üstüne yazmaz; güncel menü yüklenir.
- Uygulama `INTERNET` iznini ister. Menü, haftalık menü, favoriler ve widget internetsiz çalışmaya devam eder.
- 1.0'da yalnızca bir telefonda yapılmış menü değişiklikleri, sunucuyla ilk eşitlemede yayımlanmış menüyle değişir.

## 1.0 (versionCode 4) · 20.12.2026, kod donması

Final sürümü. Bundan sonra yalnızca hata düzeltmesi yapılır.

### Eklendi
- Hesabım'da "Bakiye Yükle": 100 ₺ ya da 200 ₺ seçilir, bakiyeye eklenir ve işlem listesinin başına yazılır (deneme; gerçek ödeme alınmaz).
- Bugün ekranında "Menüyü paylaş" düğmesi: günün yemekleri, kalorileri, toplam ücretler ve en sakin dilim WhatsApp, Telegram gibi uygulamalara düz metin olarak gönderilir (internet izni gerekmez).
- "Ne zaman gideyim?" önerisi: favori yemeğin bugün menüdeyse yoğunluk kartında henüz bitmemiş dilimler arasından en sakini önerilir. Kartın "En sakin" satırı da servis sürerken artık geçmiş dilimleri saymaz.
- Yemek puanlama: her yemek satırında "Puan ver" düğmesi ve 1–5 yıldızlık pencere (puan kaldırılabilir). Puanlar yalnızca cihazda, yemek adına göre büyük/küçük harf ayırmadan saklanır. Haftalık menüde "Bu hafta sevdiklerin" satırı, bu hafta menüde olan ve 4+ puan verilen en fazla 3 yemeği günleriyle gösterir.
- İngilizce dil desteği ve uygulama içi dil seçimi: Ayarlar'ın başındaki "Dil" bölümünde Sistem / Türkçe / English. Seçim hemen uygulanır, yeniden açılışta korunur; widget ve bildirimler de seçilen dilde yazılır. Tarih, gün adı, ondalık ayırıcı ve yüzde biçimi dile göre değişir ("3,00 ₺" / "3.00 ₺", "%90" / "90%"). Yemek adları ve kategoriler menüde girildiği gibi Türkçe kalır. Android 13+ sistem ayarlarındaki uygulama dili seçimi de desteklenir.
- GitHub Actions: her gönderimde birim testleri ve lint çalışır; README'de durum rozeti.

### Değişti
- Öğrenci girişinin artık bir anlamı var: bakiye, "Bakiye Yükle" ve son işlemler yalnızca öğrenci girişinden sonra, kartta "Öğrenci No" ile görünür. Giriş yapılmamışken Hesabım'da öğrenci girişi kartı çıkar; yetkili bakiye görmez, Menü Yönetimi en üstte durur. Menü, yoğunluk, favoriler ve puanlama girişsiz de açıktır. Hesabım'daki ikinci Ayarlar düğmesi kaldırıldı; Ayarlar Bugün ekranındaki dişli simgesinden açılır.
- Widget hafta sonu boş kalmıyor: Bugün ekranı gibi "SIRADAKİ" etiketiyle pazartesinin menüsünü ve ücretlerini, "Pazartesi 11:00'de açılıyor" yazısını gösterir. Servis kapalıyken (açılıştan önce, kapanıştan sonra, hafta sonu) sağda tahmini en sakin dilim yazar (ör. "En sakin 13:40–14:00").
- Ücretler 2026'ya göre: menü tek fiyattır, kart okutulunca bakiyeden düşer. Öğrenci 40 ₺ (Muş Alparslan Üniversitesi), personel 80 ₺ (tahmini, teyit edilecek). Yemek satırlarındaki ayrı fiyatlar kalktı; Bugün, Haftalık, widget, paylaşım metni ve bildirim menü ücretini gösterir. Yetkili iki ücreti Menü Yönetimi'nin yeni "Menü ücreti" bölümünden değiştirir (yalnızca o cihazda). Örnek bakiye geçmişi 100/200 ₺ yükleme ve her öğünde -40 ₺ oldu.
- Hafta sonu Bugün ekranı boş kalmıyor: "Sıradaki menü · 21 Aralık Pazartesi" başlığıyla pazartesinin menüsü, toplamları ve paylaş düğmesi gösterilir; yoğunluk kartında "Bugün hizmet yok" yerine "Pazartesi 11:00'de açılıyor" yazar.
- Yoğunluk artık giriş/çıkış sayacından değil, yemekhanenin 11:00–14:00 arasındaki 20 dakikalık 9 diliminin tahmini doluluk yüzdesinden gelir (varsayılan: 25, 40, 65, 90, 95, 80, 60, 40, 20). Bugün kartı o anki dilimi, en sakin dilimi ve günün çubuk grafiğini gösterir; açılıştan önce, kapanıştan sonra ve hafta sonu bunu yazar. Değerler ekranda "tahmini" olarak belirtilir.
- Menü Yönetimi'nde sayaç yerine 9 dilimin tahminleri (0–100) düzenlenir ve varsayılana döndürülebilir; değişiklik yalnızca o cihazda geçerlidir.
- Widget o anki dilimin düzeyini ve saatini gösterir, her dilim sınırında (11:00 … 14:00) yenilenir.
- "Yemekhane sakinleşince" bildirimi, tahmini doluluğun eşiğin altına indiği dilimin başında gelir ("11:00–11:20 arası tahmini doluluk %25").
- Duyuru metni 11:00–14:00 oldu. Veritabanı sürüm 3: `2→3` geçişi sayaç tablosunu siler.

### Düzeltildi
- Menü Yönetimi hafta sonu açılınca bütün alanlar boş ve kilitli geliyordu (tarih bugüne, yani cumartesiye ayarlıydı). Artık sıradaki iş günüyle açılır; hafta sonu bir gün elle seçilirse eskisi gibi uyarı çıkar.
- Bölüm başlıkları, telefon dili Türkçe değilken "BAKIYENIZ" gibi noktasız büyük harfle görünüyordu; artık her zaman Türkçe kuralıyla büyük harfe çevriliyor ("BAKİYENİZ").
- Büyük yazı tipinde fiyatlar tutar ile "₺" arasından bölünmüyor.
- Haftalık Menü hafta sonu geçen haftayı gösteriyordu (cumartesi "21–25 Aralık"); Bugün ekranı ve widget ise sıradaki pazartesiyi. Yetkilinin hafta sonu pazartesi için yaptığı değişiklik de bu yüzden haftalıkta görünmüyordu. Artık hafta sonu sıradaki hafta açılır; Favoriler ve sekme rozeti de aynı haftayı sayar (21.12).
- Bildirim izni verilmediğinde çıkan uyarıdaki "Ayarları aç", Android 7'de (API 24–25) yalnızca Android 8'de gelen bir sistem ekranını açmaya çalışıyordu; bazı cihazlarda uygulama çökebilirdi. Android 7'de uygulama bilgileri ekranı açılır; ekran bulunamazsa uygulama çökmez (21.12).

## 0.4-beta (versionCode 3)

### Eklendi
- Favori yemekler: ekleme/çıkarma, Favoriler ekranı, geri alma, sekme rozeti, haftalıkta özet.
- Alerjen desteği (14 grup): Menü Yönetimi'nde doğrulanmış giriş, kartlarda etiket, Ayarlar'da alerjen tercihi ve uyarılar; bilgi yoksa "Alerjen bilgisi mevcut değil".
- Yerel bildirimler: günün menüsü, yemekhane sakinleşince, favori menüye eklenince; tür bazlı anahtarlar, saat ve eşik ayarı, Android 13+ izni, dokununca ilgili ekran, yeniden başlatma/güncelleme sonrası alarmı geri kurma.
- Ayarlar ekranı (Hesabım ve Bugün üzerinden erişilir).
- Yeni uyarlanabilir uygulama simgesi (tek renkli katman dahil).
- İmzalı release yapılandırması (anahtar depo dışında), R8 küçültme.

### Değişti
- Tüm arayüz yeniden tasarlandı: "Sofra" paleti, Material 3, yeni kartlar/düğmeler/alt gezinme, doluluk halkası, açık/koyu tema, durum ekranları, kenardan kenara düzen.
- Widget yeni palete uyarlandı.
- Veritabanı sürümü 2 (`meals.allergens`), `1→2` geçişi eklendi.
- Sürüm: 0.3-beta (2) → 0.4-beta (3).

### Kaldırıldı
- Kullanılmayan CardView bağımlılığı, eski simge ve kullanılmayan kaynaklar.
