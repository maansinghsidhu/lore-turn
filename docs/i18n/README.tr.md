# LoreTurn — Çevrimdışı RPG İnisiyatif Rayı, CR Dengeleyici &amp; NPC Sesli Kodeksi (Turkish)

**LoreTurn** (`com.northfield.loreturn`), Northfield Software LTD tarafından Kotlin, Jetpack Compose ve Material 3 ile oluşturulmuş hızlı, reklamsız ve çevrimdışı öncelikli bir Dungeon Master ekranı ve kampanya kodeksidir.

## Temel Özellikler
- **Kenara Sabitlenmiş İnisiyatif Tur Rayı (`CombatDeck`)**: 5e kural setleriyle inisiyatif sıralaması, kaydırmalı hasar/iyileştirme hapları, ölüm atışları ve konsantrasyon DC uyarıları.
- **5e/SRD CR &amp; XP Karşılaşma Dengeleyicisi (`BalancerDeck`)**: Canlı zorluk göstergesi (`Trivial` → `Deadly`), grup boyutu ve seviye ölçeklendirmesi ve 1 tıkla dalga dağıtımı.
- **NPC &amp; Yer Sesli Not Kodeksi (`CodexDeck`)**: Faks mühürleri, gizli DM notları ve yerel `.m4a` sesli not ekleriyle aranabilir kodeks.
- **Masaüstü Süper Güçleri**:
  - Glance Ana Ekran Widget'ı (`LoreTurnTableWidget`)
  - Hızlı Ayarlar Kutucuğu ve Uygulama Kısayolları (`CombatRollerTileService`)
  - QR kodlu Oyuncu Tur Banner'ı PNG (`PlayerTurnBannerExporter`)
- **LoreTurn Pro (Google Play Billing v8)**:
  - Gemini 2.5 Flash Sesli Not Lore Yazıcısı &amp; Dinamik Karşılaşma Dengeleyicisi
  - Google Oturum Açma Bulut Eşitlemesi

## Derleme &amp; Doğrulama
Bu depo `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17, R8 tam modu ve 16 KB sayfa boyutu hizalaması kullanır.
