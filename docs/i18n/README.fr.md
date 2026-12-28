# LoreTurn — Piste d’Initiative RPG Offline, Équilibreur CR et Codex Vocal pour PNJ

**LoreTurn** (`com.northfield.loreturn`) est un écran de Maître du Donjon et codex de campagne rapide, sans publicité et hors-ligne, conçu avec Kotlin, Jetpack Compose et Material 3 par **Northfield Software LTD**.

## Fonctionnalités Principales
- **Piste d’Initiative Épinglée sur le Bord (`CombatDeck`)**: Tri d’initiative conscient des modificateurs avec règles d’égalité 5e, gestes de glissement pour dégâts/soins, absorption de PV temporaires, jets de sauvegarde contre la mort, compte à rebours des conditions et invites automatiques de DD de Concentration.
- **Équilibreur de Rencontres CR &amp; XP 5e/SRD (`BalancerDeck`)**: Jauge de difficulté animée en direct (`Trivial` → `Facile` → `Moyen` → `Difficile` → `Mortel`), mise à l’échelle par taille et niveau du groupe, préréglages de vagues, bestiaire de monstres SRD et déploiement de vagues en 1 touche.
- **Codex de Notes Vocales pour PNJ et Lieux (`CodexDeck`)**: Classeur de PNJ et de lieux consultable avec sceaux de faction, notes secrètes du DM et fichiers de notes vocales locaux `.m4a` (`RECORD_AUDIO` demandé à la demande).
- **Superpouvoirs Natifs de Table**:
- Widget d’Écran d’Accueil Jetpack Glance (`LoreTurnTableWidget`)
- Boutons de Paramètres Rapides et Raccourcis d’Application (`CombatRollerTileService`, `shortcuts.xml`)
- Bannière de Tour de Joueur Partageable PNG avec code QR intégré (`PlayerTurnBannerExporter`)
- **LoreTurn Pro (Google Play Billing v8)**:
- Scribe de Lore Vocal Gemini 2.5 Flash et Rééquilibreur Dynamique de Rencontres
- Synchronisation Cloud optionnelle via Google Sign-In (locataire Identity Platform) et Firestore nommé par utilisateur
- Dossiers PDF de Session de Campagne formatés et statistiques de léthalité multicampagne

## Confidentialité et Données Hors-Ligne
LoreTurn fonctionne 100% hors-ligne sans connexion obligatoire et sans SDK publicitaire tiers. Les campagnes, les états de combat, les notes de PNJ et les notes vocales enregistrées restent stockés localement sur votre appareil dans Room et le stockage privé (`filesDir/voice_notes/`).

---
**Développeur :** Northfield Software LTD (Birmingham, Royaume-Uni)  
**Contact :** `support@northfieldsoftware.co.uk`
