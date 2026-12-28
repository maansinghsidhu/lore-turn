# LoreTurn (`lore-turn`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #89 of 150 (Wave 3 · Position #29/30)
- **Package ID:** `com.northfield.loreturn`
- **Google Play Title (`<= 30` chars):** `LoreTurn: D&D Combat & Codex`
- **Cluster & Pillar:** `C5` — Filmmaking, Writing, Miniature Painting, Tabletop & Visual Art Studios (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **92/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `lore-turn-x70lf`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `lore-turn`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lore-turn`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Fast offline RPG initiative rail, encounter CR balancer, NPC voice-note binder & lore codex.
- **Competitor Gap Verified:** D&D DM tracker apps on Google Play suffer from cluttered, laggy multi-menu UIs that stall combat, rigid initiative rollers that ignore monster dexterity modifiers, and bloated subscription paywalls when DMs just want fast offline turn tracking, CR balancing, and quick NPC/lore notes.
- **Primary ASO Keyword:** `dnd initiative tracker offline`
- **Secondary ASO Keywords:** `dm encounter builder cr calculator`, `tabletop rpg campaign lore app`, `5e combat tracker no ads`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Dual-Rail Combat & Codex Deck**
- **Design Archetype:** Dark-Parchment DM Screen & Tactile Turn Rail
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F7F3EA` · Dark Surface: `#18151A`
  - Primary Accent: `#8E243B` · Secondary Accent: `#C29545`
- **Typography Pairing:** Cinzel (Display) + Source Sans 3 (Body) + JetBrains Mono (HP, AC & Initiative) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Edge-pinned animated Initiative Turn Rail with swipe-to-damage/heal HP gesture pills & live encounter difficulty gauge bar
- **Native Android Superpower:** Quick Settings / App Shortcut instant Combat Roller plus Shareable Live Player-View Turn Banner PNG/QR snapshot for the physical table
- **Permissions Policy:** `android.permission.RECORD_AUDIO`

## 3. Core Pure-Kotlin Domain Engine
Offline 5e/SRD encounter XP multiplier & CR difficulty threshold calculator (Trivial/Easy/Medium/Hard/Deadly), modifier-aware initiative sorter with tie-breaker rules, concentration/condition round-countdown tracker, and offline NPC/location codex linked to local voice-note audio clips.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline modifier-aware Initiative Tracker with tap-to-damage HP, death saves & condition countdowns (zero login)
- Accurate Party-size & Level Encounter CR/XP Difficulty Balancer with wave presets
- Offline NPC & Location Codex with local microphone voice-note attachment per NPC
- One-tap Markdown/text session recap & encounter stat-block export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`loreturn_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`loreturn_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`loreturn_pro_lifetime`): `$59.99`
- **Pro Features:**
- Gemini 2.5 Flash Voice-Note-to-Lore Scribe & Dynamic Encounter Rebalancer
- Multi-campaign backup & tablet/phone table sync via Google Sign-In & Firestore
- Formatted PDF Campaign Session Dossier & printable Monster/NPC Stat-Card deck export
- Campaign combat lethality stats, custom SRD/homebrew bestiary presets, and multi-party roster matrix
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash Encounter & Session-Voice Scribe: transcribes/summarizes post-session DM voice notes into structured NPC cards, quest hooks, and lore codex entries, or re-balances an encounter's monster counts for a custom party level/size.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`campaigns`, `encounters`, `combatants`, `npcs`, `lore_entries`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `app-security-audit`
- `android-qa-testing`
- `marketplace-review-checklists`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-loreturn-initiative-combat.yaml`
- `.maestro/02-loreturn-cr-encounter-balance.yaml`
- `.maestro/03-loreturn-npc-voicenote-codex.yaml`
