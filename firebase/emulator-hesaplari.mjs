// Yalnızca bilgisayardaki emülatöre deneme hesapları açar (gerçek projeye bağlanamaz).
// Önce başka bir pencerede: npm run emulators
import { spawnSync } from 'node:child_process';

const env = {
  ...process.env,
  FIRESTORE_EMULATOR_HOST: '127.0.0.1:8080',
  FIREBASE_AUTH_EMULATOR_HOST: '127.0.0.1:9099',
  YEMEKHANE_PAROLA: 'yalniz-emulator',
};
for (const args of [['hesap', 'ogrenci', '2026001', '160'], ['ogun', '2026001'], ['hesap', 'yetkili', '1001']]) {
  const { status } = spawnSync(process.execPath, ['yonetici.mjs', ...args], { env, stdio: 'inherit', cwd: import.meta.dirname });
  if (status !== 0) process.exit(status);
}
