# Güvenlik (sürüm 1.1)

Ders hocasının 1.0 için yazdığı üç güvenlik notu ve 1.1'de her birinin karşılığı. 1.0 tamamen cihazda çalışıyordu: yetkili kontrolü, bakiye ve veritabanı telefonun kendisine güveniyordu.

| Not | 1.0'da | 1.1'de |
|---|---|---|
| **Yetkilendirme** güvenilir bir sunucuda denetlenmeli | Numara ve şifre uygulama kodunda yazılıydı, rol telefondaki bir dosyadan okunuyordu | Kimlik Firebase Authentication'da, rol istemcinin yazamadığı sunucu kaydında. Her yazmayı sunucu kuralları denetler |
| **Bakiye** sunucuda doğrulanmalı | Bakiye telefonun belleğindeydi, "yükle" doğrudan artırıyordu | Bakiye sunucuda. Öğrenci yalnızca talep açar; bakiye ancak yetkili onayıyla, talep tutarı kadar artar |
| **Room veritabanı** şifreli olmalı, anahtar kodda durmamalı | Düz SQLite dosyası | SQLCipher (AES-256). Anahtar her cihazda rastgele üretilir ve Android Keystore ile korunur |

Widget kısıtı değişmedi: widget veriyi yine doğrudan (artık şifreli) Room'dan okur ve internetsiz çalışır.

## Güven sınırı

```mermaid
flowchart LR
    subgraph PHONE["Telefon · güvenilmez"]
        UI["Ekranlar ve widget"]
        ROOM[("Şifreli Room<br/>menü + son bilinen bakiye")]
        KS["Android Keystore<br/>dışarı çıkmayan AES anahtarı"]
        UI --> ROOM
        KS -. "veritabanı anahtarını açar" .-> ROOM
    end
    subgraph SERVER["Google sunucusu · güvenilir"]
        AUTH["Firebase Authentication<br/>numara + parola"]
        RULES{{"firestore.rules<br/>her istekte çalışır"}}
        DB[("Firestore<br/>roller, bakiyeler, talepler, menü")]
        RULES --> DB
    end
    ADMIN["yonetici.mjs<br/>hesap ve rol açar"] --> DB
    UI -- "giriş" --> AUTH
    UI -- "istek + kimlik" --> RULES
    RULES -- "kabul edilen veri" --> ROOM
```

Telefondaki hiçbir değer sunucuya "doğru budur" diye gönderilmez. Kullanıcı uygulamayı değiştirse, root'layıp veritabanını düzenlese bile sunucudaki rol ve bakiye aynı kalır.

## 1. Yetkilendirme

- Uygulamada kayıtlı numara ya da parola yok. Giriş ([`FirebaseServer.signIn`](../app/src/main/java/com/example/yemekhane/data/FirebaseServer.kt)) sunucuda doğrulanır.
- Rol `accounts/{uid}` kaydındadır. Kurallar bu kaydı yazmayı herkese kapatır (yetkiliye bile); rolü yalnızca yönetici betiği [`yonetici.mjs`](../firebase/yonetici.mjs) verir.
- Menü, ücret ve yoğunluk yazan her istekte kural rolü sunucudaki kayıttan yeniden okur:

  ```
  function hasRole(role) {
    return signedIn()
      && exists(/databases/$(database)/documents/accounts/$(request.auth.uid))
      && get(/databases/$(database)/documents/accounts/$(request.auth.uid)).data.role == role;
  }
  ```

- Uygulamadaki `accountSections(role)` yalnızca hangi düğmenin görüneceğini seçer. Ekranı zorla açan bir öğrencinin kaydı sunucuda reddedilir.
- Veri de sunucuda doğrulanır: hafta içi gerçek bir tarih, 1–10 yemek, 0–9999 kalori, bilinen alerjenler, sıfırdan büyük ücret, 9 adet 0–100 yüzde.
- İki yetkili aynı günü düzenlerse sonraki kayıt öncekini sessizce ezmez; "az önce değiştirildi" uyarısıyla güncel menü yüklenir.

## 2. Bakiye

1. Öğrenci 100 ₺ ya da 200 ₺ için **talep** açar (`topUpRequests/{uid}`). Bakiye değişmez. Bekleyen talep varken ikincisi açılamaz.
2. Yetkili parayı aldıktan sonra Hesabım → Yükleme Talepleri'nden onaylar ya da reddeder.
3. Onay tek bir işlemde üç kaydı birlikte yazar: talep "onaylandı", bakiye artışı, hareket kaydı. Kural (`isApproval`) üçünün birbirini tutmasını şart koşar: yeni bakiye = eski bakiye + talep tutarı.

Bu yüzden yetkili de talepsiz bakiye ekleyemez, tutarı değiştiremez, aynı talebi iki kez onaylayamaz. Para, yuvarlama hatası olmasın diye tam sayı kuruş olarak tutulur. Öğün düşme kart okuyucunun işidir; projede bunu yönetici betiği (`ogun`) temsil eder.

