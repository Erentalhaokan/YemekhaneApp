// Firestore güvenlik kurallarının testleri. Çalıştırma: npm test (yerel emülatör, hesap gerekmez).
// Buradaki istemci uygulamanın kendisi değildir; değiştirilmiş bir APK gibi kurallara doğrudan istek atar.
import { after, before, beforeEach, test } from 'node:test';
import { readFileSync } from 'node:fs';
import { assertFails, assertSucceeds, initializeTestEnvironment } from '@firebase/rules-unit-testing';
import {
  collection, deleteDoc, doc, getDoc, getDocs, limit, query, serverTimestamp, setDoc, setLogLevel,
  updateDoc, where, writeBatch,
} from 'firebase/firestore';

setLogLevel('silent');
let env;
const STUDENT = 'ogrenci-uid', OTHER = 'baska-uid', STAFF = 'yetkili-uid';

before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-yemekhane',
    firestore: { rules: readFileSync(new URL('../firestore.rules', import.meta.url), 'utf8') },
  });
});
after(() => env.cleanup());

beforeEach(async () => {
  await env.clearFirestore();
  await env.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await setDoc(doc(db, 'accounts', STUDENT), { role: 'student', number: '2026001' });
    await setDoc(doc(db, 'accounts', OTHER), { role: 'student', number: '2026002' });
    await setDoc(doc(db, 'accounts', STAFF), { role: 'staff', number: '1001' });
    for (const uid of [STUDENT, OTHER]) {
      await setDoc(doc(db, 'balances', uid), { amountKurus: 12000, lastTransactionId: 'acilis', updatedAt: new Date() });
      await setDoc(doc(db, 'balances', uid, 'transactions', 'acilis'), { kind: 'TOP_UP', amountKurus: 12000, createdAt: new Date() });
    }
  });
});

const as = (uid) => env.authenticatedContext(uid).firestore();
const guest = () => env.unauthenticatedContext().firestore();

const request = (over = {}) => ({ number: '2026001', amountKurus: 10000, status: 'pending', createdAt: serverTimestamp(), ...over });
const ask = (uid = STUDENT, over = {}) => setDoc(doc(as(uid), 'topUpRequests', uid), request(over));

/** Yetkilinin onayı: talep, bakiye ve işlem aynı anda yazılır. Alanlar testte bozulabilir. */
function approve({ by = STAFF, uid = STUDENT, id = 'islem-1', added = 10000, start = 12000, tx = {}, skip = [] } = {}) {
  const db = as(by);
  const batch = writeBatch(db);
  if (!skip.includes('request')) {
    batch.update(doc(db, 'topUpRequests', uid), { status: 'approved', transactionId: id, decidedBy: by, decidedAt: serverTimestamp() });
  }
  if (!skip.includes('balance')) {
    batch.update(doc(db, 'balances', uid), { amountKurus: start + added, lastTransactionId: id, updatedAt: serverTimestamp() });
  }
  if (!skip.includes('tx')) {
    batch.set(doc(db, 'balances', uid, 'transactions', id), { kind: 'TOP_UP', amountKurus: added, approvedBy: by, createdAt: serverTimestamp(), ...tx });
  }
  return batch.commit();
}

const meal = (over = {}) => ({ name: 'Mercimek Çorbası', category: 'Çorba', calorie: 120, allergens: null, ...over });
const menu = (meals) => ({ meals, updatedAt: serverTimestamp() });

// --- 1. Yetki ---------------------------------------------------------------

test('hiç kimse kendi rolünü yazamaz ya da değiştiremez', async () => {
  await assertFails(updateDoc(doc(as(STUDENT), 'accounts', STUDENT), { role: 'staff' }));
  await assertFails(setDoc(doc(as('yeni-uid'), 'accounts', 'yeni-uid'), { role: 'staff', number: '9' }));
  await assertFails(updateDoc(doc(as(STAFF), 'accounts', STUDENT), { role: 'staff' }));
  await assertFails(deleteDoc(doc(as(STUDENT), 'accounts', STUDENT)));
});

