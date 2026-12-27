# ASO (mağaza araması için optimizasyon)

Amaç: Kampüsteki bir öğrencinin Play Store'da "yemekhane", "yemekhane menüsü" veya "üniversite yemek listesi" diye aradığında uygulamayı bulması ve mağaza sayfasını görünce yüklemesi.

Google Play'de ayrı bir anahtar kelime alanı yoktur. Arama sonuçları başlık, kısa açıklama ve uzun açıklamadaki kelimelerden, yükleme sayısından ve puanlardan etkilenir. Bu yüzden kelimeler metinlere doğal cümlelerle yerleştirildi, art arda sıralanmadı.

## Anahtar kelimeler

| Kelime / ifade | Arayan kişinin niyeti | Yerleştiği yer | Öncelik |
|---|---|---|---|
| yemekhane | Uygulamayı doğrudan arama | Başlık, kısa açıklama, uzun açıklama | 1 |
| kampüs menüsü / kampüs yemekhanesi | Kendi kampüsünün menüsü | Başlık, kısa açıklama | 1 |
| yemek listesi / günün menüsü | Bugün ne çıktığını öğrenmek | Uzun açıklama ("Bugünün menüsü", "günün menüsü") | 1 |
| haftalık menü | Haftayı planlamak | Uzun açıklama başlığı | 2 |
| kalori | Beslenme takibi | Kısa açıklama, uzun açıklama | 2 |
| alerjen / gluten / süt | Alerji ve diyet | Kısa açıklama, uzun açıklama (14 grup sayılır) | 2 |
| yemekhane doluluk / kalabalık | Sıra beklememek | Uzun açıklama ("Yoğunluk tahmini"; 11:00–14:00 arası 20 dakikalık dilimlerin tahmini olduğu belirtilir, gerçek ölçüm eklenince öne çıkarılır) | 3 |
| üniversite | Kendi üniversitesinin yemekhanesi | Uzun açıklama (ilk cümle) | 2 |
| öğrenci / personel ücreti | Fiyat öğrenmek | Uzun açıklama | 3 |
| widget | Ana ekranda menü | Uzun açıklama | 3 |
| internetsiz / çevrimdışı | Bağlantı sorunu yaşayanlar | Uzun açıklama ("Menü, favoriler ve widget internetsiz de çalışır") | 3 |

## Metin kararları

- **Başlık "Yemekhane: Kampüs Menüsü" (24/30):** En güçlü iki arama ifadesi başlıkta. Marka adı ("Yemekhane") ile ne işe yaradığı ("Kampüs Menüsü") birlikte.
- **Kısa açıklama:** Dört temel özellik tek cümlede: günlük menü, kalori, ücret, alerjen uyarıları. Doluluk bilinçli olarak yazılmadı: bu sürümde gösterge ölçüme değil 20 dakikalık dilimlerin tahminine dayanıyor ve kısa açıklamada gerçek zamanlı bilgi gibi görünürdü. Mağaza sayfasında ekran görüntülerinin üstünde görünen tek metin budur.
- **Uzun açıklama:** İlk iki cümle kullanıcının sorununu anlatır (ne var, kaç kalori, ne kadar) ve en güçlü arama ifadelerini ("üniversite", "kampüs", "yemekhane", "yemek listesi", "haftalık menü") içerir, çünkü "daha fazla" bağlantısına basılmadan yalnızca bu kısım görünür. Her özellik büyük harfli kısa bir başlıkla ayrıldı.
- **Dürüstlük:** Beta sürümünde verilerin örnek olduğu ve bildirimlerin hangi koşulda çalıştığı açıkça yazıldı. Yanıltıcı iddia, Play politikasına aykırıdır ve kötü yorum riskini artırır.

## Görsel ASO

- 1\. ekran görüntüsü en güçlü özelliği (Bugün ekranı: menü + toplam) gösterir; mağaza aramasında ilk görüntüler listede küçük olarak çıkar.
- Ekran görüntülerinin üstüne kısa başlık yazısı eklenmesi önerilir: "Bugün ne var?", "Bütün hafta tek ekranda", "Favorilerin menüde mi?", "Bildirimleri sen seç", "Alerjenini seç, uyarı al".
- Öne çıkan grafik (1024×500): "Sofra" paletinde (terrakota, zeytin, krem) uygulama simgesi + "Bugün yemekhanede ne var?" sloganı.

## Benzer uygulamalarla karşılaştırma

Belirli bir uygulama adı yerine Play'de "yemekhane" aramasında çıkan uygulama türleri:

| Tür | Tipik özellik | Yemekhane'nin farkı |
|---|---|---|
| Üniversitelerin resmi mobil uygulamaları | Menü, birçok başka modülün içinde birkaç dokunuş derinde | Menü açılış ekranında; widget ile uygulamayı açmaya gerek yok |
| Yemek listesi paylaşan sayfalar / PDF'ler | Haftalık liste resim veya PDF olarak | Kalori, ücret toplamı, alerjen uyarısı ve favoriler |
| Kalori takip uygulamaları | Genel besin veritabanı | Kampüse özel menü, doluluk bilgisi |

Adı belli iki rakip (Yemekhanemiz Ankara Üni., ÇÜ Yemekhane) ve farkımızın tek cümlesi: [H2 · Rakip incelemesi](../h2/README.md#4-rakip-incelemesi-2-uygulama). [doldur] Play Store'da "yemekhane" ve "yemek listesi" aramalarını yapıp ilk 5 sonucun puanını ve yükleme sayısını ekle.

## Ölçüm ve gözden geçirme

| Ölçüt | Nereden | Ne zaman |
|---|---|---|
| Mağaza sayfası ziyaretçisi → yükleme oranı | Play Console → İstatistikler / Mağaza performansı | Üretim yayınından 2 hafta sonra |
| Arama terimlerine göre ziyaretler | Play Console → Mağaza performansı → Trafik kaynakları | Aylık |
| Ortalama puan ve yorumlar | Play Console → Puanlar ve yorumlar | Haftalık |

Dönüşüm oranı düşükse ilk değiştirilecek şeyler sırasıyla: 1. ekran görüntüsü, kısa açıklama, simge. Play Console'daki **Mağaza girişi denemeleri** (A/B testi) ile bir seferde tek öğe değiştirilir.
