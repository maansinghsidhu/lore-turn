# LoreTurn — Offline RPG Initiativ-Schiene, CR-Balancierer &amp; NSC-Sprach-Kodex

**LoreTurn** (`com.northfield.loreturn`) ist ein schneller, werbefreier, offline-fokussierter Spielleiter-Bildschirm und Kampagnen-Kodex für Dungeons & Dragons 5e, entwickelt mit Kotlin, Jetpack Compose und Material 3 von **Northfield Software LTD**.

## Hauptfunktionen
- **Am Rand fixierte Initiativ-Schiene (`CombatDeck`)**: Modifikator-bewusste Initiativ-Sortierung mit 5e-Regeln bei Gleichstand, Wisch-Gesten für Schaden/Heilung, temporärer HP-Absorption, Todeswürfen, Zustands-Rundenzähler und automatischen Konzentrations-SG-Hinweisen.
- **CR &amp; EP Begegnungs-Balancierer 5e/SRD (`BalancerDeck`)**: Live-animierte Schwierigkeitsanzeige (`Trivial` → `Leicht` → `Mittel` → `Schwer` → `Tödlich`), Skalierung nach Gruppengröße und Stufe, Wellen-Vorlagen, SRD-Monster-Bestiarium und 1-Tipp-Wellen-Bereitstellung.
- **Suchbarer NSC- und Orts-Kodex (`DexDeck`)**: NSC- und Ortsordner mit Fraktions-Siegeln, SL-Geheimnissen und lokalen `.m4a`-Sprachnotizen (`RECORD_AUDIO` wird bei Bedarf angefragt).
- **Native Tabletop-Superkräfte**:
- Jetpack Glance Startbildschirm-Widget (`LoreTurnTableWidget`)
- Schnellsettings-Kachel &amp; App-Verknüpfungen (`CombatRollerTileService`, `shortcuts.xml`)
- Teilbares Spieler-Zugbanner als PNG mit eingebettetem QR-Code (`PlayerTurnBannerExporter`)
- **LoreTurn Pro (Google Play Billing v8)**:
- Gemini 2.5 Flash Sprachnotiz-Lore-Schreiber &amp; Dynamischer Begegnungs-Balancierer
- Optionaler Cloud-Sync über Google Sign-In (Identity Platform Tenant) und benutzerspezifisches Cloud Firestore
- Formatierte PDF-Sitzungsdossiers &amp; Kampagnen-Letalitätsstatistiken

## Datenschutz &amp; Offline-Daten
LoreTurn funktioniert 100% offline ohne Zwangsanmeldung und ohne Werbe-SDKs von Drittanbietern. Kampagnen, Kampfzustände, NSC-Notizen und Sprachnotizen verbleiben lokal auf Ihrem Gerät in Room und im privaten App-Speicher (`filesDir/voice_notes/`).

---
**Entwickler:** Northfield Software LTD (Birmingham, Vereinigtes Königreich)  
**Kontakt:** `support@northfieldsoftware.co.uk`
