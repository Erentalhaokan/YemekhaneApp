# Değişiklikler

## Yayınlanmamış

### Düzeltildi
- Bölüm başlıkları, telefon dili Türkçe değilken "BAKIYENIZ" gibi noktasız büyük harfle görünüyordu; artık her zaman Türkçe kuralıyla büyük harfe çevriliyor ("BAKİYENİZ").
- Büyük yazı tipinde fiyatlar tutar ile "₺" arasından bölünmüyor.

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