Telefondaki bakiye yalnızca internet yokken gösterilen kopyadır, "Son bilinen bakiye" ve saatiyle yazılır, çıkışta silinir ve sunucuya geri gönderilmez.

## 3. Şifreli Room

- Dosya SQLCipher ile (AES-256) şifrelenir: [`EncryptedDatabase.kt`](../app/src/main/java/com/example/yemekhane/data/EncryptedDatabase.kt).
- Anahtar kodda yok: ilk açılışta `SecureRandom` ile 32 bayt üretilir, Android Keystore'daki dışa aktarılamayan bir AES-GCM anahtarıyla şifrelenip saklanır: [`DatabaseKey.kt`](../app/src/main/java/com/example/yemekhane/data/DatabaseKey.kt). Diskte yalnızca şifreli hâli vardır ve her kurulumda farklıdır.
- 1.0'dan güncelleyenlerin düz veritabanı, veriler korunarak ilk açılışta şifreli dosyaya çevrilir. İşlem yarıda kesilirse eski dosya bozulmaz, sonraki açılışta baştan yapılır.
- Firestore'un kendi disk önbelleği şifresiz olduğu için kapatıldı; çevrimdışı kopya yalnızca şifreli Room'dadır.
- Android yedeğine yalnızca kişisel tercihler (favori, alerjen, dil…) girer; veritabanı, anahtarı ve oturum girmez.

## Nasıl sınandı

| Ne denendi | Test |
|---|---|
| Öğrencinin rolünü değiştirmesi, sahte rol taşıyan jeton, girişsiz yazma, başkasının bakiyesini okuma, bakiyeyi yazma, talepsiz/iki kez/farklı tutarla onay, üç parçadan biri eksik onay | [`rules.test.mjs`](../firebase/test/rules.test.mjs), 22 test, gerçek kurallarla yerel Firestore emülatöründe |
| Uygulamanın gerçek giriş, talep, onay ve menü yayımlama kodu aynı kurallara karşı | [`FirebaseServerTest`](../app/src/androidTest/java/com/example/yemekhane/data/FirebaseServerTest.kt) |
| Diskteki dosyada menü metni ya da SQLite başlığı bulunmaması, düz veritabanının veri kaybetmeden çevrilmesi, yarım kalan çevirme, kaybolan anahtar | [`DatabaseEncryptionTest`](../app/src/androidTest/java/com/example/yemekhane/data/DatabaseEncryptionTest.kt) |
| Yerel veritabanında bakiyeyi ve rolü elle değiştirmenin sunucudaki değeri etkilememesi | [`AccountRepositoryTest`](../app/src/androidTest/java/com/example/yemekhane/data/AccountRepositoryTest.kt) |
| Sunucu reddederse ya da ulaşılamazsa telefonda hiçbir şeyin değişmemesi | [`CafeteriaSyncTest`](../app/src/androidTest/java/com/example/yemekhane/data/CafeteriaSyncTest.kt) |

Sonuç (27.12.2026): 40 birim, 58 cihaz ve 22 kural testi geçti. Bu testlerde sunucu, bilgisayardaki Firebase emülatörüydü. Aynı gün gerçek Firebase projesi kuruldu (Firestore, Frankfurt) ve aynı kurallar yüklendi. Canlı sunucuda denendi: menü girişsiz okunabiliyor; girişsiz menü, ücret, bakiye ve rol yazma ile hesap ve bakiye okuma 403 ile reddediliyor; imzalı release sürümünde yanlış parola sunucudan reddediliyor; uygulama dışından hesap açma kapalı. Ardından geliştirici release sürümünde (emülatör) gerçek hesaplarla denedi: öğrencinin 200 ₺ talebi yetkili onayından sonra bakiyeyi 120 ₺'den 320 ₺'ye çıkardı, sunucudaki hareket kaydı onaylayan hesabı gösteriyor.

Öğrencinin talebi (bakiye değişmedi) · yetkilinin onay ekranı · internet yokken son bilinen bakiye:

![Talep, onay ve internetsiz bakiye ekranları](kanit/guvenlik-1.1-talep-onay.png)

## Bilinen sınırlar

- Root'lu telefonun sahibi kendi ekranında gördüğünü değiştirebilir ve uygulama çalışırken anahtarı bellekten okuyabilir. Şifreleme, çalınan ya da kopyalanan dosyayı korur; bakiyeyi koruyan ise sunucudur.
- Yetkili hesabının parolası çalınırsa o hesapla menü değiştirilebilir ve bekleyen talepler onaylanabilir. Onayı veren hesap, değiştirilemeyen hareket kaydına yazılır; hesap `yonetici.mjs kapat` ile kapatılır.
- 1.0'ın şifresiz dosyası silinir, ancak flash bellekte bir süre iz kalabilir. O dosyada kişisel veri yoktu, yalnızca menü vardı.
- Gerçek ödeme alınmaz. Ödeme eklenecekse tutarı ödeme kuruluşu sunucuda doğrulamalıdır.
- `google-services.json` içindeki API anahtarı gizli değildir; projeyi tanıtır, yetki vermez. Yetkiyi yukarıdaki kurallar verir.
