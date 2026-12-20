# H1 · Problem, kullanıcı, fikir ve kısıt (Rapor 1)

> Bu dosya kılavuzdaki Rapor 1 şablonunu izler ve 1. haftada istenenlerin depodaki karşılığını toplar. Depodan doğrulanabilen bilgiler doldurulmuştur. `[doldur]` alanları 1. haftada kâğıda, görüşmelere ve hocaya dayanan işlerdir: o hafta teslim ettiğin Rapor 1'deki içerikle doldur. Rapor zaten teslim edildiyse buraya aynısını koy, yeniden yazma.

**Öğrenci:** [doldur] **No:** [doldur] **Proje:** YemekhaneApp **Tarih:** 1. hafta (16–22.11.2026 [teyit et])

## 1. Bu hafta hedefim neydi?

"Hangi uygulamayı yapayım?" yerine "kampüste hangi gerçek problemi çözüyorum?" sorusunu cevaplamak, kullanıcıyı tanımak ve hocanın verdiği kişisel kısıtı uygulamaya nasıl yerleştireceğimi planlamak.

## 2. Problem cümlesi ve hedef kullanıcı

**Problem (en fazla 3 cümle):** Muş Alparslan Üniversitesi'nde öğrenciler ve personel, yemekhaneye gitmeden o günün menüsünü, kalorisini ve ücretini kolayca öğrenemiyor. Öğle arası kısa olduğu için en kalabalık 20 dakikaya denk gelen kişi sırada vakit kaybediyor. Alerjisi olanlar yemeğin neyi içerdiğini önceden bilemiyor.
[teyit et: Rapor 1'deki problem cümlenle aynı mı? Farklıysa kendi cümleni yaz.]

**Hedef kullanıcı:** Kampüste öğle yemeğini yemekhanede yiyen öğrenciler (birincil), akademik ve idari personel, alerjisi ya da diyeti olanlar. Menüyü ve yoğunluk tahminini giren yemekhane yetkilisi ikincil kullanıcıdır.

## 3. AI'siz kâğıt tasarımı

[doldur: 30 dakikalık AI'siz çizimin fotoğrafını `h1/kagit-tasarim.jpg` olarak ekle. Fotoğrafta problem, kullanıcı, çözüm, 3 ana ekran ve temel akış görünmeli.]

## 4. Üç persona

Kılavuz personaları AI'ye ürettirip AI'nin gerçek dışı en az 2 varsayımını bulmanı ve düzeltmeni istiyor. Rapor 1'deki personaların varsa onları kullan. Aşağıdakiler, uygulamanın son hâlindeki hedef kitleden ([tanıtım planı](../h5/tanitim-plani.md#hedef-kitle)) yola çıkan **AI taslağıdır** (20.12.2026). Gerçek dışı varsayım sütununu kendi gözleminle ya da 3 kısa görüşmeyle doldur.

| Persona | Kim | Bu kişi uygulamayı neden kullanır? | AI'nin gerçek dışı varsayımı → düzeltmem |
|---|---|---|---|
| **Zeynep, 2. sınıf öğrencisi** | Yurtta kalıyor, dersleri arasında 50 dakikalık öğle arası var, aylık bütçesi sınırlı | Gitmeden önce menüye ve en sakin 20 dakikaya bakmak; ücreti ve bakiyesini görmek | [doldur] |
| **Mehmet Bey, idari personel** | Öğle arası sabit saatte, menüyü bölümdeki iş arkadaşlarıyla paylaşıyor | Personel ücretini ve haftalık menüyü görmek, günün menüsünü gruba paylaşmak | [doldur] |
| **Elif, çölyak hastası öğrenci** | Glutensiz beslenmek zorunda, yemekhanede her gün soru soruyor | Gluten içeren yemeklerde uyarı görmek; bilgi yoksa bunu açıkça bilmek | [doldur] |

Örnek: AI ilk taslakta "öğrenciler menüyü üniversitenin web sitesinden her gün kontrol ediyor" diye varsayabilir. Bunun gerçekte doğru olup olmadığını kendin sor ve yaz.

## 5. AI ile 20 fikir: AI önerisi / benim değişikliğim / neden

| AI önerisi | Benim değişikliğim | Neden değiştirdim |
|---|---|---|
| [doldur: 1. haftada AI'nin önerdiği fikir] | [doldur] | [doldur] |

Kılavuz uyarısı: değişiklik sütunu boş ya da "daha iyi yaptım" gibi genel olursa rapor eksik sayılır.

## 6. Kişisel kısıt ve kullanım planı

**Hocanın atadığı kısıt:** Kullanıcı uygulamayı açmadan, telefonunun ana ekranına bir widget ekleyip bugünün yemeğini, kalorisini, öğrenci/personel ücretini ve anlık yoğunluğu tek bakışta görecek. Widget veriyi doğrudan Room veritabanından okuyacak; widget'a dokununca uygulamanın ilgili ekranı (Bugün) açılacak. Menü veya yoğunluk değişince widget güncellenecek.

**Kullanım planı (paragraf):** Uygulamanın verisi sunucuya değil cihazdaki Room veritabanına konacak; böylece widget uygulama hiç açılmamışken bile veriyi okuyabilir ve internetsiz çalışır. Ana ekrandaki "Bugünün Menüsü" widget'ı yemek adlarını, toplam kaloriyi, öğrenci ve personel ücretini ve o anki yoğunluğu gösterecek; dokununca uygulama Bugün ekranında açılacak. Yetkili menüyü ya da yoğunluk bilgisini değiştirdiğinde widget'a güncelleme isteği gönderilecek; ayrıca saat ilerledikçe yoğunluğun değişmesi için düzenli yenilenecek.

Bu planın nasıl gerçekleştiği: [README "Kişisel kısıt" bölümü](../README.md#kişisel-kısıt-ana-ekran-widgetı).

## 7. Git deposu ve ilk commit

- Depo: https://github.com/Erentalhaokan/YemekhaneApp
- README'deki problem tanımı: [README "Problem"](../README.md#problem)
- İlk commit: [`7a69396`](https://github.com/Erentalhaokan/YemekhaneApp/commit/7a69396) (03.12.2026).

**Dürüst not:** Kılavuz depoyu ilk gün açmayı istiyor. Bu projede GitHub deposu 3. haftada açıldı; 1. ve 2. haftalarda commit yok. [doldur: o haftalarda kodu/tasarımı nerede tuttuğunu ve neden geç açtığını kendin yaz.]

## 8. AI günlüğü (en az 3 satır)

1. hafta satırları [AI günlüğünde](../h5/ai-gunlugu.md) "Hafta 1" olarak eklenecek: [doldur: persona üretimi, 20 fikir, problem cümlesi için AI'ye ne verdin, ne aldın, ne değiştirdin].

## 9. Kontrol listesi (Rapor 1'de olması gerekenler)

- [ ] Kâğıt tasarımının fotoğrafı (AI'siz): bölüm 3, [doldur]
- [x] Problem cümlesi ve hedef kullanıcı grubu: bölüm 2 (cümleyi teyit et)
- [ ] 3 persona + AI'nin gerçek dışı varsayımları ve düzeltmeler: bölüm 4, düzeltme sütunu [doldur]
- [ ] AI önerisi / benim değişikliğim / neden tablosu: bölüm 5, [doldur]
- [x] Kişisel kısıt ve kullanım planı: bölüm 6
- [x] Git deposu bağlantısı ve ilk commit: bölüm 7 (geç açıldığı not edildi)
- [ ] AI günlüğü en az 3 satır: bölüm 8, [doldur]
