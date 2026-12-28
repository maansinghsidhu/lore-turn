# Política de Privacidad — LoreTurn

**Fecha de Vigencia:** 28 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (`Maani Singh`)  
**Dirección Registrada:** 89 Queens Head Road, Birmingham, Reino Unido  
**Correo de Soporte:** `support@northfieldsoftware.co.uk`  
**Teléfono de Soporte:** `+447821354276`  
**URL Canónica:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lore-turn`

## 1. Arquitectura Offline-First y Cero Cuentas Obligatorias
LoreTurn funciona 100% offline sin inicio de sesión obligatorio y sin SDKs de publicidad de terceros. Las campañas, el estado de iniciativa de combate, los rosters de encuentros, las notas de PNJ y las notas de voz grabadas permanecen almacenados localmente en su dispositivo dentro de Room y almacenamiento privado de la app (`filesDir/voice_notes/`).

## 2. Permisos Utilizados
- **`android.permission.RECORD_AUDIO` (Opcional, Bajo Demanda):** Se solicita únicamente cuando pulsa el botón de grabación de **Nota de Voz** en una tarjeta de PNJ o ubicación para adjuntar un memo de audio local. Los clips de audio permanecen en el dispositivo a menos que invoque explícitamente la transcripción Pro de AI Lore Scribe.
- **`android.permission.INTERNET` y `ACCESS_NETWORK_STATE`:** Se utilizan exclusivamente para funciones Pro opcionales: verificación de Google Play Billing, sincronización opcional en la nube con Google Sign-In y llamadas opcionales a Gemini 2.5 Flash AI Scribe / Rebalancer.

## 3. Sincronización Pro Cloud opcional y Firebase AI Logic
- **Autenticación y Almacenamiento:** Si decide iniciar sesión mediante Google Credential Manager, su cuenta se asocia al inquilino de la plataforma de identidad de LoreTurn (`lore-turn-x70lf`) y se sincroniza exclusivamente bajo su ruta propiedad del usuario (`/users/{uid}/...`) en Cloud Firestore (`lore-turn`).
- **Gemini 2.5 Flash (Firebase AI Logic):** Cuando ejecuta el Scribe de Lore Pro o el Reequilibrador de Encuentros, solo la transcripción/prompt o el clip seleccionado que envíe se transmite a Firebase AI Logic para generar su ficha de lore o sugerencia de balance de monstruos.

## 4. Exportaciones de Datos y Eliminación
Puede exportar los datos de su campaña en cualquier momento mediante Markdown, CSV o PDF, y eliminar combatientes individuales, entradas del códice o desinstalar la aplicación para purgar todos los datos locales. Para solicitar la eliminación de registros de sincronización en la nube opcionales, envíe un correo a `support@northfieldsoftware.co.uk`.
