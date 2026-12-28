# Kebijakan Privasi — LoreTurn (Indonesian)

**Tanggal Efektif:** 28 Desember 2026  
**Pengembang:** Northfield Software LTD (`Maani Singh`)  
**Alamat Terdaftar:** 89 Queens Head Road, Birmingham, UK  
**Email Kontak:** `support@northfieldsoftware.co.uk`  
**Telepon Dukungan:** `+447821354276`  
**URL Kanonik:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lore-turn`

## 1. Arsitektur Offline-First &amp; Tanpa Akun Paksa
LoreTurn bekerja 100% offline tanpa login wajib dan tanpa SDK iklan pihak ketiga. Kampanye, status inisiatif tempur, roster pertemuan, catatan NPC, dan klip memo suara yang direkam tetap disimpan secara lokal di perangkat Anda di dalam Room dan penyimpanan privat aplikasi (`filesDir/voice_notes/`).

## 2. Izin yang Digunakan
- **`android.permission.RECORD_AUDIO` (Opsional, Sesuai Permintaan):** Diminta hanya saat Anda mengetuk tombol rekam Catatan Suara pada kartu NPC atau Lokasi Codex untuk melampirkan memo audio lokal.
- **`android.permission.INTERNET` &amp; `ACCESS_NETWORK_STATE`:** Digunakan hanya untuk fitur Pro opsional: verifikasi Google Play Billing, Sinkronisasi Cloud, dan Gemini 2.5 Flash AI Scribe.

## 3. Sinkronisasi Cloud Pro Opsional &amp; Firebase AI Logic
Jika Anda memilih masuk via Google Credential Manager, akun Anda disinkronkan di jalur khusus pengguna Anda di Cloud Firestore (`lore-turn`). Saat Anda menjalankan AI Scribe atau Rebalancer, hanya transkrip/prompt terpilih yang dikirim ke Firebase AI Logic.

## 4. Ekspor &amp; Penghapusan Data
Anda dapat mengekspor data kampanye kapan saja melalui Markdown, CSV, atau PDF, dan menghapus petarung, entri kodeks, atau mencopot pemasangan aplikasi untuk menghapus semua data lokal. Untuk meminta penghapusan catatan sinkronisasi cloud, email `support@northfieldsoftware.co.uk`.
