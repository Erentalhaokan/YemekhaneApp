# Haftalık Rapor – Hafta 6 (kapanış raporu) · taslak

> Bu bir taslaktır. Depodan doğrulanabilen gerçekler doldurulmuştur. `[doldur]` alanları kişisel değerlendirmedir ve senin cümlelerinle yazılmalıdır. Kılavuz, kodu ve raporu savunmada açıklayabilmeni bekliyor. Teslimden önce her cümleyi kendi sözlerine çevir; rapor en fazla 2 sayfa olmalı.

**Öğrenci:** [doldur] **No:** [doldur] **Proje:** YemekhaneApp (Muş Alparslan Üniversitesi yemekhanesi) **Tarih:** [doldur]

## 1. Bu hafta hedefim neydi?

Kodu 1.0 (versionCode 4) sürümünde dondurmak, final teslim paketini tamamlamak, son imzalı sürümü iç teste yüklemek ve final oturumuna hazırlanmak.

## 2. Ne tamamladım?

- Final paketi kontrol listesi: [h6/README.md](README.md)
- Mimari diyagramın son hâli: [mimari.md](mimari.md)
- README'ye kurulum ve kişisel kısıt bölümü: [README](../README.md)
- AI günlüğüne "AI hataları" bölümü (6 hata, önce/sonra kod, commit ve test): [ai-gunlugu.md](../h5/ai-gunlugu.md#ai-hataları)
- Prova: uçak modunda uygulama ve release sürümü denendi: [kanıtlar](kanit/)
- Kılavuza göre 1–6. haftaların eksik kontrolü: Rapor 1–5 belgeleri ([h1](../h1/README.md)–[h4](../h4/README.md), [rapor-5](../h5/rapor-5.md)), 1.0 ile yeniden çekilen mağaza görüntüleri, simge ve öne çıkan grafik, önem sıralı hata listesi, ekran döndürme senaryosu (S15), gelir modeli ve 4 haftalık içerik takvimi; gizlilik politikası 1.0'a göre güncellendi
- Son kontrolde bulunan 2 hata düzeltildi (yalnızca hata düzeltmesi, CHANGELOG "Düzeltildi"): Haftalık Menü hafta sonu geçen haftayı gösteriyordu; Android 7'de bildirim ayarları düğmesi çökebilirdi. Sonra 38 birim ve 25 cihaz testi geçti, lint 0 hata
- Son imzalı AAB'nin Play iç testine yüklenmesi: [doldur: tarih ve ekran görüntüsü]
- Commit bağlantıları: [doldur: bu haftanın commit'leri, `git log --since=2026-12-21`]

## 3. Zorunlu kanıtlar (Rapor 6 listesi)

- [ ] Final paketinin kontrol listesi, hepsi işaretli: [README.md](README.md). İmzalı APK/AAB ve Play ekran görüntüsü işaretlenince tamamlanır
- [x] 6 haftanın 1 sayfalık özeti: aşağıda, bölüm 4
- [x] AI kullanım özeti: aşağıda, bölüm 5
- [ ] Son sürümün Play Console ekran görüntüsü: [doldur]
- [ ] "Yeniden yapsaydım neyi farklı yapardım?": bölüm 6, [doldur]
- [ ] Change Request sonuç notu: oturumdan sonra 24 saat içinde ([şablon](savunma-hazirligi.md#change-request-sonuç-notu-oturumdan-sonra-24-saat-içinde))

## 4. Altı haftanın özeti: en büyük 3 karar

Gerçekler depodan alınmıştır. "Neden" cümlelerini kendi düşüncenle yeniden yaz.

1. **Sunucusuz, yerel Room veritabanı.** Firebase ve REST API yerine Room seçildi; kişisel kısıt (ana ekran widget'ı veriyi doğrudan Room'dan okusun) ve internetsiz çalışma bunu gerektirdi. Bedeli: yetkilinin düzenlemesi yalnızca kendi cihazında görünür. ([mimari.md](mimari.md#neden-room-üç-mimari-karşılaştırması))
2. **Yoğunluk ölçüm değil, tahmin.** Başta giriş/çıkış sayacı vardı. Hocanın isteğiyle 11:00–14:00 arası 20 dakikalık dilimlerin yüzdesine geçildi. Gerçek ölçüm olmadığı için değerler her yerde "tahmini" etiketlidir ve yetkili tarafından düzenlenir; eski sayaç tablosu veritabanı geçişiyle (2→3) kaldırıldı. (`3c1fee9`, `4cd246a`)
3. **Gerçek kampüs verisine uymak.** Yemek başı fiyat yerine tek menü ücreti (2026: öğrenci 40 ₺); bakiye yalnızca öğrenci girişinden sonra; hafta sonu boş ekran yerine sıradaki iş günü. Kaynak: geliştiricinin kendi yemekhane deneyimi. (`a905fff`, `787a178`, `3b48358`)

Dürüst not: Git deposu ilk gün değil 3. haftada açıldı (ilk commit 03.12.2026). 3. ve 4. haftalarda haftada 3 commit kuralı tutturulamadı (birer commit); işlerin çoğu 5. haftada gönderildi. [doldur: nedenini kendin açıkla]

## 5. AI kullanım özeti

- **Toplam günlük satırı:** 26 (5. haftada 21, 6. haftada 3; 3. ve 4. haftada birer satır ve içerikleri `[teyit et]`; 1–2. haftalar boş). Kaynak: [ai-gunlugu.md](../h5/ai-gunlugu.md#haftalara-göre-satır-sayısı)
- **AI'nin yanlış olduğu 3 durum** (tamamı ve önce/sonra kodu günlükte):
  1. Hafta sonu düzeltmesini yalnızca Bugün ekranına uyguladı; widget hafta sonu menüyü ve yoğunluğu gizledi (`TodayWidgetProvider.buildViews`, `a6457f2`).
  2. Aynı eksik Menü Yönetimi'nde: yetkili hafta sonu hiçbir şeyi değiştiremiyordu (`MenuManagementFragment.selectedDate`, `d4b2237`).
  3. Öğrenci girişinin işlevsiz olduğunu incelemelerinde bulamadı; bakiye girişsiz görünüyordu (`AccountFragment.renderSession`, `787a178`).
- **AI'nin en çok yardım ettiği yer:** [doldur: kendi görüşün. Günlükteki adaylar: test yazma (önce başarısız olan testler), emülatör kurulumu ve otomasyonu, İngilizce çeviri]

## 6. Yeniden yapsaydım neyi farklı yapardım? (3–5 cümle)

[doldur]

Kendi cevabın için günlükten çıkan gerçekler (kopyalama, kendi sözünle yaz): Git'in geç açılması; gerçek cihaz testinin son haftaya kalması; hafta sonu gibi "menü olmayan gün" durumunun baştan düşünülmemesi; ekranların ViewModel olmadan doğrudan depoyu çağırması.

## 7. Gelecek plan (en fazla 3 madde)

1. [doldur]
2. [doldur]
3. [doldur]

## 8. Hocadan beklentim / karar vermem gereken nokta

[doldur: ör. kapalı test süresi, personel ücretinin teyidi]

## 9. Mağaza / pazarlama adımı

Son imzalı sürüm (1.0, versionCode 4) iç test kanalına: [doldur]. Sürüm notu: [magaza-kaydi.md](../h5/magaza-kaydi.md).
