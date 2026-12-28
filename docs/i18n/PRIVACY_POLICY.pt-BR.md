# Política de Privacidade — LoreTurn

**Data de Vigência:** 28 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (`Maani Singh`)  
**Endereço Registrado:** 89 Queens Head Road, Birmingham, Reino Unido  
**E-mail de Suporte:** `support@northfieldsoftware.co.uk`  
**Telefone de Suporte:** `+447821354276`  
**URL Canônica:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lore-turn`

## 1. Arquitetura Offline-First e Zero Contas Obrigatórias
O LoreTurn funciona 100% offline, sem login obrigatório e sem SDKs de publicidade de terceiros. Campanhas, estados de iniciativa de combate, listas de encontros, notas de PNJ e notas de voz gravadas permanecem armazenados localmente no seu dispositivo dentro do Room e armazenamento privado do aplicativo (`filesDir/voice_notes/`).

## 2. Permissões Utilizadas
- **`android.permission.RECORD_AUDIO` (Opcional, Sob Demanda):** Solicitado apenas quando você toca no botão de gravação de **Nota de Voz** em um cartão de PNJ ou local para anexar um memorando de áudio local. Os clipes de áudio permanecem no dispositivo, a menos que você invoque explicitamente a transcrição Pro do AI Lore Scribe.
- **`android.permission.INTERNET` e `ACCESS_NETWORK_STATE`:** Usados exclusivamente para recursos Pro opcionais: verificação do Google Play Billing, sincronização opcional na nuvem com o Google Sign-In e chamadas opcionais para o Gemini 2.5 Flash AI Scribe / Rebalancer.

## 3. Sincronização Cloud Pro Opcional e Firebase AI Logic
- **Autenticação e Armazenamento:** Se você optar por entrar via Google Credential Manager, sua conta é associada ao locatário da plataforma de identidade do LoreTurn (`lore-turn-x70lf`) e sincronizada exclusivamente sob o seu caminho de usuário (`/users/{uid}/...`) no Cloud Firestore (`lore-turn`).
- **Gemini 2.5 Flash (Firebase AI Logic):** Quando você executa o Scribe de Lore Pro ou o Rebalanceador de Encontros, apenas a transcrição/prompt ou o clipe selecionado enviado é transmitido para o Firebase AI Logic para gerar sua ficha de lore ou sugestão de balanceamento de monstros.

## 4. Exportações de Dados e Exclusão
Você pode exportar os dados da campanha a qualquer momento via Markdown, CSV ou PDF, e excluir combatentes individuais, entradas do códice ou desinstalar o aplicativo para purgar todos os dados locais. Para solicitar a exclusão de registros de sincronização em nuvem opcionais, envie um e-mail para `support@northfieldsoftware.co.uk`.
