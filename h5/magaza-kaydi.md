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
• İnternet bağlantısı gerektirmez, internet izni istemez
• Hesap açma, reklam ve veri toplama yoktur; tercihlerin geliştiriciye gönderilmez

Bu beta sürümünde menü örnek veridir, yoğunluk yüzdeleri tahminidir. Öğrenci menü ücreti 2026 için 40 ₺, personel ücreti tahminidir. Hesabım'daki bakiye ve yüklemeler denemedir, gerçek ödeme alınmaz. Uygulamada bir yetkili ekranı bulunur; ancak sunucu bağlantısı olmadığından burada yapılan menü ve yoğunluk tahmini değişiklikleri yalnızca o cihazda görünür, sakin yemekhane ve favori yemek bildirimleri de yalnızca o cihazda üretilir. Alerjen bilgileri tıbbi güvenlik garantisi vermez; ciddi bir alerjin varsa yemekhane görevlisine danış.

Görüş ve önerilerini mağaza sayfasındaki iletişim adresine yazabilirsin.
```

**Sürüm notları** (en fazla 500 karakter):

<!-- surum-notu -->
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
| Uygulama simgesi | 512×512 PNG, en fazla 1 MB | [doldur] (uyarlanabilir simgeden dışa aktarılır) |
| Öne çıkan grafik | 1024×500 PNG/JPG | [doldur] |
| Telefon ekran görüntüleri | 2–8 adet, 16:9 veya 9:16, kenarları 320–3840 px | ✅ 5 adet, 1080×1920 (9:16), `ekran-goruntuleri/` |

Ekran görüntüleri ve sırası:

1. `1-bugun.png`: Bugünün menüsü, kalori ve ücretler
2. `2-haftalik-menu.png`: Haftalık menü
3. `3-favoriler.png`: Favoriler
4. `4-ayarlar.png`: Bildirim ayarları
5. `5-ayarlar-alerjen.png`: Alerjen tercihleri

Önerilen ek görüntü: ana ekran widget'ı (yoğunluk çubuğu görünür hâlde) ve koyu tema.

Not: 3, 4 ve 5 numaralı görüntüler ilk çekimde Türkçe olmayan cihaz dili yüzünden "2 FAVORI", "BILDIRIMLER", "ALERJEN TERCIHLERIM" gibi yanlış büyük harf içeriyordu (bkz. [test-senaryolari.md](test-senaryolari.md) bulgu B1). 18.12.2026'da uygulama dili Türkçe yapılarak yeniden çekildi; artık "2 FAVORİ", "BİLDİRİMLER", "ALERJEN TERCİHLERİM" görünüyor.

## Uygulama içeriği formları

### Gizlilik politikası
URL: https://erentalhaokan.github.io/YemekhaneApp/

### Uygulama erişimi
"Tüm işlevler veya bazı işlevler kısıtlanmıştır" seçilir ve inceleme ekibi için talimat verilir:

| Alan | Değer |
|---|---|
| Talimat adı | Yetkili (personel) ekranı |
| Kullanıcı adı | `1001` |
| Şifre | `4321` |
| Açıklama | Hesabım → Yetkili Girişi. Menü Yönetimi ekranında menü, alerjen ve 20 dakikalık dilimlerin yoğunluk tahminleri düzenlenir. Öğrenci girişi: `2026001` / `1234`. Bunlar uygulamaya gömülü deneme hesaplarıdır; gerçek kullanıcı verisi yoktur. |

### Reklamlar
Uygulama reklam içermiyor: **Hayır**.

### İçerik derecelendirmesi (IARC anketi)
Kategori: **Referans, Haberler veya Eğitim değil → "Diğer tüm uygulama türleri"**. Şiddet, cinsellik, küfür, uyuşturucu, kumar: **Hayır**. Kullanıcılar arası iletişim veya içerik paylaşımı: **Hayır**. Konum paylaşımı: **Hayır**. Dijital satın alma: **Hayır**.
Beklenen sonuç: **PEGI 3 / Herkes**.

### Hedef kitle ve içerik
Hedef yaş grubu: **18 ve üzeri** (üniversite öğrencileri ve personel). Uygulama çocuklara yönelik değildir ve çocukların ilgisini çekecek biçimde tasarlanmamıştır.

### Veri güvenliği
Uygulama `INTERNET` izni istemez; Room veritabanı ve SharedPreferences yalnızca cihazda kullanılır. Bu yüzden form cevapları:

| Soru | Cevap |
|---|---|
| Uygulama, gerekli kullanıcı veri türlerinden herhangi birini topluyor veya paylaşıyor mu? | **Hayır** |
| Tüm kullanıcı verileri aktarım sırasında şifreleniyor mu? | Veri aktarılmadığı için uygulanamaz (form "Hayır" seçildiğinde bu soru sorulmaz) |
| Kullanıcılar verilerinin silinmesini isteyebilir mi? | Veriler yalnızca cihazdadır; uygulama kaldırılınca silinir |

Uygulamanın istediği izinler ve gerekçeleri:

| İzin | Neden |
|---|---|
| `POST_NOTIFICATIONS` | Günün menüsü, sakin yemekhane ve favori yemek bildirimleri (Android 13+ çalışma zamanında sorulur) |
| `RECEIVE_BOOT_COMPLETED` | Telefon yeniden başlayınca günlük menü bildirim alarmını yeniden kurmak |

### Diğer beyanlar
| Beyan | Cevap |
|---|---|
| Kamu kurumu uygulaması | Hayır |
| Finansal özellikler | Uygulama finansal hizmet sunmaz (Hesabım'daki bakiye ve işlemler örnek verilerdir; "Bakiye Yükle" yalnızca deneme tutarı ekler, ödeme alınmaz) |
| Sağlık uygulaması | [teyit et] Kalori ve alerjen bilgisi gösterir; tanı veya tedavi sunmaz. Play'in listesinde "Beslenme" seçeneğinin işaretlenip işaretlenmeyeceği formda kontrol edilir. |
| Haber uygulaması | Hayır |

## Yayın kanalları

| Kanal | Durum |
|---|---|
| Dahili test | [doldur] |
| Kapalı test (Alpha) | [doldur] (testçi listesi ve opt-in bağlantısı için bkz. [testci-geri-bildirimi.md](testci-geri-bildirimi.md)) |
| Üretim | Kapalı test tamamlandıktan sonra |
