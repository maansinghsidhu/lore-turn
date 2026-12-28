# LoreTurn — Offline RPG Initiative Rail, CR Balancer & NPC Voice Codex

**LoreTurn** (`com.northfield.loreturn`) is a fast, ad-free, offline-first Dungeon Master screen and campaign codex built with Kotlin, Jetpack Compose, and Material 3 by **Northfield Software LTD**.

## Core Features
- **Edge-Pinned Initiative Turn Rail (`CombatDeck`)**: Modifier-aware initiative sorting with 5e tie-breaker rules, swipe-to-damage/heal HP gesture pills, temp HP absorption, death saves, condition round countdowns, and automatic Concentration DC prompts.
- **5e/SRD CR & XP Encounter Balancer (`BalancerDeck`)**: Live animated difficulty gauge (`Trivial` → `Easy` → `Medium` → `Hard` → `Deadly`), party size & level scaling, wave presets, SRD monster bestiary, and 1-tap wave deployment.
- **NPC & Location Voice-Note Codex (`CodexDeck`)**: Searchable NPC/location binder with faction/disposition seals, secret DM notes, and local `.m4a` voice-note attachments (`RECORD_AUDIO` requested on demand).
- **Tabletop Native Superpowers**:
  - Jetpack Glance Home Screen Widget (`LoreTurnTableWidget`)
  - Quick Settings Tile & App Shortcuts (`CombatRollerTileService`, `shortcuts.xml`)
  - Shareable Live Player-View Turn Banner PNG with embedded QR code (`PlayerTurnBannerExporter`)
- **LoreTurn Pro (Google Play Billing v8)**:
  - Gemini 2.5 Flash Voice-Note-to-Lore Scribe & Dynamic Encounter Rebalancer
  - Optional Google Sign-In (Identity Platform tenant) & Named Cloud Firestore multi-device sync
  - Formatted PDF Campaign Session Dossiers & multi-campaign lethality analytics

## Build & Verification
This repository uses 2-PR Cloud CI (`.github/workflows/ci.yml`, `release-gate.yml`, `play-publish.yml`) targeting `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17, R8 full mode, 16 KB page-size alignment, and KVM Maestro E2E verification.