test('rol yalnızca hesabın sahibine okunur', async () => {
  await assertSucceeds(getDoc(doc(as(STUDENT), 'accounts', STUDENT)));
  await assertFails(getDoc(doc(as(STUDENT), 'accounts', STAFF)));
  await assertFails(getDoc(doc(guest(), 'accounts', STUDENT)));
  await assertFails(getDocs(collection(as(STAFF), 'accounts')));
});

test('menüyü yalnızca sunucuda yetkili olan hesap değiştirir', async () => {
  const write = (db) => setDoc(doc(db, 'menus', '2026-12-28'), menu([meal()]));
  await assertFails(write(guest()));
  await assertFails(write(as(STUDENT)));
  await assertFails(write(as('rolu-olmayan-uid')));
  await assertSucceeds(write(as(STAFF)));
});

test('sahte rol bilgisi taşıyan jeton menü yazma izni vermez', async () => {
  const forged = env.authenticatedContext(STUDENT, { role: 'staff', admin: true }).firestore();
  await assertFails(setDoc(doc(forged, 'menus', '2026-12-28'), menu([meal()])));
});

test('menü ve ayarlar girişsiz okunur, silinemez', async () => {
  await assertSucceeds(setDoc(doc(as(STAFF), 'menus', '2026-12-28'), menu([meal()])));
  await assertSucceeds(getDoc(doc(guest(), 'menus', '2026-12-28')));
  await assertSucceeds(getDocs(query(collection(guest(), 'menus'), limit(60))));
  await assertFails(getDocs(collection(guest(), 'menus')));
  await assertSucceeds(getDoc(doc(guest(), 'settings', 'prices')));
  await assertFails(deleteDoc(doc(as(STAFF), 'menus', '2026-12-28')));
});

test('menü içeriği sunucuda da doğrulanır', async () => {
  const put = (id, data) => setDoc(doc(as(STAFF), 'menus', id), data);
  await assertSucceeds(put('2026-12-28', menu(Array(10).fill(meal({ name: 'ş'.repeat(70), allergens: 'gluten,sut,yer_fistigi' })))));
  await assertSucceeds(put('2026-12-28', menu([meal({ allergens: '' })])));
  await assertFails(put('2026-12-26', menu([meal()]))); // cumartesi
  await assertFails(put('2026-02-31', menu([meal()]))); // olmayan gün
  await assertFails(put('weekday:1', menu([meal()])));
  await assertFails(put('2026-12-28', menu([])));
  await assertFails(put('2026-12-28', menu(Array(11).fill(meal()))));
  await assertFails(put('2026-12-28', menu([meal(), meal({ name: '' })])));
  await assertFails(put('2026-12-28', menu([meal({ name: 'a'.repeat(71) })])));
  await assertFails(put('2026-12-28', menu([meal({ calorie: -1 })])));
  await assertFails(put('2026-12-28', menu([meal({ calorie: '120' })])));
  await assertFails(put('2026-12-28', menu([meal({ allergens: 'uydurma' })])));
  await assertFails(put('2026-12-28', menu([meal({ allergens: 'gluten,' })])));
  await assertFails(put('2026-12-28', menu([meal({ allergens: 'gluten,uydurma' })])));
  await assertFails(put('2026-12-28', menu([{ name: 'Pilav', category: 'Yan Yemek', calorie: 1 }])));
  await assertFails(put('2026-12-28', menu(['Pilav'])));
  await assertFails(put('2026-12-28', menu([...Array(9).fill(meal()), meal({ calorie: 10000 })])));
  await assertFails(put('2026-12-28', menu([{ ...meal(), fazla: 1 }])));
  await assertFails(put('2026-12-28', { ...menu([meal()]), fazla: 1 }));
});

