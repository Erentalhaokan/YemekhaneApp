# Google Play mağaza kaydı

Play Console'a girilecek bütün metinler ve form cevapları bu belgede. Kod blokları olduğu gibi kopyalanabilir; karakter sınırları her blokta belirtildi ve kontrol edildi.

| Alan | Değer |
|---|---|
| Uygulama adı (mağaza) | Aşağıdaki "Başlık" bloğu |
| Paket adı | `com.erentalhaokan.yemekhane` |
| Sürüm | 1.0 (versionCode 4) |
| Varsayılan dil | Türkçe (tr-TR); uygulama arayüzü İngilizce de kullanılabilir |
| Uygulama / oyun | Uygulama |
| Ücretli / ücretsiz | Ücretsiz |
| Kategori | Yeme ve İçme |
| Etiketler (en fazla 5) | Yemek tarifleri ve menüler · Beslenme · Öğrenciler · Takvim/planlama (Play'in sunduğu listeden en yakınları seçilir) |
| Gizlilik politikası URL'si | https://erentalhaokan.github.io/YemekhaneApp/ |
| İletişim e-postası | Gizlilik politikasındaki iletişim adresiyle aynı |
| Web sitesi | https://github.com/Erentalhaokan/YemekhaneApp (isteğe bağlı) |

## Mağaza metinleri

**Başlık** (en fazla 30 karakter):

<!-- baslik -->
```text
Yemekhane: Kampüs Menüsü
```

**Kısa açıklama** (en fazla 80 karakter):

<!-- kisa -->
```text
Kampüs yemekhanesinin günlük menüsü, kalorisi, ücreti ve alerjen uyarıları.
```

**Uzun açıklama** (en fazla 4000 karakter):

<!-- uzun -->
```text
Yemekhane, üniversite kampüsünün yemekhanesinde bugün ne çıktığını, kaç kalori olduğunu ve ne kadar ödeyeceğini tek bakışta gösterir. Günün yemek listesi, haftalık menü, favoriler ve alerjen uyarıları tek uygulamada.

BUGÜNÜN MENÜSÜ
• Günün yemekleri (çorba, ana yemek, yan yemek, tatlı ya da içecek) ve her yemeğin kalorisi
• Menünün tek fiyatı (öğrenci ve personel) ve günün toplam kalorisi
• Yemekhane çalışma saatleri ve duyurular
• Günün menüsünü tek dokunuşla arkadaşlarınla paylaş

HAFTALIK MENÜ
• Pazartesiden cumaya tüm hafta tek ekranda
• Bugün vurgulanır, favori yemeklerinin hangi gün çıktığını görürsün

YOĞUNLUK TAHMİNİ
• Yemekhanenin 11:00–14:00 arasındaki 20 dakikalık dilimleri için tahmini doluluk yüzdesi
• O anki dilim Sakin, Orta veya Yoğun olarak gösterilir; günün en sakin dilimi ve tüm gün çubuk grafikte
• Favori yemeğin bugün menüdeyse en sakin kalan dilimi önerir
• Değerler ölçüm değil tahmindir ve ekranda "tahmini" olarak yazar

FAVORİLER
• Sevdiğin yemekleri kalple işaretle, Favoriler sekmesinde topla
• Favorin menüye eklenince haber al
• Yemeklere 1–5 yıldız ver; haftalık menüde bu hafta sevdiğin yemekleri gör

ALERJEN UYARILARI
• 14 alerjen grubu (gluten, süt, yumurta, yer fıstığı, susam ve diğerleri)
• Kaçındığın alerjenleri seç; içeren yemekler uyarıyla işaretlenir
• Alerjen bilgisi girilmemişse uygulama tahmin etmez, "Alerjen bilgisi mevcut değil" yazar

BİLDİRİMLER
• Hafta içi seçtiğin saatte günün menüsü
• Tahmini doluluk seçtiğin eşiğin altına inince, o dilimin başında haber
• Hangi bildirimleri alacağına sen karar verirsin

ANA EKRAN WIDGET'I
• Uygulamayı açmadan bugünün menüsünü, menü ücretini ve o anki dilimin tahmini doluluğunu gör
• Açık ve koyu temaya uyum

TÜRKÇE VE İNGİLİZCE
• Arayüz dilini Ayarlar'dan seç: Sistem, Türkçe ya da English
• Widget ve bildirimler de seçtiğin dilde; yemek adları menüdeki gibi Türkçe kalır

GİZLİLİĞE SAYGILI
• Menü, favoriler ve widget internetsiz de çalışır
• Menü için hesap gerekmez; reklam ve analiz yoktur
• Bakiye sunucuda doğrulanır, telefondaki veritabanı şifrelidir

Bu beta sürümünde menü örnek veridir, yoğunluk yüzdeleri tahminidir. Öğrenci menü ücreti 2026 için 40 ₺, personel ücreti tahminidir. Hesabım'daki bakiye denemedir: yükleme bir taleptir, yetkili onaylayınca eklenir ve gerçek ödeme alınmaz. Öğrenci ve yetkili hesaplarını yönetici açar. Alerjen bilgileri tıbbi güvenlik garantisi vermez; ciddi bir alerjin varsa yemekhane görevlisine danış.

Görüş ve önerilerini mağaza sayfasındaki iletişim adresine yazabilirsin.
```

**İngilizce mağaza sayfası (en-US)**, kısa açıklama:

```text
Daily cafeteria menu, calories, prices and allergen alerts for your campus.
```

Tam açıklama:

```text
What is for lunch at the university cafeteria today, how many calories is it and what does it cost? Yemekhane shows the campus menu, weekly meal list and estimated occupancy on one screen.

TODAY'S MENU
• Today's meals with calories and the total
• One menu price for students and staff
• On weekends, the menu of the next service day
• Share the menu with your friends in one tap

WEEKLY MENU
• Monday to Friday on one screen
• Today is highlighted, and you can see on which days your favourites appear

OCCUPANCY ESTIMATE
• Estimated occupancy for each 20-minute slot between 11:00 and 14:00
• The current slot is shown as Quiet, Moderate or Busy, with the quietest slot of the day
• These values are estimates, not measurements, and are labelled as estimates in the app

FAVOURITES AND ALLERGENS
• Save the meals you like and get a notification when one is added to the menu
• Rate meals from 1 to 5 stars
• Choose from 14 allergen groups and see a warning on meals that contain them
• If allergen information has not been entered, the app says so and does not guess

HOME SCREEN WIDGET
• See today's menu, price and estimated occupancy without opening the app

ACCOUNT
• Students can see their cafeteria balance and send a top-up request
• Staff approve requests and publish the menu, price and occupancy estimates

PRIVACY
• The menu, favourites and widget also work offline
• The menu needs no account; there are no ads and no analytics
• The balance is verified on the server and the database on the phone is encrypted

In this beta the menu is sample data and occupancy values are estimates. The student price is 40 TRY for 2026; the staff price is an estimate. The balance is for demonstration: a top-up is a request that staff approve, and no real payment is taken. Student and staff accounts are opened by the administrator. Meal names are shown in Turkish. Allergen information is not a medical safety guarantee; if you have a serious allergy, ask the cafeteria staff.
```

**Sürüm notları** (en fazla 500 karakter):

<!-- surum-notu -->
```text
1.1
• Giriş ve yetki artık sunucuda doğrulanır
• Bakiye sunucuda; yükleme talebi yetkili onayıyla eklenir
• Menü ve ücret değişiklikleri bütün telefonlara ulaşır
• Telefondaki veritabanı şifrelendi
• Menü ve widget internetsiz çalışmaya devam eder
```

1.0 notu (önceki sürüm):

```text
1.0
• Yoğunluk: 11:00–14:00 arası 20 dakikalık dilimlerin tahmini doluluğu ve en sakin dilim
• Tek menü ücreti: öğrenci 40 ₺
• Hafta sonu sıradaki iş gününün menüsü (widget dahil)
• Yemek puanlama ve menüyü paylaşma
• İngilizce dil seçeneği
• Bakiye öğrenci girişiyle görünür
```

0.4-beta notu (önceki sürüm): favoriler, 14 alerjen grubu, bildirimler, yeni tasarım, widget tasarımı.

## Grafik öğeler

| Öğe | Play şartı | Durum |
|---|---|---|
| Uygulama simgesi | 512×512 PNG, en fazla 1 MB | ✅ [`magaza-gorselleri/ikon-512.png`](../magaza-gorselleri/ikon-512.png): uygulamanın uyarlanabilir simgesinin vektör çiziminden (`ic_launcher_foreground.xml`, terrakota #B8431F, krem #FFF4E8) üretildi; köşeleri Play yuvarlar |
| Öne çıkan grafik | 1024×500 PNG/JPG | ✅ [`magaza-gorselleri/one-cikan-1024x500.png`](../magaza-gorselleri/one-cikan-1024x500.png): simge, "Bugün yemekhanede ne var?" sloganı, "İnternetsiz çalışır" (menü ve widget için 1.1'de de doğru). Uygulamada olmayan bir özellik yazmaz; yoğunluk "tahmini" olarak geçer |
| Telefon ekran görüntüleri | 2–8 adet, 16:9 veya 9:16, kenarları 320–3840 px | ✅ 8 adet, 1080×1920 (9:16), `ekran-goruntuleri/`, sürüm 1.0 (21.12.2026); Hesabım görüntüsü 1.1 (27.12.2026) |

Ekran görüntüleri ve sırası (hepsi Türkçe arayüz, emülatör saati Pazartesi 21.12.2026 12:10, örnek veri):

1. [`1-bugun.png`](../ekran-goruntuleri/1-bugun.png): Bugünün menüsü, kalori, favori kalbi ve puan (★ 5/5)
2. [`2-yogunluk.png`](../ekran-goruntuleri/2-yogunluk.png): Toplam kalori ve tek menü ücreti (40 / 80 ₺), tahmini yoğunluk kartı, 20 dakikalık dilim grafiği, favoriye göre en sakin dilim önerisi
3. [`3-haftalik-menu.png`](../ekran-goruntuleri/3-haftalik-menu.png): Haftalık menü, "Bu hafta sevdiklerin"
4. [`4-favoriler.png`](../ekran-goruntuleri/4-favoriler.png): Favoriler
5. [`5-hesabim-ogrenci.png`](../ekran-goruntuleri/5-hesabim-ogrenci.png): Öğrenci girişiyle bakiye, talep durumu ve son işlemler (deneme hesabı). 27.12.2026'da 1.1 ile yeniden çekildi
6. [`6-ayarlar.png`](../ekran-goruntuleri/6-ayarlar.png): Dil ve bildirim ayarları
7. [`7-ayarlar-alerjen.png`](../ekran-goruntuleri/7-ayarlar-alerjen.png): Alerjen tercihleri (Gluten, Süt seçili)
8. [`8-widget.png`](../ekran-goruntuleri/8-widget.png): Ana ekran widget'ı, hizmet saatinde

Not: 18.12.2026'da çekilen ilk 5 görüntü 1.0'dan önceki sürümü gösteriyordu: yemek başına fiyat (3,00 ₺, 12,00 ₺), "11:30–14:00" duyurusu, yoğunluk dilimleri, puanlama ve tek menü ücreti yoktu. Play'de yanıltıcı olacağı için 21.12.2026'da 1.0 ile yeniden çekildi. Play 2:1'den uzun görüntüleri kabul etmediğinden emülatör ekranı çekim sırasında 1080×1920'ye alındı; durum çubuğu Android'in demo kipiyle sabitlendi.

## Uygulama içeriği formları

### Gizlilik politikası
URL: https://erentalhaokan.github.io/YemekhaneApp/

### Uygulama erişimi
"Tüm işlevler veya bazı işlevler kısıtlanmıştır" seçilir ve inceleme ekibi için talimat verilir:

| Alan | Değer |
|---|---|
| Talimat adı | Yetkili (personel) ekranı |
| Kullanıcı adı | Yönetici betiğiyle açtığınız yetkili numarası |
| Şifre | Yalnızca Play Console'a yazın; bu depo herkese açıktır |
| Açıklama | Hesabım → Yetkili Girişi. Menü Yönetimi ekranında menü, alerjen ve 20 dakikalık dilimlerin yoğunluk tahminleri düzenlenir. Yükleme Talepleri ekranında öğrenci talepleri onaylanır. Öğrenci girişi için ikinci bir talimat ekleyin. Hesaplar inceleme için açılmış deneme hesaplarıdır. |

### Reklamlar
Uygulama reklam içermiyor: **Hayır**.

### İçerik derecelendirmesi (IARC anketi)
Kategori: **Referans, Haberler veya Eğitim değil → "Diğer tüm uygulama türleri"**. Şiddet, cinsellik, küfür, uyuşturucu, kumar: **Hayır**. Kullanıcılar arası iletişim veya içerik paylaşımı: **Hayır**. Konum paylaşımı: **Hayır**. Dijital satın alma: **Hayır**.
Beklenen sonuç: **PEGI 3 / Herkes**.

### Hedef kitle ve içerik
Hedef yaş grubu: **18 ve üzeri** (üniversite öğrencileri ve personel). Uygulama çocuklara yönelik değildir ve çocukların ilgisini çekecek biçimde tasarlanmamıştır.

### Veri güvenliği
1.1 ile **değişti**: giriş ve bakiye sunucuya (Firebase) gittiği için 1.0'daki "Hayır" cevabı artık doğru değildir. Form 27.12.2026'da aşağıdaki cevaplarla güncellendi ve 1.1 ile birlikte incelemeye gönderildi:

| Soru | Cevap |
|---|---|
| Uygulama, gerekli kullanıcı veri türlerinden herhangi birini topluyor veya paylaşıyor mu? | **Evet** (toplanıyor; paylaşılmıyor. Firebase hizmet sağlayıcıdır, paylaşım sayılmaz) |
| Tüm kullanıcı verileri aktarım sırasında şifreleniyor mu? | **Evet** (HTTPS) |
| Hesap oluşturma yöntemi | Uygulama içinden hesap oluşturulmaz; hesabı yönetici açar |
| Kullanıcılar verilerinin silinmesini isteyebilir mi? | **Evet**, gizlilik politikasındaki iletişim adresinden |
| Kişisel bilgiler → Kullanıcı kimlikleri | Toplanır (öğrenci/personel numarası) · isteğe bağlı · Hesap yönetimi, Uygulama işlevselliği |
| Finansal bilgiler → Diğer finansal bilgiler | Toplanır (yemekhane bakiyesi ve hareketleri) · isteğe bağlı · Uygulama işlevselliği |
| Diğer türler (konum, kişiler, fotoğraf, analiz…) | Toplanmaz |

Uygulamanın istediği izinler ve gerekçeleri:

| İzin | Neden |
|---|---|
| `INTERNET`, `ACCESS_NETWORK_STATE` | Güncel menüyü almak, giriş ve bakiye işlemleri |
| `POST_NOTIFICATIONS` | Günün menüsü, sakin yemekhane ve favori yemek bildirimleri (Android 13+ çalışma zamanında sorulur) |
| `RECEIVE_BOOT_COMPLETED` | Telefon yeniden başlayınca günlük menü bildirim alarmını yeniden kurmak |

### Diğer beyanlar
| Beyan | Cevap |
|---|---|
| Kamu kurumu uygulaması | Hayır |
| Finansal özellikler | Uygulama finansal hizmet sunmaz (Hesabım'daki bakiye yemekhane kartının deneme kaydıdır; "Bakiye Yükle" yalnızca yetkiliye talep gönderir, ödeme alınmaz) |
| Sağlık uygulaması | [teyit et] Kalori ve alerjen bilgisi gösterir; tanı veya tedavi sunmaz. Play'in listesinde "Beslenme" seçeneğinin işaretlenip işaretlenmeyeceği formda kontrol edilir. |
| Haber uygulaması | Hayır |

## Yayın kanalları

| Kanal | Durum |
|---|---|
| Dahili test | [doldur] |
| Kapalı test (Alpha), 1.1 | ⏳ 1.1 (versionCode 5), Türkçe ve İngilizce mağaza metinleri, yeni ekran görüntüsü ve Veri güvenliği formuyla birlikte 27.12.2026'da incelemeye gönderildi; Google'ın onayı bekleniyor |
| Kapalı test (Alpha), 1.0 | ✅ 1.0 (versionCode 4), 22.12.2026 01:13'ten beri test kullanıcılarına açık, kanal etkin ([ekran görüntüsü](../h6/kanit/play-kapali-test-1.0.png)); önceki sürüm 0.4-beta (versionCode 3) (testçi listesi ve opt-in bağlantısı için bkz. [testci-geri-bildirimi.md](testci-geri-bildirimi.md)) |
| Üretim | Kapalı test tamamlandıktan sonra |
