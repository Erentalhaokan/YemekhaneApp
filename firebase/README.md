# Sunucu (Firebase)

Uygulamanın güvendiği taraf burasıdır: kimin yetkili olduğuna, bakiyenin ne olduğuna ve menüyü kimin değiştirebileceğine uygulama değil, Google sunucusunda çalışan [`firestore.rules`](firestore.rules) karar verir. Neden ve nasıl korunduğu: [h6/guvenlik.md](../h6/guvenlik.md).

| Dosya | İşi |
|---|---|
| `firestore.rules` | Yetki, bakiye ve veri doğrulama kuralları |
| `test/rules.test.mjs` | Kuralların testleri: değiştirilmiş bir uygulama gibi doğrudan istek atar |
| `yonetici.mjs` | Hesap açma, parola değiştirme, öğün düşme, hesap kapatma ve silme (yalnızca yönetici) |
| `emulator-hesaplari.mjs` | Bilgisayardaki emülatöre deneme hesapları açar |

## Testler (Firebase hesabı gerekmez)

Node 22+ ve Java 21+ gerekir.

```bash
cd firebase
npm ci
npm test
```

## Uygulamayı bilgisayardaki emülatörle denemek

```bash
npm run emulators              # 1. pencere, açık kalır
npm run emulators:hesaplar     # 2. pencere, deneme hesaplarını açar
cd ..
gradlew.bat installDebug -PfirebaseEmulator=10.0.2.2
```

Deneme hesapları yalnızca bu emülatörde vardır: öğrenci `2026001`, yetkili `1001`, parola `yalniz-emulator`. Emülatör kapanınca silinirler.

## Gerçek projeyi kurmak (bir kez, yaklaşık 20 dakika)

Bu adımlar Google hesabı istediği için projeyi yöneten kişi yapar. Ücretsiz Spark planı yeterlidir, kart bilgisi gerekmez.

1. **Proje:** [console.firebase.google.com](https://console.firebase.google.com) → "Proje oluştur" → ad verin. Google Analytics'i **kapatın** (gizlilik politikası analiz olmadığını söylüyor).
2. **Giriş:** Email/Password girişini 5. adımdaki komut açar. Komuttan sonra Authentication → Settings → User actions → **"Enable create (sign-up)" işaretini kaldırın**; hesapları yalnızca yönetici açar.
3. **Veritabanı:** 5. adımdaki komut, `firebase.json` içindeki konumda (`europe-west3`, Frankfurt) oluşturur. Konum sonradan değiştirilemez; `firebase.json`'dan silinirse CLI veritabanını ABD'de açar.
4. **Android uygulaması:** Proje ayarları → Uygulama ekle → Android → paket adı `com.erentalhaokan.yemekhane` → `google-services.json` dosyasını indirip `app/` klasörüne koyun. Git bu dosyayı yok sayar.
5. **Kuralları yükleyin** (`firebase` klasöründe; proje kimliği Proje ayarları'nda yazar):

   ```bash
   npx firebase login
   npx firebase deploy --only firestore,auth --project PROJE-KIMLIGI
   ```

6. **Yönetici anahtarı:** Proje ayarları → Hizmet hesapları → "Yeni özel anahtar oluştur". İnen dosyayı **proje klasörünün dışına** koyun (ör. `C:\Users\<siz>\.yemekhane-signing\`). Bu dosya kuralları aşar: kimseye göndermeyin, GitHub'a koymayın.
7. **Hesapları açın** (PowerShell; parola ekranda görünmeden sorulur, en az 8 karakter):

   ```powershell
   $env:GOOGLE_APPLICATION_CREDENTIALS = "C:\Users\<siz>\.yemekhane-signing\<anahtar>.json"
   node yonetici.mjs hesap ogrenci 2026001 120
   node yonetici.mjs hesap yetkili 1001
   ```

8. **Uygulamayı yeniden derleyin** ve iki hesapla da girişi deneyin. `google-services.json` olmadan derlenen sürümde menü çalışır ama girişte "Bu sürüm bir sunucuya bağlı değil" yazar.

Kontrol: Firestore → Rules sekmesinde yayımlanan metin bu klasördeki `firestore.rules` ile aynı olmalı.

## Günlük kullanım

```powershell
node yonetici.mjs ogun 2026001      # bir öğün düşer (gerçekte kart okuyucunun işi)
node yonetici.mjs parola 2026001    # parolayı değiştirir, açık oturumları kapatır
node yonetici.mjs kapat 2026001     # rolü siler, hesabı kapatır; kayıtlar kalır
node yonetici.mjs sil 2026001       # hesabı ve bütün kayıtlarını kalıcı olarak siler (veri silme talebi)
```
