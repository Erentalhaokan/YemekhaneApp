# Haftalık Rapor – Hafta 6 (kapanış raporu)

> Hocaya gönderilen PDF sürümü öğrenci numarasını da içerir; bu dosya aynı içeriğin depodaki hâlidir. Rapor 1.0'ı anlatır; teslimden sonra hocanın güvenlik notları için hazırlanan 1.1: [guvenlik.md](guvenlik.md).

**Öğrenci:** Eren Talha Okan **Proje:** YemekhaneApp (Muş Alparslan Üniversitesi yemekhanesi) **Tarih:** 25.12.2026

## 1. Bu hafta hedefim neydi?

Kodu 1.0 (versionCode 4) sürümünde dondurmak, final teslim paketini tamamlamak, son imzalı sürümü Play kapalı testine yüklemek ve final oturumuna hazırlanmak.

## 2. Ne tamamladım?

- Final paketi kontrol listesi: [h6/README.md](README.md)
- Mimari diyagramın son hâli: [mimari.md](mimari.md)
- README'ye kurulum ve kişisel kısıt bölümü: [README](../README.md)
- AI günlüğüne "AI hataları" bölümü (6 hata, önce/sonra kod, commit ve test): [ai-gunlugu.md](../h5/ai-gunlugu.md#ai-hataları)
- Prova: uçak modunda uygulama ve release sürümü denendi: [kanıtlar](kanit/)
- Kılavuza göre 1–6. haftaların eksik kontrolü: Rapor 1–5 belgeleri ([h1](../h1/README.md)–[h4](../h4/README.md), [rapor-5](../h5/rapor-5.md)), 1.0 ile yeniden çekilen mağaza görüntüleri, simge ve öne çıkan grafik, önem sıralı hata listesi, ekran döndürme senaryosu (S15), gelir modeli ve 4 haftalık içerik takvimi; gizlilik politikası 1.0'a göre güncellendi
- Son kontrolde bulunan 2 hata düzeltildi (kod donmasından sonra yalnızca hata düzeltmesi, [CHANGELOG](../CHANGELOG.md) "Düzeltildi"): Haftalık Menü hafta sonu geçen haftayı gösteriyordu; Android 7'de bildirim ayarları düğmesi çökebilirdi. Sonra 38 birim ve 25 cihaz testi geçti, lint 0 hata
- Son imzalı AAB Play Console'da kapalı test (Alpha) kanalına yüklendi: 1.0 (versionCode 4), 22.12.2026 01:13'te test kullanıcılarına sunuldu; kanal etkin. Önceki sürüm 0.4-beta (versionCode 3) aynı kanaldaydı
- Commit bağlantıları: [`6c3499a`](https://github.com/Erentalhaokan/YemekhaneApp/commit/6c3499a) (20.12, kodun 1.0'da dondurulması ve 6. hafta paketi), [`3e3bd9b`](https://github.com/Erentalhaokan/YemekhaneApp/commit/3e3bd9b) (21.12, Rapor 1–5 ve 1.0 mağaza görselleri), [`fad43e8`](https://github.com/Erentalhaokan/YemekhaneApp/commit/fad43e8) (21.12, iki hata düzeltmesi)

## 3. Zorunlu kanıtlar (Rapor 6 listesi)

- [ ] Final paketinin kontrol listesi, hepsi işaretli: [README.md](README.md). İmzalı AAB ve Play yüklemesi tamam; gerçek cihazda imzalı APK ve 1–4. haftaların AI günlüğü satırları işaretlenince tamamlanır
- [x] 6 haftanın 1 sayfalık özeti: bölüm 4
- [x] AI kullanım özeti: bölüm 5
- [x] Son sürümün Play Console ekran görüntüsü: bölüm 9
- [x] "Yeniden yapsaydım neyi farklı yapardım?": bölüm 6
- [ ] Change Request sonuç notu: oturumdan sonra 24 saat içinde ([şablon](savunma-hazirligi.md#change-request-sonuç-notu-oturumdan-sonra-24-saat-içinde))

## 4. Altı haftanın özeti: en büyük 3 karar

1. **Sunucusuz, yerel Room veritabanı.** Firebase ve REST API yerine Room seçildi; kişisel kısıt (ana ekran widget'ı veriyi doğrudan Room'dan okusun) ve internetsiz çalışma bunu gerektirdi. Bedeli: yetkilinin düzenlemesi yalnızca kendi cihazında görünür. ([mimari.md](mimari.md#neden-room-üç-mimari-karşılaştırması))
2. **Yoğunluk ölçüm değil, tahmin.** Başta giriş/çıkış sayacı vardı. Hocanın isteğiyle 11:00–14:00 arası 20 dakikalık dilimlerin yüzdesine geçildi. Gerçek ölçüm olmadığı için değerler her yerde "tahmini" etiketlidir ve yetkili tarafından düzenlenir; eski sayaç tablosu veritabanı geçişiyle (2→3) kaldırıldı. (`3c1fee9`, `4cd246a`)
3. **Gerçek kampüs verisine uymak.** Yemek başı fiyat yerine tek menü ücreti (2026: öğrenci 40 ₺); bakiye yalnızca öğrenci girişinden sonra; hafta sonu boş ekran yerine sıradaki iş günü. Kaynak: geliştiricinin kendi yemekhane deneyimi. (`a905fff`, `787a178`, `3b48358`)

Dürüst not: Git deposu ilk gün değil 3. haftada açıldı (ilk commit 03.12.2026). 3. ve 4. haftalarda haftada 3 commit kuralı tutturulamadı (birer commit); işlerin çoğu 5. haftada gönderildi. Nedeni: ilk iki haftayı problem tanımı, personalar ve kâğıt tasarımıyla geçirdim; kod yazmaya 3. haftada başlayınca depoyu açtım. Bu yüzden 1. ve 2. haftanın commit'i yok.

## 5. AI kullanım özeti

- **Toplam günlük satırı:** 27 (5. haftada 21, 6. haftada 4; 3. ve 4. haftada birer satır; 1–2. haftalar boş). Kaynak: [ai-gunlugu.md](../h5/ai-gunlugu.md#haftalara-göre-satır-sayısı)
- **AI'nin yanlış olduğu 3 durum** (tamamı ve önce/sonra kodu günlükte):
  1. Hafta sonu düzeltmesini yalnızca Bugün ekranına uyguladı; widget hafta sonu menüyü ve yoğunluğu gizledi (`TodayWidgetProvider.buildViews`, `a6457f2`).
  2. Aynı eksik Menü Yönetimi'nde: yetkili hafta sonu hiçbir şeyi değiştiremiyordu (`MenuManagementFragment.selectedDate`, `d4b2237`).
  3. Öğrenci girişinin işlevsiz olduğunu incelemelerinde bulamadı; bakiye girişsiz görünüyordu (`AccountFragment.renderSession`, `787a178`).
- **AI'nin en çok yardım ettiği yer:** hata ayıklama ve emülatör. Emülatörü kurdu; açılmayan emülatörün nedenini çökme dökümünden bulup bozuk hızlı açılış kaydını sildi. Emülatörün saatini cumartesiye alıp ekranları gezerek hafta sonu hatalarını (Bugün, widget, Menü Yönetimi, Haftalık Menü) yakaladı; mağaza ekran görüntülerini de otomatik çekti.

## 6. Yeniden yapsaydım neyi farklı yapardım?

Git deposunu ilk hafta açar, her haftayı küçük commit'lerle kaydederdim; 3. ve 4. haftada birer commit kalması süreci göstermeyi zorlaştırdı. Hafta sonu gibi "menü olmayan gün" durumunu tasarımın başında düşünür, tarih hesabını tek bir yerde toplardım; aynı eksik dört ekranda ayrı ayrı hata olarak çıktı. Gerçek cihaz testine son haftayı beklemeden başlar, Android 7 gibi eski sürümleri de denerdim. Ekranların veritabanını doğrudan çağırması yerine ViewModel kullanırdım; döndürme ve test daha kolay olurdu.

## 7. Gelecek plan

1. Kapalı testi en az 14 gün sürdürmek, testçi geri bildirimine göre hataları düzeltmek ve Play'in testçi şartı karşılanınca üretime çıkmak.
2. Menüyü ortak hâle getirmek: yetkilinin düzenlemesi şu an yalnızca kendi cihazında görünüyor; küçük bir sunucu ya da senkronizasyonla bütün öğrencilere ulaştırmak.
3. Yoğunluğu tahminden ölçüme yaklaştırmak: kart okuyucu ya da turnike verisiyle 20 dakikalık dilimlerin yüzdelerini güncellemek.

## 8. Hocadan beklentim / karar vermem gereken nokta

Personel ücreti (80 ₺) tahmindir; doğru tutarı teyit etmek istiyorum. Ayrıca Play'in kapalı test şartı (testçilerin 14 gün yüklü tutması) ders süresini aşıyor; final değerlendirmesinde kapalı testin hangi aşamasının yeterli sayılacağını öğrenmek istiyorum.

## 9. Mağaza / pazarlama adımı

Son imzalı sürüm (1.0, versionCode 4) kapalı test (Alpha) kanalında: 22.12.2026'dan beri belirli test kullanıcıları tarafından kullanılabilir, kanal etkin (1 ülke/bölge). Testçiler güncellemeyi Play Store'dan alır. Sürüm notu: [magaza-kaydi.md](../h5/magaza-kaydi.md).

![Play Console, Kapalı test – Alpha: son sürüm 4 (1.0), 22 Ara 01:13'te kullanıma sunuldu](kanit/play-kapali-test-1.0.png)

*Play Console · Kapalı test – Alpha · ekran görüntüsü 25.12.2026*
