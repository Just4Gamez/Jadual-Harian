# Jadual Harian

Apps task list harian: solat 5 waktu, zikir dan selawat, kerja rumah yang dibahagi ikut hari, senaman 15 minit, Free Fire, edit video / Canva, dan tugasan sendiri.

- **Hari Ini:** senarai ikut masa, tanda siap, cincin kemajuan dan tugasan seterusnya.
- **Minggu:** kerja rumah setiap hari dalam minggu ini.
- **Tetapan:** zon waktu solat JAKIM, hari dan waktu kerja, masa Free Fire dan tidur, hari kemas besar, peringatan.
- Tekan mana-mana tugasan untuk ubah masa atau nama (hari ini, setiap minggu atau semua hari) atau sembunyikan. Tambah tugasan sendiri dengan pilihan ulang.

Waktu solat dari JAKIM melalui api.waktusolat.app, dengan kiraan anggaran bila tiada internet.

## Apps Android (APK)

APK dibina sendiri oleh GitHub Actions setiap kali `main` dikemas kini dan diletak di Releases, tag `apk-terkini` (`jadual-harian.apk`). Dalam APK, peringatan dijadualkan dalam telefon untuk 7 hari ke depan dan berbunyi walaupun skrin mati.

Bina sendiri: `npm ci`, `npm run android:sync`, kemudian `cd android && ./gradlew assembleDebug`.
