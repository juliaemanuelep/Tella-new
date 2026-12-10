# TELLA — Etapa 2: Estrutura técnica

## Objetivo
Estabelecer a base Android nativa em Kotlin e Jetpack Compose, com navegação e tema centralizados, mantendo o identificador do aplicativo e preparando a preservação de dados e integrações existentes.

## Plataforma e compatibilidade
- Kotlin 2.2.21; Android Gradle Plugin 8.13.2; Java/JVM 17.
- compileSdk/targetSdk 36; minSdk 24.
- Jetpack Compose + Material 3; Navigation Compose; WorkManager; Firebase Auth/Firestore; Coil.
- namespace e applicationId: `com.juliaemanuelep.tella`.
- versionCode inicial de referência: 184. Conferir a versão instalada e o versionCode real antes de qualquer APK de atualização.
- A mesma chave de assinatura original é requisito para atualizar a instalação antiga. Nenhum segredo foi alterado.

## Organização
- `domain/model`: títulos, episódios e estatísticas.
- `domain/library`: regras puras de progresso, duplicidade, merge e estatísticas.
- `domain/repository` e `domain/usecase`: contratos e operações da biblioteca e catálogo.
- `data/local`: leitor legado, gravação protegida e codec do backup.
- `data/remote`: TVmaze, TMDB e Firebase.
- `ui/navigation`, `ui/screens`, `ui/theme`.
- `worker`: verificação diária e notificações.

## Preservação da biblioteca antiga
O app anterior usa SharedPreferences `tella_library`, chave `titles`, recuperação `titles_recovery` e backup corrompido `titles_corrupt_backup`.
- O novo leitor é somente-leitura e distingue dados ausentes de dados corrompidos.
- Se a principal estiver inválida, tenta a recuperação sem modificar nenhuma das cópias.
- Não insere títulos demonstrativos.
- A camada de gravação só aceita escrita quando a principal atual está validada (ou quando ainda não existe biblioteca); guarda a versão anterior validada em `titles_recovery`.
- Se a principal estiver corrompida ou só a recuperação estiver disponível, bloqueia a escrita.
- Nenhuma rotina de importação ou sincronização é executada automaticamente.

## Backup e nuvem
- O codec preserva `app=TELLA`, `backupVersion=1` e os campos do formato anterior.
- O acesso Firestore usa o mesmo caminho `users/{uid}/library/current` e campo `backupJson`.
- Leitura e escrita da nuvem são operações explícitas; a camada não envia dados automaticamente.
- A regra de merge mantém entradas exclusivas, progresso, favoritos e dados existentes. Antes de qualquer sincronização futura, a estratégia será ler ambos os lados, validar, mesclar e só então solicitar confirmação para gravar.

## Catálogos
- TVmaze: busca de séries, episódios regulares por temporada e títulos semelhantes.
- TMDB: busca de filmes em português, com chave fornecida pela configuração local existente.
- Respostas são mapeadas para modelos de catálogo independentes da interface.
- Chamadas de rede executadas em dispatcher IO e com timeout/conferência de HTTP.

## Regras de biblioteca
- IDs únicos, avanço de episódio respeitando limites reais de temporada, marcar temporada, tempo assistido sem estimar duração desconhecida, estatísticas, duplicidade e merge.
- Testes unitários cobrem limites de temporada, conclusão, merge, favoritos, duplicidade, runtime e estatísticas.

## Segurança e validação
- Não desinstalar a versão antiga.
- Não alterar GitHub Secrets nem gerar nova chave.
- CI executa testes e gera somente APK debug temporário; não publica Release nem Play Store.
- Não usar o APK debug como atualização da instalação assinada antiga.
- A Etapa 2 permanece em andamento até CI verde no commit mais recente e validação das integrações.
