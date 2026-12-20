# Tanıtım planı

## Hedef kitle

| Grup | İhtiyacı | Uygulamada karşılığı |
|---|---|---|
| Öğrenciler (birincil) | Bugün ne var, ne kadar? | Bugün ekranı, ücret toplamı, haftalık menü, widget |
| Alerjisi veya diyeti olanlar | Yemeğin neyi içerdiğini bilmek | 14 alerjen grubu, kişisel uyarı |
| Akademik ve idari personel | Personel ücreti, öğle arası planı | Personel ücreti, haftalık menü |
| Yemekhane yönetimi | Menü ve doluluğu duyurmak | Bu sürümde karşılığı yok: yetkili ekranı yalnızca kendi cihazına kaydeder. Personelin girdiği bilginin öğrencilere ulaşması için sunucu ve eşitleme gerekir (yol haritası) |

> **Önemli sınır:** Uygulama ağa bağlanmaz. Menü bu sürümde örnek veridir, yoğunluk ise 20 dakikalık dilimlerin tahminidir; ikisi de her telefonda ayrı tutulur. Tanıtım mesajları bu yüzden gerçek zamanlı doluluk ya da "güncel menü" vaat etmez; bu vaatler sunucu tarafı eklendikten sonraki sürüme bırakılır.

**Personalar:** Takvim, 1. haftanın üç personasına göre kuruldu: Zeynep (öğrenci, kısa öğle arası, bütçe), Mehmet Bey (idari personel, menüyü grupla paylaşır), Elif (çölyak, alerjen uyarısı). Ayrıntı: [H1 · personalar](../h1/README.md#4-üç-persona).

## Ana mesaj

> **"Bugün yemekhanede ne var? Telefonuna bak."**

Destekleyen mesajlar: "Kalorisi ve fiyatı hazır", "Alerjenini seç, uyarı al", "Sıraya girmeden en sakin 20 dakikayı gör (tahmini)", "İnternetsiz çalışır, veri toplamaz".

## Kanallar

| Kanal | Ne yapılacak | Maliyet |
|---|---|---|
| Yemekhane girişi ve masalar | Play bağlantısına giden QR kodlu A4 afiş ve masa kartı ("Bugünün menüsü QR'da") | Baskı |
| Öğrenci toplulukları | Bilgisayar/yazılım topluluğu ve sağlıklı yaşam topluluğu duyuru kanallarında tanıtım mesajı | 0 ₺ |
| Bölüm ve sınıf WhatsApp/Telegram grupları | Kısa mesaj + 15 saniyelik ekran kaydı (Bugün ekranı → widget). Uygulamadaki **Paylaş** düğmesi günün menüsünü metin olarak gruba gönderir; her paylaşım uygulamayı tanıtır | 0 ₺ |
| Sosyal medya (Instagram hikâye/gönderi) | Haftalık menüyü uygulama ekran görüntüsüyle paylaşmak; her gönderide indirme bağlantısı | 0 ₺ |
| Ders ve proje sunumu | Sınıf içi demo; kapalı test bağlantısının paylaşılması | 0 ₺ |
| Yemekhane yönetimi | Haftalık menüyü düzenli paylaşmaları için iş birliği; sunucu tarafı eklendiğinde menüyü uygulamadan girmeleri | 0 ₺ |

Toplam bütçe: yalnızca afiş baskısı (öneri: en fazla 10 adet A4).

## Takvim

| Aşama | Süre | Yapılacaklar | Çıkış ölçütü |
|---|---|---|---|
| 1. Kapalı test | 2 hafta (Play şartı: en az 14 gün) | Testçi listesi, opt-in bağlantısı, [testci-geri-bildirimi.md](testci-geri-bildirimi.md) anketi, bulguların düzeltilmesi | Play'in üretim erişimi şartı sağlanır, kritik bulgu kalmaz |
| 2. Açık test / yumuşak lansman | 1 hafta | Topluluk kanalları ve sınıf grupları; ilk yorumlara yanıt | İlk puanlar ve yorumlar toplanır |
| 3. Üretim yayını | Lansman haftası | Afişler, sosyal medya gönderisi, topluluk duyuruları | Mağaza sayfası yayında |
| 4. Sürdürme | Her hafta | Pazartesi haftalık menü paylaşımı, yorumlara yanıt, ASO gözden geçirme | Aşağıdaki hedefler |

Tarihler: kapalı testin başladığı gün [doldur]; sonraki aşamalar buna göre kayar.

## 4 haftalık içerik takvimi

Kılavuzun istediği biçim: her hafta bir persona, kanal, içerik ve ölçüm kriteri. Hafta 1, mağaza sayfasının (iç ya da kapalı test bağlantısının) paylaşılabildiği ilk haftadır [doldur: başlangıç tarihi].

| Hafta | Persona | Kanal | İçerik | Ölçüm kriteri |
|---|---|---|---|---|
| 1 | Zeynep (öğrenci) | Bölüm ve sınıf WhatsApp/Telegram grupları, yemekhane girişindeki QR afiş | 15 saniyelik ekran kaydı: ana ekrandaki widget'a bakıp menüyü görmek, dokunup uygulamayı açmak. "Bugün yemekhanede ne var? Telefonuna bak." | Test bağlantısına katılan kişi sayısı (Play Console → Test kullanıcıları), afiş QR'ının okunma sayısı [doldur] |
| 2 | Elif (alerjisi olan) | Sağlıklı yaşam topluluğu, Instagram hikâyesi | "Alerjenini seç, uyarı al": Ayarlar'da gluten seçilince yemek satırındaki uyarı; alerjen bilgisinin tıbbi garanti olmadığı notu | Testçi anketinde alerjen sorusuna (A5) verilen yanıtlar; 3+ testçi geri bildirimi |
| 3 | Mehmet Bey (personel) | Bölüm/idari birim e-posta duyurusu, personel grupları | Haftalık menünün ekran görüntüsü, personel ücreti, uygulamadaki **Paylaş** düğmesiyle günün menüsünü gruba göndermek | Yükleme sayısı (Play Console → İstatistikler), personel testçi sayısı |
| 4 | Üçü birden | Bilgisayar/yazılım topluluğu sunumu, ders içi demo, Instagram gönderisi | "En sakin 20 dakikayı gör (tahmini)": yoğunluk kartı ve grafik; ilk testçi yorumlarına yanıt; ilk hafta sonuçlarının paylaşımı | Mağaza ziyaretçisi → yükleme oranı, ortalama puan, 7 gün sonra hâlâ yüklü kullanıcı oranı ([hedefler](#hedefler-ve-ölçütler-öneri)) |

Her hafta sonu ölçümler aşağıdaki "Gerçekleşen" sütununa yazılır; bir kanal hedefin yarısının altında kalırsa sonraki hafta o kanalın içeriği değiştirilir.

## Gelir modeli

**Seçim: ücretsiz ve reklamsız.**

| Seçenek | Neden seçilmedi / seçildi |
|---|---|
| **Ücretsiz (seçilen)** | Hedef kitle öğrenci ve bütçesi sınırlı; kampüs uygulamasında ücret kullanıcıyı ilk anda kaybettirir. Uygulama sunucusuz olduğu için işletme maliyeti yok (yalnızca Play geliştirici hesabı) |
| Reklam | Reklam SDK'sı INTERNET izni ve reklam kimliği ister; "internetsiz, veri toplamaz" vaadi ve Veri güvenliği formu bozulur. Küçük ekranlı widget'ta yer yok |
| Abonelik | Uygulamanın sunduğu değer (menü, ücret, tahmini yoğunluk) aylık ödeme gerektirecek kadar büyük değil; öğrenci bunu ücretsiz kanallardan (pano, grup) öğrenebilir |

Gelecek için olası gelir: üniversite ya da yemekhane işletmesiyle kurumsal iş birliği (menünün resmî olarak uygulamadan yayınlanması, sunucu masrafının kurumca karşılanması). Bu sürümde vaat edilmez.

## İçerik fikirleri

- **Pazartesi gönderisi:** "Bu haftanın menüsü" (haftalık ekran görüntüsü) + bağlantı.
- **Kısa video:** Telefonun ana ekranındaki widget'a bakıp menüyü görmek, sonra widget'a dokunup uygulamayı açmak.
- **"Biliyor muydun?":** Alerjen uyarısının nasıl çalıştığı; uygulamanın internet izni olmadığı.
- **Afiş metni:** "Yemeğe gitmeden önce bak · Yemekhane uygulaması · QR'ı okut".

## Hedefler ve ölçütler (öneri)

Aşağıdaki sayılar ilk yayın için **öneri** niteliğindedir; gerçek değerler Play Console'dan alınıp tabloya yazılır.

| Ölçüt | Öneri hedef | Gerçekleşen |
|---|---|---|
| Kapalı testte opt-in yapan testçi | 12+ (Play şartı [teyit et]) | [doldur] |
| Testçi anketine yanıt | 8+ | [doldur] |
| İlk ay yükleme | 150 | [doldur] |
| Mağaza ziyaretçisi → yükleme oranı | %25+ | [doldur] |
| Ortalama puan | 4,3+ | [doldur] |
| 30 gün sonra hâlâ yüklü kullanıcı oranı | %40+ | [doldur] |

## Riskler

| Risk | Etkisi | Önlem |
|---|---|---|
| Menü verisi örnek, yoğunluk tahmini; uygulama ağa bağlanmadığı için personelin girdiği bilgi öğrencilere ulaşmıyor | Kullanıcı gerçek menüyü göremez, kötü yorum | Mağaza metninde açıkça belirtildi; üretim yayınından önce menüyü dağıtacak bir sunucu/eşitleme katmanı (ör. Firebase) eklenmesi yol haritasında ilk madde |
| Kapalı testte yeterli testçi bulunamaması | Üretime çıkış gecikir | Testçileri birkaç farklı gruptan toplamak, hatırlatma mesajı |
| Bildirimlerin bazı telefonlarda gecikmesi (pil tasarrufu) | "Bildirim gelmiyor" yorumları | Gerçek cihaz testleri (S6, S7), SSS notu |
| Yalnızca Android | iPhone kullanıcıları kapsam dışı | Widget ekran görüntüsüyle haftalık menü paylaşımı herkese ulaşır |
