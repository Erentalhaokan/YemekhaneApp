# H2 · UI/UX tasarımı ve teknik mimari (Rapor 2)

> Kılavuzdaki Rapor 2 şablonu. Ekran akışı, ekran listesi, mimari ve veri modeli uygulamanın **son hâlinden** (1.0) çıkarılmıştır ve kodla birebir örtüşür. 2. haftada çizdiğin özgün wireframe'ler ve o haftanın commit'leri senin elindedir: `[doldur]` alanlarına onları koy.

**Öğrenci:** [doldur] **No:** [doldur] **Proje:** YemekhaneApp **Tarih:** 2. hafta (23–29.11.2026 [teyit et])

## 1. Bu hafta hedefim neydi?

Kod yazmadan önce uygulamanın ekranlarını, ekranlar arası akışı ve teknik mimarisini belirlemek; Firebase, REST API ve Room'u karşılaştırıp birini seçmek.

## 2. Ekran akışı (oklarla)

Kaynak: [`nav_graph.xml`](../app/src/main/res/navigation/nav_graph.xml), `AccountFragment`, `HomeFragment`, `TodayWidgetProvider`, `Notifier`.

```mermaid
flowchart LR
    W["Ana ekran widget'ı<br/>Bugünün Menüsü"] -->|dokun| H
    N1["Bildirim: günün menüsü /<br/>yemekhane sakinleşiyor"] -->|dokun| H
    N2["Bildirim: favori yemek<br/>menüde"] -->|dokun| F

    subgraph Alt menü
        H["Bugün"] <--> WK["Haftalık Menü"]
        WK <--> F["Favoriler"]
        F <--> A["Hesabım"]
    end

    H -->|dişli| S["Ayarlar<br/>dil · bildirim · alerjen"]
    H -->|paylaş| SH["Android paylaşım sayfası"]
    H -->|Puan ver| R["Puan penceresi 1–5"]
    WK -->|Puan ver| R
    A -->|Öğrenci Girişi| LS["Öğrenci girişi"]
    LS -->|2026001 / 1234| AS["Hesabım: bakiye<br/>ve son işlemler"]
    AS -->|Bakiye Yükle| T["Yükleme penceresi<br/>100 / 200 ₺"]
    A -->|Yetkili Girişi| LP["Yetkili girişi"]
    LP -->|1001 / 4321| AP["Hesabım: yetkili"]
    AP -->|Menü Yönetimi| M["Menü Yönetimi<br/>menü · alerjen · ücret · yoğunluk tahmini"]
```

Ayarlar, giriş ekranları ve Menü Yönetimi açıkken alt menü gizlenir (`MainActivity`, `hiddenNavDestinations`).

## 3. Wireframe (en az 5 ekran)

