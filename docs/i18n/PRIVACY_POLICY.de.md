# Datenschutzrichtlinie — LoreTurn

**Gültigkeitsdatum:** 28. Dezember 2026  
**Entwickler:** Northfield Software LTD (`Maani Singh`)  
**Eingetragene Adresse:** 89 Queens Head Road, Birmingham, Vereinigtes Königreich  
**Support-E-Mail:** `support@northfieldsoftware.co.uk`  
**Support-Telefon:** `+447821354276`  
**Kanonische URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lore-turn`

## 1. Offline-First Architektur &amp; Keine Zwangskonten
LoreTurn arbeitet zu 100% offline ohne obligatorische Anmeldung und ohne Werbe-SDKs von Drittanbietern. Kampagnen, Initiative-Zustände, Begegnungs-Rosters, NSC-Notizen und aufgenommene Sprachnotizen verbleiben lokal auf Ihrem Gerät in Room und im privaten App-Speicher (`filesDir/voice_notes/`).

## 2. Verwendete Berechtigungen
- **`android.permission.RECORD_AUDIO` (Optional, auf Anfrage):** Wird nur angefordert, wenn Sie auf einer NSC- oder Ortskarte auf die Schaltfläche **Sprachnotiz** tippen, um ein lokales Audiomemo anzuhängen. Audioclips verbleiben auf dem Gerät, es sei denn, Sie rufen explizit die Pro AI Lore Scribe Transkription auf.
- **`android.permission.INTERNET` &amp; `ACCESS_NETWORK_STATE`:** Werden ausschließlich für optionale Pro-Funktionen verwendet: Google Play Billing Verifizierung, optionaler Cloud-Sync mit Google Sign-In und optionale Gemini 2.5 Flash AI Scribe / Balancer Aufrufe.

## 3. Optionaler Pro Cloud-Sync &amp; Firebase AI Logic
- **Authentifizierung &amp; Speicher:** Wenn Sie sich über den Google Credential Manager anmelden, wird Ihr Konto dem Identitätsplattform-Tenant von LoreTurn (`lore-turn-x70lf`) zugeordnet und ausschließlich unter Ihrem benutzerspezifischen Pfad (`/users/{uid}/...`) in Cloud Firestore (`lore-turn`) synchronisiert.
- **Gemini 2.5 Flash (Firebase AI Logic):** Wenn Sie den Pro AI Lore Scribe oder den Begegnungs-Balancierer ausführen, wird nur das von Ihnen eingereichte Transkript/der Prompt oder der ausgewählte Clip an Firebase AI Logic übertragen, um Ihre Lore-Karte oder den Monster-Balance-Vorschlag zu generieren.

## 4. Datenexporte &amp; Löschung
Sie können Kampagnen-Daten jederzeit über Markdown, CSV oder PDF exportieren und einzelne Kämpfer, Kodex-Einträge löschen oder die App deinstallieren, um alle lokalen Daten zu löschen. Um die Löschung optionaler Cloud-Sync-Einträge anzufordern, senden Sie eine E-Mail an `support@northfieldsoftware.co.uk`.