test('ücret ve yoğunluk ayarlarını yalnızca yetkili ve geçerli değerlerle yazar', async () => {
  const prices = (over = {}) => ({ studentKurus: 4000, staffKurus: 8000, updatedAt: serverTimestamp(), ...over });
  const slots = (percents) => ({ percents, updatedAt: serverTimestamp() });
  const nine = [25, 40, 65, 90, 95, 80, 60, 40, 20];
  await assertSucceeds(setDoc(doc(as(STAFF), 'settings', 'prices'), prices()));
  await assertSucceeds(setDoc(doc(as(STAFF), 'settings', 'occupancy'), slots(nine)));
  await assertFails(setDoc(doc(as(STUDENT), 'settings', 'prices'), prices()));
  await assertFails(setDoc(doc(as(STUDENT), 'settings', 'occupancy'), slots(nine)));
  await assertFails(setDoc(doc(as(STAFF), 'settings', 'prices'), prices({ studentKurus: 0 })));
  await assertFails(setDoc(doc(as(STAFF), 'settings', 'occupancy'), slots(nine.slice(1))));
  await assertFails(setDoc(doc(as(STAFF), 'settings', 'occupancy'), slots([...nine.slice(1), 101])));
  await assertFails(setDoc(doc(as(STAFF), 'settings', 'baska'), prices()));
});

// --- 2. Bakiye --------------------------------------------------------------

test('öğrenci yalnızca kendi bakiyesini ve işlemlerini okur', async () => {
  await assertSucceeds(getDoc(doc(as(STUDENT), 'balances', STUDENT)));
  await assertSucceeds(getDocs(query(collection(as(STUDENT), 'balances', STUDENT, 'transactions'), limit(50))));
  await assertFails(getDoc(doc(as(STUDENT), 'balances', OTHER)));
  await assertFails(getDocs(query(collection(as(STUDENT), 'balances', OTHER, 'transactions'), limit(50))));
  await assertFails(getDoc(doc(guest(), 'balances', STUDENT)));
  await assertFails(getDocs(collection(as(STUDENT), 'balances')));
});

test('öğrenci bakiyesini ya da işlem geçmişini yazamaz', async () => {
  const db = as(STUDENT);
  await assertFails(updateDoc(doc(db, 'balances', STUDENT), { amountKurus: 9999900 }));
  await assertFails(setDoc(doc(db, 'balances', STUDENT), { amountKurus: 9999900, lastTransactionId: 'x', updatedAt: serverTimestamp() }));
  await assertFails(deleteDoc(doc(db, 'balances', STUDENT)));
  await assertFails(setDoc(doc(db, 'balances', STUDENT, 'transactions', 'x'), { kind: 'TOP_UP', amountKurus: 10000, createdAt: serverTimestamp() }));
});

test('öğrenci yalnızca kendi adına 100 ya da 200 liralık talep açar', async () => {
  await assertSucceeds(ask(STUDENT));
  await assertSucceeds(ask(OTHER, { number: '2026002', amountKurus: 20000 }));
});

test('geçersiz talepler reddedilir', async () => {
  await assertFails(ask(STUDENT, { amountKurus: 999900 }));
  await assertFails(ask(STUDENT, { amountKurus: -10000 }));
  await assertFails(ask(STUDENT, { status: 'approved' }));
  await assertFails(ask(STUDENT, { number: '2026002' }));
  await assertFails(ask(STUDENT, { createdAt: new Date(0) }));
  await assertFails(ask(STUDENT, { fazla: true }));
  await assertFails(setDoc(doc(as(STUDENT), 'topUpRequests', OTHER), request()));
  await assertFails(setDoc(doc(as(STAFF), 'topUpRequests', STAFF), request({ number: '1001' })));
  await assertFails(setDoc(doc(guest(), 'topUpRequests', STUDENT), request()));
});

