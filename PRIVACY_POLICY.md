# Privacy Policy — LoreTurn

**Effective Date:** December 28, 2026  
**Developer:** Northfield Software LTD (`Maani Singh`)  
**Registered Address:** 89 Queens Head Road, Birmingham, UK  
**Contact Email:** `support@northfieldsoftware.co.uk`  
**Support Phone:** `+447821354276`  
**Canonical URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lore-turn`

## 1. Offline-First Architecture & Zero Forced Accounts
LoreTurn works 100% offline with no mandatory login and zero third-party advertising SDKs. Campaigns, combat initiative state, encounter rosters, NPC notes, and recorded voice-note clips remain stored locally on your device inside Room and app-private storage (`filesDir/voice_notes/`).

## 2. Permissions Used
- **`android.permission.RECORD_AUDIO` (Optional, On-Demand):** Requested only when you tap the **Voice Note** record button on an NPC or Location Codex card to attach a local audio memo. Audio clips stay on-device unless you explicitly invoke Pro AI Lore Scribe transcription.
- **`android.permission.INTERNET` & `ACCESS_NETWORK_STATE`:** Used only for optional Pro features: Google Play Billing verification, optional Google Sign-In Cloud Sync, and optional Gemini 2.5 Flash AI Scribe / Rebalancer calls.

## 3. Optional Pro Cloud Sync & Firebase AI Logic
- **Authentication & Storage:** If you choose to sign in via Google Credential Manager, your account is scoped to LoreTurn's Identity Platform tenant (`lore-turn-x70lf`) and synced exclusively under your user-owned path (`/users/{uid}/...`) in Cloud Firestore (`lore-turn`).
- **Gemini 2.5 Flash (Firebase AI Logic):** When you run Pro AI Lore Scribe or Encounter Rebalancer, only the transcript/prompt or selected clip you submit is sent to Firebase AI Logic to generate your lore card or monster balance suggestion.

## 4. Data Exports & Deletion
You may export campaign data at any time via Markdown, CSV, or PDF, and delete individual combatants, codex entries, or uninstall the app to purge all local data. To request deletion of optional cloud sync records, email `support@northfieldsoftware.co.uk`.
