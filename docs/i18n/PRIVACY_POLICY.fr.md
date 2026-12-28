# Politique de Confidentialité — LoreTurn

**Date d’Entrée en Vigueur :** 28 décembre 2026  
**Développeur :** Northfield Software LTD (`Maani Singh`)  
**Adresse Enregistrée :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**E-mail de Support :** `support@northfieldsoftware.co.uk`  
**Téléphone de Support :** `+447821354276`  
**URL Canonique :** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lore-turn`

## 1. Architecture Offline-First et Zéro Compte Obligatoire
LoreTurn fonctionne 100% hors-ligne sans connexion obligatoire ni SDK publicitaire tiers. Les campagnes, les états d’initiative de combat, les listes de rencontres, les notes de PNJ et les notes vocales enregistrées restent stockés localement sur votre appareil dans Room et le stockage privé de l’application (`filesDir/voice_notes/`).

## 2. Permissions Utilisées
- **`android.permission.RECORD_AUDIO` (Optionnel, Sur Demande) :** Demandé uniquement lorsque vous appuyez sur le bouton d’enregistrement de **Note Vocale** sur une carte de PNJ ou de lieu pour joindre un mémo audio local. Les clips audio restent sur l’appareil, sauf si vous invoquez explicitement la transcription Pro AI Lore Scribe.
- **`android.permission.INTERNET` et `ACCESS_NETWORK_STATE` :** Utilisés exclusivement pour les fonctionnalités Pro optionnelles : vérification Google Play Billing, synchronisation Cloud optionnelle avec Google Sign-In et appels optionnels au Scribe / Rééquilibreur Gemini 2.5 Flash AI.

## 3. Synchronisation Cloud Pro Optionnelle et Firebase AI Logic
- **Authentification et Stockage :** Si vous choisissez de vous connecter via Google Credential Manager, votre compte est associé au locataire de la plateforme d’identité de LoreTurn (`lore-turn-x70lf`) et synchronisé exclusivement sous votre chemin utilisateur (`/users/{uid}/...`) dans Cloud Firestore (`lore-turn`).
- **Gemini 2.5 Flash (Firebase AI Logic) :** Lorsque vous exécutez le Scribe de Lore Pro ou le Rééquilibreur de Rencontres, seule la transcription/prompt ou le clip sélectionné soumis est transmis à Firebase AI Logic pour générer votre fiche de lore ou suggestion d’équilibrage de monstres.

## 4. Exportations de Données et Suppression
Vous pouvez exporter les données de campagne à tout moment via Markdown, CSV ou PDF, et supprimer des combattants individuels, des entrées de codex ou désinstaller l’application pour purger toutes les données locales. Pour demander la suppression des enregistrements de synchronisation cloud optionnels, envoyez un e-mail à `support@northfieldsoftware.co.uk`.