test('bekleyen talep varken yenisi açılmaz, karardan sonra açılır', async () => {
  await assertSucceeds(ask());
  await assertFails(ask(STUDENT, { amountKurus: 20000 }));
  await assertSucceeds(approve());
  await assertSucceeds(ask(STUDENT, { amountKurus: 20000 }));
});

test('yetkili onayı bakiyeyi tam talep tutarı kadar artırır', async () => {
  await ask();
  await assertSucceeds(approve());
  const balance = await getDoc(doc(as(STUDENT), 'balances', STUDENT));
  if (balance.data().amountKurus !== 22000) throw new Error(`bakiye ${balance.data().amountKurus}`);
});

test('onay talep tutarından farklı bir tutar yazamaz', async () => {
  await ask();
  await assertFails(approve({ added: 50000 }));
  await assertFails(approve({ added: 9999 }));
  await assertFails(approve({ tx: { amountKurus: 1 } }));
  await assertFails(approve({ tx: { kind: 'MEAL' } }));
});

test('onayı veren gizlenemez ve hareket kaydı sonradan değiştirilemez', async () => {
  await ask();
  await assertFails(approve({ tx: { approvedBy: 'baskasi' } }));
  await assertSucceeds(approve());
  const entry = doc(as(STAFF), 'balances', STUDENT, 'transactions', 'islem-1');
  await assertFails(updateDoc(entry, { approvedBy: 'baskasi' }));
  await assertFails(deleteDoc(entry));
});

test('onayın üç parçası ayrı ayrı yazılamaz', async () => {
  await ask();
  await assertFails(approve({ skip: ['request'] }));
  await assertFails(approve({ skip: ['balance'] }));
  await assertFails(approve({ skip: ['tx'] }));
  await assertFails(approve({ skip: ['request', 'tx'] }));
});

test('aynı talep iki kez onaylanamaz', async () => {
  await ask();
  await assertSucceeds(approve());
  await assertFails(approve({ id: 'islem-2', start: 22000 }));
  await assertFails(approve());
});

test('talep olmadan bakiye değişmez', async () => {
  await assertFails(approve());
  await assertFails(updateDoc(doc(as(STAFF), 'balances', STUDENT), { amountKurus: 50000, lastTransactionId: 'x', updatedAt: serverTimestamp() }));
});

test('öğrenci kendi talebini ya da başkasınınkini onaylayamaz', async () => {
  await ask();
  await assertFails(approve({ by: STUDENT }));
  await assertFails(approve({ by: OTHER }));
  await assertFails(updateDoc(doc(as(STUDENT), 'topUpRequests', STUDENT), { status: 'approved' }));
});

test('ret bakiyeyi değiştirmez ve karar yetkilinin adına yazılır', async () => {
  await ask();
  const reject = (by, over = {}) => updateDoc(doc(as(by), 'topUpRequests', STUDENT), { status: 'rejected', decidedBy: by, decidedAt: serverTimestamp(), ...over });
  await assertFails(reject(STUDENT));
  await assertFails(reject(STAFF, { decidedBy: 'baskasi' }));
  await assertFails(reject(STAFF, { amountKurus: 20000 }));
  await assertSucceeds(reject(STAFF));
  await assertFails(approve());
});

test('bekleyen talepleri yalnızca yetkili listeler', async () => {
  await ask();
  const pending = (db) => getDocs(query(collection(db, 'topUpRequests'), where('status', '==', 'pending'), limit(50)));
  await assertSucceeds(pending(as(STAFF)));
  await assertFails(pending(as(OTHER)));
  await assertFails(pending(guest()));
  await assertSucceeds(getDoc(doc(as(STUDENT), 'topUpRequests', STUDENT)));
  await assertFails(getDoc(doc(as(OTHER), 'topUpRequests', STUDENT)));
});

test('tanımsız koleksiyonlar kapalıdır', async () => {
  await assertFails(getDoc(doc(as(STAFF), 'baska', 'x')));
  await assertFails(setDoc(doc(as(STAFF), 'baska', 'x'), { a: 1 }));
});
