# LoreTurn — Rel Inisiatif RPG Offline, Penyeimbang CR &amp; Codex Suara NPC (Indonesian)

**LoreTurn** (`com.northfield.loreturn`) adalah layar Dungeon Master dan kodeks kampanye offline-pertama yang cepat, bebas iklan, dibangun dengan Kotlin, Jetpack Compose, dan Material 3 oleh Northfield Software LTD.

## Fitur Utama
- **Rel Inisiatif Turn Tersemat (`CombatDeck`)**: Pengurutan inisiatif dengan aturan tie-breaker 5e, pil gestur geser-untuk-damage/heal, simpanan kematian, hitung mundur kondisi, dan prompt DC konsentrasi otomatis.
- **Penyeimbang CR &amp; XP 5e/SRD (`BalancerDeck`)**: Pengukur kesulitan langsung (`Trivial` → `Deadly`), penskalaan ukuran &amp; level partai, preset gelombang, dan bestiary monster SRD.
- **Kodeks Catatan Suara NPC &amp; Lokasi (`CodexDeck`)**: Binder NPC/lokasi yang dapat dicari dengan segel faksi, catatan DM rahasia, dan lampiran memo suara `.m4a` lokal.
- **Kekuatan Super Tabletop**:
  - Widget Glance Home Screen (`LoreTurnTableWidget`)
  - Quick Settings Tile &amp; App Shortcuts (`CombatRollerTileService`)
  - Banner Turn Pemain PNG dengan QR code (`PlayerTurnBannerExporter`)
- **LoreTurn Pro (Google Play Billing v8)**:
  - Gemini 2.5 Flash Scribe Catatan Suara &amp; Penyeimbang Pertemuan Dinamis
  - Sinkronisasi Cloud opsional via Google Sign-In

## Build &amp; Verifikasi
Repositori ini menggunakan `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17, mode penuh R8, dan perataan ukuran halaman 16 KB.