[doldur: 2. haftada Figma / Canva / kâğıtta çizdiğin wireframe'leri `h2/wireframe/` klasörüne koy ve buraya bağla.]

Aşağıdaki tel kafesler son uygulamadan çıkarılmıştır. Gerçek görünüm için sağdaki ekran görüntülerine bakın.

```
┌─ Bugün ─────────────────┐  ┌─ Haftalık Menü ─────────┐  ┌─ Favoriler ─────────────┐
│ 21 ARALIK 2026  [⇪] [⚙] │  │ 21 ARALIK – 25 ARALIK   │  │ 2 FAVORİ · 2'si MENÜDE  │
│ Pazartesi               │  │ ♥ Bu hafta 2 favorin var│  │ Favori yemekler         │
│ [i] Hizmet 11:00–14:00  │  │ ★ Bu hafta sevdiklerin  │  │ ┌─────────────────────┐ │
│ ┌ Bugünün menüsü ─────┐ │  │ ┌ Pazartesi  [Bugün] ─┐ │  │ │ Mercimek Çorbası  ♥ │ │
│ │ ÇORBA  ad  kcal   ♥ │ │  │ │ yemek satırları ×4  │ │  │ │ Bu hafta: Pazartesi │ │
│ │ Puan ver            │ │  │ └─────────────────────┘ │  │ └─────────────────────┘ │
│ │ … ×4                │ │  │ ┌ Salı ───────────────┐ │  │ ┌─────────────────────┐ │
│ │ [kcal][öğr ₺][prs ₺]│ │  │ │ …                   │ │  │ │ Tavuk Sote        ♥ │ │
│ └─────────────────────┘ │  │ └─────────────────────┘ │  │ └─────────────────────┘ │
│ ┌ Yoğunluk ───────────┐ │  │                         │  │                         │
│ │ (%90) Yoğun  dilim  │ │  │                         │  │                         │
│ │ ▁▂▅█▇▆▄▂▁ 11–14     │ │  │                         │  │                         │
│ └─────────────────────┘ │  │                         │  │                         │
│ [Bugün][Haftalık][♥][👤]│  │ [Bugün][Haftalık][♥][👤]│  │ [Bugün][Haftalık][♥][👤]│
└─────────────────────────┘  └─────────────────────────┘  └─────────────────────────┘
┌─ Hesabım (öğrenci) ─────┐  ┌─ Menü Yönetimi ─────────┐  ┌─ Widget (4×2) ──────────┐
│ Hesabım                 │  │ ← Geri                  │  │ [BUGÜN] Pazartesi 21 Ara│
│ ┌ BAKİYENİZ ──────────┐ │  │ [Tarih: 21 Aralık 2026] │  │ Mercimek · Tavuk · …    │
│ │ Öğrenci No: 2026001 │ │  │ Düzenlenecek yemek [▾]  │  │ [740 kcal][40 ₺][80 ₺]  │
│ │ 120,00 ₺            │ │  │ [Yemek adı        ]     │  │ ● Yoğun %90 ▬▬▬▬▬ 12:00 │
│ │ [Bakiye Yükle]      │ │  │ [Kategori] [Kalori]     │  └─────────────────────────┘
│ └─────────────────────┘ │  │ [✓] Alerjen doğrulandı  │
│ [Çıkış Yap]             │  │ (çipler ×14) [Kaydet]   │
│ Son İşlemler            │  │ Menü ücreti [40][80]    │
│ Öğlen Yemeği   -40 ₺    │  │ Yoğunluk tahmini ×9     │
└─────────────────────────┘  └─────────────────────────┘
```

| Ekran | Ekran görüntüsü (1.0) |
|---|---|
| Bugün | [1-bugun.png](../ekran-goruntuleri/1-bugun.png), yoğunluk kartı: [2-yogunluk.png](../ekran-goruntuleri/2-yogunluk.png) |
| Haftalık Menü | [3-haftalik-menu.png](../ekran-goruntuleri/3-haftalik-menu.png) |
| Favoriler | [4-favoriler.png](../ekran-goruntuleri/4-favoriler.png) |
| Hesabım (öğrenci) | [5-hesabim-ogrenci.png](../ekran-goruntuleri/5-hesabim-ogrenci.png) |
| Ayarlar | [6-ayarlar.png](../ekran-goruntuleri/6-ayarlar.png), [7-ayarlar-alerjen.png](../ekran-goruntuleri/7-ayarlar-alerjen.png) |
| Menü Yönetimi | [../h4/kanit/dondurme-menu-yonetimi.png](../h4/kanit/dondurme-menu-yonetimi.png) |
| Widget | [8-widget.png](../ekran-goruntuleri/8-widget.png) |

## 4. Rakip incelemesi (2 uygulama)

Play Store'da "üniversite yemekhane menü" aramasında (21.12.2026) çıkan iki benzer uygulama. Bilgiler arama sonucundaki mağaza özetinden alındı; mağaza sayfaları otomatik okunamadı (404). **[teyit et]** Play Store'da iki sayfayı açıp ad, açıklama ve ekran görüntülerini kendin kontrol et, yükleme sayısı ve puanı ekle.

| | Yemekhanemiz Ankara Üni. | ÇÜ Yemekhane (Çukurova Üniversitesi) |
|---|---|---|
| Bağlantı | [Play](https://play.google.com/store/apps/details?id=com.yemekhanemiz.ankaraUni) | [Play](https://play.google.com/store/apps/details?id=com.canerk.cukurovayemekhane) |
| Ne sunuyor | Günlük ve aylık menü, günlük menü bildirimi | Günlük menü, menü bildirimi |
| Çevrimdışı | Menü listesi ayda bir internete bağlanınca indirilir, sonra internetsiz çalışır | İlk açılıştan sonra internetsiz çalışır |
| Diğer | [teyit et: kalori, ücret, alerjen, widget var mı?] | Reklamsız, ücretsiz; üniversitenin izniyle yapılmış bireysel proje olarak tanıtılıyor |
| Yükleme / puan | [teyit et] | [teyit et] |
| Ekran görüntüleri | [teyit et] | [teyit et] |

**Farkımız (tek cümle):** Yemekhane, menüyü yalnızca listelemekle kalmayıp kaloriyi, öğrenci ve personel ücretini ve 20 dakikalık dilimlerin tahmini yoğunluğunu uygulamayı açmadan ana ekran widget'ında tek bakışta gösterir.

Daha geniş tür karşılaştırması: [ASO "Benzer uygulamalarla karşılaştırma"](../h5/aso.md#benzer-uygulamalarla-karşılaştırma).

## 5. Mimari diyagram

[Mimari diyagram ve katmanlar](../h6/mimari.md): Arayüz (fragment'lar, widget) → depo (`MenuRepository`, `UserPreferences`) → Room / SharedPreferences. Ayrı ViewModel katmanı yoktur; nedeni ve bedeli aynı belgede yazılıdır.

## 6. Üç mimari karşılaştırması ve gerekçe

[Firebase / REST API / Room tablosu](../h6/mimari.md#neden-room-üç-mimari-karşılaştırması). Seçilmeyen iki seçeneğin dezavantajı tabloda yazılıdır. Seçim: **Room**, çünkü kişisel kısıt widget'ın veriyi doğrudan Room'dan okumasını ve internetsiz çalışmayı gerektiriyor. Bedeli: yetkilinin düzenlemesi yalnızca kendi cihazında görünür.

## 7. Veri modeli (hangi veri, nerede, kim erişir)

[Veri modeli tablosu](../h6/mimari.md#veri-modeli): `meals` tablosu (Room, sürüm 3), menü ücreti, dilim tahminleri, favoriler, puanlar, alerjenler, dil ve demo oturumu (SharedPreferences), bakiye (bellekte). Hiçbir veri cihazdan çıkmaz.

## 8. Açılış ekranı ve commit'ler

- Açılış ekranı (Bugün, 1.0): [1-bugun.png](../ekran-goruntuleri/1-bugun.png). [doldur: 2. haftadaki iskeletin ekran görüntüsü varsa ekle]
- Hafta içi commit'ler (en az 3): **yok.** Depo 3. haftada açıldı (ilk commit `7a69396`, 03.12.2026). [doldur: açıklaman]

## 9. AI günlüğü (bu haftanın en az 3 satırı)

[doldur: 2. hafta satırları (wireframe, mimari karşılaştırma, veri modeli için AI kullanımı) [AI günlüğüne](../h5/ai-gunlugu.md) "Hafta 2" olarak eklenecek.] 21.12.2026'da bu belgeyi derleyen AI kaydı günlükte 6. hafta satırıdır.

## 10. Kontrol listesi (Rapor 2'de olması gerekenler)

- [x] Ekran akışı (oklarla) ve en az 5 ekran: bölüm 2–3 (özgün 2. hafta çizimleri [doldur])
- [ ] 2 rakip uygulamanın incelemesi ve farkın tek cümlesi: bölüm 4, mağaza sayfaları [teyit et]
- [x] Mimari diyagram: bölüm 5
- [x] 3 mimari karşılaştırma tablosu ve gerekçe: bölüm 6
- [x] Veri modeli: bölüm 7
- [ ] Açılış ekranı ve en az 3 commit: ekran var; o haftanın commit'i yok (bölüm 8)
- [ ] AI günlüğü en az 3 satır: bölüm 9, [doldur]
