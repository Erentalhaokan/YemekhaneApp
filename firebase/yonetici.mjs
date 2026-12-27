// Hesap yönetimi. Roller ve başlangıç bakiyesi yalnızca buradan (Admin SDK) yazılır; uygulama yazamaz.
//
//   node yonetici.mjs hesap ogrenci 2026001 120   öğrenci hesabı açar, 120 ₺ ile başlatır
//   node yonetici.mjs hesap yetkili 1001          yetkili hesabı açar
//   node yonetici.mjs parola 2026001              parolayı değiştirir, açık oturumları kapatır
//   node yonetici.mjs ogun 2026001                bir öğün düşer (kart okuyucunun yapacağı iş)
//   node yonetici.mjs kapat 2026001               hesabı kapatır, rolünü siler; kayıtlar kalır
//   node yonetici.mjs sil 2026001                 hesabı ve bütün kayıtlarını kalıcı olarak siler (veri silme talebi)
//
// Gerçek projede GOOGLE_APPLICATION_CREDENTIALS, proje klasörünün DIŞINDAKİ hizmet hesabı dosyasını göstermelidir.
// Emülatörde FIRESTORE_EMULATOR_HOST ve FIREBASE_AUTH_EMULATOR_HOST yeterlidir.
// Parola komut satırına yazılmaz: sorulur ya da YEMEKHANE_PAROLA ortam değişkeninden okunur.
import { applicationDefault, initializeApp } from 'firebase-admin/app';
import { getAuth } from 'firebase-admin/auth';
import { FieldValue, getFirestore } from 'firebase-admin/firestore';
import { createInterface } from 'node:readline';
import { Writable } from 'node:stream';

const DOMAIN = '@yemekhane.example'; // FirebaseServer.ACCOUNT_DOMAIN ile aynı olmalı
const ROLES = { ogrenci: 'student', yetkili: 'staff' };

const emulator = Boolean(process.env.FIRESTORE_EMULATOR_HOST);
if (emulator !== Boolean(process.env.FIREBASE_AUTH_EMULATOR_HOST)) fail('İki emülatör adresini birlikte verin ya da ikisini de kaldırın.');
initializeApp(emulator ? { projectId: 'demo-yemekhane' } : { credential: applicationDefault() });
const auth = getAuth();
const db = getFirestore();

const [command, ...args] = process.argv.slice(2);
const commands = { hesap: createAccount, parola: changePassword, ogun: chargeMeal, kapat: closeAccount, sil: deleteAccount };
try {
  if (!commands[command]) fail('Komutlar: hesap, parola, ogun, kapat, sil (örnekler dosyanın başında).');
  await commands[command](...args);
} catch (error) {
  fail(error.message);
}

async function createAccount(roleName, number, startingLira = '0') {
  const role = ROLES[roleName] ?? fail('Rol "ogrenci" ya da "yetkili" olmalı.');
  requireNumber(number);
  const amountKurus = Math.round(Number(startingLira.replace(',', '.')) * 100);
  if (!Number.isInteger(amountKurus) || amountKurus < 0) fail('Başlangıç bakiyesi sıfır ya da pozitif bir tutar olmalı.');
  if (role === 'staff' && amountKurus > 0) fail('Yetkili hesabının bakiyesi olmaz.');

  const user = await auth.createUser({ email: number + DOMAIN, password: await askPassword() });
  try {
    const batch = db.batch();
    batch.create(db.doc(`accounts/${user.uid}`), { role, number });
    if (role === 'student') {
      const balance = db.doc(`balances/${user.uid}`);
      const opening = balance.collection('transactions').doc();
      batch.create(balance, { amountKurus, lastTransactionId: opening.id, updatedAt: FieldValue.serverTimestamp() });
      if (amountKurus > 0) batch.create(opening, { kind: 'TOP_UP', amountKurus, createdAt: FieldValue.serverTimestamp() });
    }
    await batch.commit();
  } catch (error) {
    await auth.deleteUser(user.uid); // rolü yazılamayan yarım hesap kalmasın
    throw error;
  }
  console.log(`${number} numaralı ${roleName} hesabı açıldı.`);
}

async function changePassword(number) {
  const user = await findUser(number);
  await auth.updateUser(user.uid, { password: await askPassword() });
  await auth.revokeRefreshTokens(user.uid);
  console.log(`${number} numaralı hesabın parolası değişti.`);
}

async function chargeMeal(number) {
  const user = await findUser(number);
  const balance = db.doc(`balances/${user.uid}`);
  const left = await db.runTransaction(async (tx) => {
    const [current, prices] = await tx.getAll(balance, db.doc('settings/prices'));
    if (!current.exists) throw new Error('Bu hesabın bakiyesi yok.');
    const price = prices.get('studentKurus') ?? 4000;
    const next = current.get('amountKurus') - price;
    if (next < 0) throw new Error('Bakiye yetersiz.');
    const entry = balance.collection('transactions').doc();
    tx.update(balance, { amountKurus: next, lastTransactionId: entry.id, updatedAt: FieldValue.serverTimestamp() });
    tx.create(entry, { kind: 'MEAL', amountKurus: -price, createdAt: FieldValue.serverTimestamp() });
    return next;
  });
  console.log(`Öğün düşüldü. Kalan: ${(left / 100).toFixed(2)} ₺`);
}

async function closeAccount(number) {
  const user = await findUser(number);
  await db.doc(`accounts/${user.uid}`).delete();
  await auth.updateUser(user.uid, { disabled: true });
  await auth.revokeRefreshTokens(user.uid);
  console.log(`${number} numaralı hesap kapatıldı. Bakiye ve hareket kayıtları duruyor.`);
}

async function deleteAccount(number) {
  const user = await findUser(number);
  await db.doc(`accounts/${user.uid}`).delete(); // önce yetki kalkar
  await db.recursiveDelete(db.doc(`balances/${user.uid}`));
  await db.doc(`topUpRequests/${user.uid}`).delete();
  await auth.deleteUser(user.uid);
  console.log(`${number} numaralı hesap ve kayıtları silindi.`);
}

function findUser(number) {
  requireNumber(number);
  return auth.getUserByEmail(number + DOMAIN);
}

function requireNumber(number) {
  if (!/^[0-9]{1,12}$/.test(number ?? '')) fail('Numara en çok 12 rakam olmalı.');
}

async function askPassword() {
  const password = process.env.YEMEKHANE_PAROLA ?? await promptHidden('Parola (en az 8 karakter, ekranda görünmez): ');
  if (password.length < 8) fail('Parola en az 8 karakter olmalı.');
  return password;
}

function promptHidden(question) {
  process.stdout.write(question);
  const silent = new Writable({ write: (chunk, encoding, done) => done() });
  const input = createInterface({ input: process.stdin, output: silent, terminal: process.stdin.isTTY });
  return new Promise((resolve) => input.question('', (answer) => {
    input.close();
    process.stdout.write('\n');
    resolve(answer);
  }));
}

function fail(message) {
  console.error(message);
  process.exit(1);
}
