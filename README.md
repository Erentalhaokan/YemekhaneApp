# YemekhaneApp · Hafta 3 (v0.3-beta)

YemekhaneApp, kampüs yemekhanesinin menüsünü, kalori bilgilerini ve öğrenci/personel ücretlerini çevrimdışı gösterir.

## Çalıştırma

Android Studio'da proje klasörünü açın. JDK 17 veya uyumlu Studio JDK'sını, Android SDK 36.1'i ve Build Tools 36.0.0'ı kullanın. Gradle ilk senkronizasyonda bağımlılıkları indirir. Bir cihaz veya emülatör seçip **Run** ile açın.

Windows'ta birim testleri ve demo APK için `gradlew.bat testDebugUnitTest assembleDebug`; bağlı Android cihazda Room testi için `gradlew.bat connectedDebugAndroidTest` çalıştırılabilir.

## Uygulama akışı

- **Bugün:** Servis duyurusu, günün menüsü, iki ayrı ücret ve kalori toplamı. Hafta sonu menü boş durumu gösterilir. Yoğunluk kartı tahmini kişi sayısını ve son güncelleme saatini gösterir.
- **Haftalık Menü:** İçinde bulunulan haftanın Pazartesi–Cuma menüleri. Tarihe özel bir düzenleme varsa ilgili güne yansır.
- **Hesabım:** Örnek bakiye ve işlemler. Bakiye Yükle düğmesi mevcut bilgilendirme mesajını açar.
- **Öğrenci Girişi:** Deneme numarası `2026001`, şifre `1234`.
- **Menü Yönetimi:** Hesabım → Yetkili Girişi, deneme numarası `1001`, şifre `4321). Hafta içi bir tarih seçin, bir yemeği düzenleyin veya yeni yemek ekleyin. Giriş ve çıkış sayaçları aynı ekrandadır.

## Veri ve çevrimdışı prototip

Fragment'lar menü ve sayaç için MenuRepository üzerinden Room/SQLite kullanır. İlk açılışta beta menüsü ve örnek 66/100 doluluk verisi yüklenir. Menü düzenlemeleri seçilen tarihe özeldir ve sayımlarla birlikte cihazda saklanır. Uygulamanın normal çalışması için ağ bağlantısı gerekmez.

Yoğunluk, giriş eksi çıkış sayısının 100 kişilik örnek kapasiteye oranıdır. %0–49 sakin, %50–79 orta, %80 ve üzeri yoğun gösterilir. Veri 15 dakika sonra veya İstanbul saatine göre gün değiştiğinde eski olarak işaretlenir. Giriş ekranları cihaz içi rol prototipidir. Kurumsal kimlik doğrulama ve canlı sayaç bağlantısı bu sürümde örneklenir.

## Release

`gradlew.bat bundleRelease` bir release AAB üretir. Play Console iç testine göndermek için Android Studio'da **Build → Generate Signed App Bundle / APK** ile ilgili Play kaydının yükleme anahtarını kullanın. Anahtarı ve parolalarını proje dışında saklayın.
