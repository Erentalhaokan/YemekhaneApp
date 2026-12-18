# Tanıtım planı

## Hedef kitle

| Grup | İhtiyacı | Uygulamada karşılığı |
|---|---|---|
| Öğrenciler (birincil) | Bugün ne var, ne kadar? | Bugün ekranı, ücret toplamı, haftalık menü, widget |
| Alerjisi veya diyeti olanlar | Yemeğin neyi içerdiğini bilmek | 14 alerjen grubu, kişisel uyarı |
| Akademik ve idari personel | Personel ücreti, öğle arası planı | Personel ücreti, haftalık menü |
| Yemekhane yönetimi | Menü ve doluluğu duyurmak | Bu sürümde karşılığı yok: yetkili ekranı yalnızca kendi cihazına kaydeder. Personelin girdiği bilginin öğrencilere ulaşması için sunucu ve eşitleme gerekir (yol haritası) |

> **Önemli sınır:** Uygulama ağa bağlanmaz. Menü bu sürümde örnek veridir, yoğunluk ise 20 dakikalık dilimlerin tahminidir; ikisi de her telefonda ayrı tutulur. Tanıtım mesajları bu yüzden gerçek zamanlı doluluk ya da "güncel menü" vaat etmez; bu vaatler sunucu tarafı eklendikten sonraki sürüme bırakılır.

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
