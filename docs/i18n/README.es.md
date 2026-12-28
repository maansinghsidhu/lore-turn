# LoreTurn — Carril de Iniciativa RPG Offline, Balancierer CR y Códice de Voz para PNJ

**LoreTurn** (`com.northfield.loreturn`) es una pantalla de Dungeon Master y códice de campaña rápido, sin anuncios y offline, construido con Kotlin, Jetpack Compose y Material 3 por **Northfield Software LTD**.

## Funciones Principales
- **Carril de Iniciativa Fijado en el Borde (`CombatDeck`)**: Ordenación de iniciativa consciente de modificadores con reglas de desempate de 5e, gestos de deslizar para daño/curación, absorción de PG temporales, tiradas de salvación contra la muerte, cuenta atrás de condiciones y avisos automáticos de CD de Concentración.
- **Balancierer de Encuentros CR &amp; XP 5e/SRD (`BalancerDeck`)**: Medidor de dificultad animado en vivo (`Trivial` → `Fácil` → `Medio` → `Difícil` → `Mortal`), escala por tamaño y nivel de grupo, presets de oleadas, bestiario de monstruos SRD y despliegue de oleadas en 1 toque.
- **Códice de Notas de Voz para PNJs y Lugares (`CodexDeck`)**: Archivador de PNJs y ubicaciones searchable con sellos de facción/disposición, notas secretas del DM y archivos de notas de voz locales `.m4a` (`RECORD_AUDIO` solicitado bajo demanda).
- **Superpoderes Nativos de Mesa**:
  - Widget de Pantalla de Inicio Jetpack Glance (`LoreTurnTableWidget`)
  - Iconos de Configuración Rápida y Accesos Directos (`CombatRollerTileService`, `shortcuts.xml`)
  - Estandarte de Turno de Jugador Compartible PNG con código QR incrustado (`PlayerTurnBannerExporter`)
- **LoreTurn Pro (Google Play Billing v8)**:
  - Escriba de Lore por Voz Gemini 2.5 Flash y Reequilibrador Dinámico de Encuentros
  - Sincronización Cloud opcional mediante Google Sign-In (inquilino Identity Platform) y Firestore nombrado por usuario
  - Dossieres PDF de Sesión de Campaña formateados y estadísticas de letalidad multikampaña

## Privacidad y Datos Offline
LoreTurn funciona de forma 100% offline sin inicio de sesión obligatorio y sin SDKs de anuncios de terceros. Todas las campañas, estados de combate, notas de PNJ y notas de voz se almacenan localmente en el dispositivo dentro de Room y almacenamiento privado (`filesDir/voice_notes/`).

---
**Desarrollador:** Northfield Software LTD (Birmingham, Reino Unido)  
**Contacto:** `support@northfieldsoftware.co.uk`
