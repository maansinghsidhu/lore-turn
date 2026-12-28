# LoreTurn (`com.northfield.loreturn`) — Bespoke Design Identity

## 1. Visual Archetype & Brand Mood
- **Archetype:** *Dark-Parchment DM Screen & Tactile Turn Rail* (Editorial Ink meets Tactile Tabletop Instrument).
- **Mood:** Candlelit leather-bound DM screen, crimson wax initiative markers, burnished brass CR gauges, and razor-sharp tabular numbers that stay legible across a dim gaming table or bright afternoon living room.
- **Zero Template Clones:** Every screen, navigation rail, canvas widget, and card anatomy is authored specifically for **LoreTurn**.

## 2. Navigation Paradigm: Dual-Rail Combat & Codex Deck
- **Compact Phones (`< 720.dp`):**
  - **Edge-Pinned Vertical Initiative Turn Rail** anchored on the start edge of the active Combat Deck, paired with a compact DM Screen header (`statusBarsPadding()`) and a crisp 4-tab bottom Deck Bar:
    1. **Combat** (`CombatDeckScreen`) — Edge-pinned Initiative Turn Rail + swipe-to-damage/heal HP gesture pills, condition countdown rings, death save pips, concentration DC banners, and Live Table Share Banner/QR snapshot.
    2. **Balancer** (`BalancerDeckScreen`) — Live 5e/SRD Encounter XP & CR Difficulty Gauge Canvas, party level/size controls, wave presets, SRD bestiary quick-adds, and Gemini 2.5 Flash Encounter Rebalancer.
    3. **Codex** (`CodexDeckScreen`) — Offline NPC & Location Binder with disposition seals, secret DM notes, quest hooks, local `MediaRecorder` voice-note clips, and Gemini 2.5 Flash Voice-Note-to-Lore Scribe.
    4. **Dossier** (`DossierDeckScreen`) — Multi-campaign selector, lethality stats, Markdown/CSV/PDF exports, Pro Play Billing v8 upgrade & Debug Pro Preview toggle, optional Google Credential Manager + Tenant Firebase Auth cloud sync, and Material You toggle.
- **Tablets / Expanded Width (`>= 720.dp`):**
  - Side-by-side **Dual-Rail Combat & Codex Deck** showing the Initiative Turn Rail + Combat Arena simultaneously alongside the Balancer or Codex inspector pane.

## 3. Verified Light & Dark Color System (`>= 4.5:1` WCAG Contrast)
- **Brand Palette (Default — Material You Dynamic Color is an optional toggle in Dossier Settings):**
  - **Light Mode (Sunlit Parchment):**
    - `Background / Surface`: `#F7F3EA` (Warm Parchment)
    - `SurfaceContainer`: `#EFE8D8` (Aged Vellum)
    - `SurfaceContainerHigh`: `#E4DAC4` (Tactile Cardstock)
    - `OnSurface`: `#1D1815` (Iron Gall Ink — `14.1:1` on `#F7F3EA`)
    - `OnSurfaceVariant`: `#554B43` (Sepia Charcoal — `7.3:1` on `#F7F3EA`)
    - `Primary`: `#8E243B` (Crimson Wax Seal — `7.2:1` with `#FFFFFF` `OnPrimary`)
    - `Secondary`: `#785616` (Antique Brass Text — `5.9:1` on `#F7F3EA`; `#C29545` used for decorative brass borders/gauge fills paired with `#1D1815` dark ink)
    - `Tertiary`: `#2E5A4C` (Emerald Vial — `7.2:1` with `#FFFFFF`)
    - `Error`: `#A32020` (`6.7:1` on `#F7F3EA`)
  - **Dark Mode (Candlelit Obsidian DM Screen):**
    - `Background / Surface`: `#18151A` (Obsidian Slate)
    - `SurfaceContainer`: `#231E26` (Smoked Slate)
    - `SurfaceContainerHigh`: `#2E2832` (Raised Slate)
    - `OnSurface`: `#F3ECE0` (Warm Ivory — `14.3:1` on `#18151A`)
    - `OnSurfaceVariant`: `#C7BCAE` (Parchment Ash — `9.2:1` on `#18151A`)
    - `Primary`: `#E26D85` (Luminous Ruby — `5.5:1` on `#18151A`)
    - `PrimaryContainer`: `#8E243B` (`OnPrimaryContainer = #FFF4F6`, `7.4:1`)
    - `Secondary`: `#D9AC5B` (Burnished Brass — `8.1:1` on `#18151A`)
    - `Tertiary`: `#67B89C` (Verdant Potion — `7.8:1` on `#18151A`)
    - `Error`: `#F28B82` (`7.3:1` on `#18151A`)

## 4. Typography & Tabular Numerals
- **Display Font:** `Cinzel` (`res/font/cinzel_bold.ttf`) — campaign headers, encounter names, and section seals.
- **Body Font:** `Source Sans 3` (`res/font/source_sans_3_regular.ttf`) — crisp readable descriptions, NPC lore, and action labels.
- **Numeric / Stat Font:** `JetBrains Mono` (`res/font/jetbrains_mono_regular.ttf`) with `fontFeatureSettings = "tnum"` on ALL HP counters, AC badges, initiative totals, XP budgets, CR multipliers, round timers, and pricing.
- **150% Font-Scale Resilience:** Every button, chip, and card uses `heightIn(min = 48.dp)`, flexible wrapping (`FlowRow` / `weight(1f)`), and scrollable containers so `fontScale = 1.5f` never clips text.

## 5. Signature Compose `Canvas` Controls & Haptics
1. **Edge-Pinned `InitiativeTurnRailCanvas` + Swipe-to-Damage/Heal Gesture Pills:**
   - Custom `Canvas` vertical turn track with crimson active-turn beacon, brass round tick marks, and per-combatant HP arc gauges.
   - Horizontal swipe gesture (`detectHorizontalDragGestures`) on HP gesture pills with spring physics + `HapticFeedbackType.TextHandleMove` / `LongPress` (swipe left to deal damage, swipe right to heal) alongside deterministic quick-tap `-5 / -1 / +1 / +5` pills.
2. **Live `EncounterDifficultyGaugeCanvas`:**
   - Animated custom `Canvas` arc/bar gauge plotting Adjusted XP across Trivial, Easy, Medium, Hard, and Deadly zones with a brass needle indicator and threshold markers.

## 6. Native Android Superpowers
1. **Jetpack Glance Home Screen Widget (`LoreTurnTableWidget`):** Live round, active combatant, HP/AC, and "Next on Deck" preview directly on the home screen.
2. **Quick Settings Tile (`CombatRollerTileService`):** Launches LoreTurn directly into the Instant Combat Roller (`d20` / initiative / damage die modal) from Android Quick Settings.
3. **App Shortcuts (`res/xml/shortcuts.xml`):** *Quick Combat Roll* and *New Encounter*.
4. **Shareable Live Player-View Turn Banner PNG + QR Snapshot:** Generates a styled high-contrast parchment PNG turn-order board with an embedded QR code matrix rendered on Android `Canvas` and shares via `FileProvider`.
