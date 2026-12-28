# LoreTurn — Trilho de Iniciativa RPG Offline, Balanceador CR e Códice de Voz para PNJ

**LoreTurn** (`com.northfield.loreturn`) é uma tela de Dungeon Master e códice de campanha rápido, sem anúncios e offline, construído com Kotlin, Jetpack Compose e Material 3 pela **Northfield Software LTD**.

## Principais Recursos
- **Trilho de Iniciativa Fixado na Borda (`CombatDeck`)**: Ordenação de iniciativa ciente de modificadores com regras de desempate de 5e, gestos de deslizar para dano/cura, absorção de PV temporário, testes contra a morte, contagem de condições e avisos automáticos de CD de Concentração.
- **Balanceador de Encontros CR &amp; XP 5e/SRD (`BalancerDeck`)**: Medidor de dificuldade animado ao vivo (`Trivial` → `Fácil` → `Médio` → `Difícil` → `Letal`), escala por tamanho e nível de grupo, predefinições de ondas, bestiário de monstros SRD e implantação de ondas em 1 toque.
- **Códice de Notas de Voz para PNJs e Locais (`CodexDeck`)**: Fichário de PNJs e locais pesquisável com selos de facção, notas secretas do DM e arquivos de notas de voz locais `.m4a` (`RECORD_AUDIO` solicitado sob demanda).
- **Superpoderes Nativos de Mesa**:
- Widget de Tela Inicial Jetpack Glance (`LoreTurnTableWidget`)
- Atalhos de Configuração Rápida e Atalhos de Aplicativo (`CombatRollerTileService`, `shortcuts.xml`)
- Banner de Turno de Jogador Compartilhável PNG com QR code embutido (`PlayerTurnBannerExporter`)
- **LoreTurn Pro (Google Play Billing v8)**:
- Escriba de Lore por Voz Gemini 2.5 Flash e Rebalanceador Dinâmico de Encontros
- Sincronização Cloud opcional via Google Sign-In (inquilino Identity Platform) e Firestore nomeado por usuário
- Dossiês PDF de Sessão de Campanha formatados e estatísticas de letalidade multicampanha

## Privacidade e Dados Offline
O LoreTurn funciona 100% offline sem login obrigatório e sem SDKs de anúncios de terceiros. Campanhas, estados de combate, notas de PNJ e notas de voz gravadas permanecem armazenados localmente no seu dispositivo dentro do Room e armazenamento privado (`filesDir/voice_notes/`).

---
**Desenvolvedor:** Northfield Software LTD (Birmingham, Reino Unido)  
**Contato:** `support@northfieldsoftware.co.uk`
