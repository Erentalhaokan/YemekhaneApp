# Testçi geri bildirimi

Kapalı testte toplanan geri bildirimler ve bunlara göre yapılan düzeltmeler bu belgede tutulur. Testçilerin adı ve e-postası **yazılmaz**; "Testçi 1, 2…" diye anılır. E-posta listesi yalnızca Play Console'da durur.

## Süreç

1. **Play Console → Test ve yayın → Kapalı test (Alpha)**'da imzalı AAB yüklenir, sürüm yayına alınır.
2. **Testçiler** sekmesinde e-posta listesi oluşturulur; **opt-in bağlantısı** kopyalanır.
3. Testçilere aşağıdaki mesaj gönderilir. Testçi bağlantıdan "Test kullanıcısı ol"a basıp uygulamayı Play Store'dan kurar.
4. Testçiler en az 14 gün uygulamayı yüklü tutar ([teyit et]: yeni kişisel geliştirici hesaplarında üretime çıkmak için Play, en az 12 testçinin 14 gün boyunca kapalı testte kalmasını şart koşuyor; güncel sayı Play Console'daki "Üretime erişim" kartından kontrol edilir).
5. 3.–7. günler arasında anket gönderilir; yanıtlar aşağıdaki tabloya işlenir.
6. Her bulgu, öncelik verilerek "Bulgular ve düzeltmeler" tablosuna yazılır; düzeltmenin commit'i bağlanır ve düzeltilmiş sürüm aynı kanala yüklenir.

## Testçilere gönderilecek mesaj

```text
Merhaba! Kampüs yemekhanesi için geliştirdiğim "Yemekhane" uygulamasının kapalı testine katılır mısın?

1) Bu bağlantıyı aç ve "Test kullanıcısı ol"a bas: [opt-in bağlantısı]
2) Uygulamayı Play Store'dan kur ve en az 14 gün silme.
3) Birkaç gün kullandıktan sonra 3 dakikalık anketi doldur: [anket bağlantısı]

Özellikle şunları denemeni isterim: Bugün ekranı, Favoriler, Ayarlar'dan alerjen seçimi, günün menüsü bildirimi ve ana ekran widget'ı.
Bir sorun görürsen ekran görüntüsüyle bana yazabilirsin. Teşekkürler!
```

## Anket soruları

Google Forms gibi bir araçla hazırlanır. Ad ve e-posta sorulmaz.

| No | Soru | Yanıt türü |
|---|---|---|
| A1 | Telefonunun markası, modeli ve Android sürümü | Kısa metin |
| A2 | Uygulamayı ilk açtığında bugünün menüsünü bulmak ne kadar kolaydı? | 1–5 |
| A3 | Menü, kalori ve ücret bilgileri anlaşılır mı? | 1–5 |
| A4 | Favorileri kullandın mı? Kullandıysan ne kadar işine yaradı? | Kullanmadım / 1–5 |
| A5 | Alerjen uyarıları anlaşılır mı? "Alerjen bilgisi mevcut değil" yazısı kafa karıştırdı mı? | 1–5 + açık uçlu |
| A6 | Günün menüsü bildirimi ayarladığın saatte geldi mi? | Evet / Geç geldi (yaklaşık kaç dk) / Gelmedi / Açmadım |
| A7 | Ana ekran widget'ını ekledin mi? Doğru göründü mü? | Eklemedim / Evet / Sorun vardı (açıkla) |
| A8 | Uygulama hiç kapandı, dondu veya bir ekran bozuk göründü mü? | Hayır / Evet (açıkla) |
| A9 | Uygulamayı bir arkadaşına önerir misin? | 0–10 |
| A10 | En çok neyi beğendin, neyi değiştirirdin? | Açık uçlu |

## Yanıtlar

| Testçi | Cihaz ve Android (A1) | A2 | A3 | A4 | A5 | A6 | A7 | A8 | A9 | Yorum (A10) |
|---|---|---|---|---|---|---|---|---|---|---|
| Testçi 1 | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] |
| Testçi 2 | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] |
| Testçi 3 | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] |

Gerektikçe satır eklenir. Özet (tüm yanıtlar girildikten sonra):

| Ölçüt | Değer |
|---|---|
| Yanıt sayısı | [doldur] |
| Ortalama kullanım kolaylığı (A2) | [doldur] |
| Bildirim sorunu bildiren testçi (A6) | [doldur] |
| Ortalama öneri puanı (A9) | [doldur] |
| Play Console'daki çökme / ANR sayısı | [doldur] |

## Bulgular ve düzeltmeler

| No | Kaynak (testçi / anket sorusu) | Bulgu | Öncelik | Karar | Düzeltme (commit) | Düzeltilen sürüm |
|---|---|---|---|---|---|---|
| G1 | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] | [doldur] |

Öncelik: **Kritik** (çökme, yanlış bilgi, veri kaybı) → hemen düzeltilir; **Yüksek** (özellik çalışmıyor) → sonraki sürümde; **Düşük** (görünüm, öneri) → yol haritasına yazılır. Düzeltilmeyecek bulgular için "Karar" sütununa nedeni yazılır.
