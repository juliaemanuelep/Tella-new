# TELLA — Etapa 2: Estrutura técnica

## Objetivo
Estabelecer a base Android nativa em Kotlin e Jetpack Compose, com navegação e tema centralizados, mantendo o identificador do aplicativo e preparando a preservação de dados e integrações existentes.

## Decisões técnicas iniciais

### Plataforma
- Android nativo.
- Kotlin 2.2.21.
- Android Gradle Plugin 8.13.2.
- Java/JVM 17.
- compileSdk/targetSdk 36; minSdk 24.
- Jetpack Compose + Material 3.
- Navigation Compose para rotas.
- WorkManager para tarefas periódicas.
- Firebase Auth/Firestore para manter o serviço de conta e sincronização.
- Coil para imagens remotas.

### Identidade e compatibilidade
- namespace e applicationId: `com.juliaemanuelep.tella`.
- versionCode inicial reservado: 184, acima do último build antigo auditado (run 183).
- A mesma chave de assinatura original é requisito para instalar uma atualização sobre a versão antiga.
- O workflow inicial é apenas de validação; não publica Release e não usa uma chave de assinatura nova.
- O APK de depuração gerado pelo workflow não deve ser instalado sobre a versão de produção antiga.

### Arquitetura proposta
Separação por responsabilidades, a ser expandida gradualmente:
- `data/local`: leitura e gravação da biblioteca local e preferências.
- `data/remote`: clientes TVmaze, TMDB e Firebase.
- `domain/model`: modelos da biblioteca, episódios, temporadas e estatísticas.
- `domain/repository`: contratos e regras de acesso aos dados.
- `domain/usecase`: operações como avançar episódio, marcar temporada, favoritos e cálculo de estatísticas.
- `ui/navigation`: destinos e navegação Compose.
- `ui/screens`: telas e componentes visuais.
- `ui/theme`: paletas clara/escura, tipografia e formas.
- `worker`: verificação automática de lançamentos e notificações.

A primeira base implementada mantém a navegação e o tema isolados. As camadas de dados e domínio serão incorporadas sem apagar ou substituir a biblioteca existente.

## Estratégia de preservação de dados
- Manter o mesmo applicationId para permitir a atualização in-place quando a assinatura original estiver disponível.
- Não desinstalar a versão antiga durante a migração.
- Preservar os nomes de SharedPreferences `tella_library` e `tella_settings`, além das chaves existentes, enquanto o acesso local compatível é implementado.
- Preservar o formato de backup `app=TELLA`, `backupVersion=1`.
- Preservar Firebase project/app já associado ao package name.
- Antes de qualquer migração de formato, criar e validar backup; não iniciar com biblioteca de demonstração nem substituir dados em falha de leitura.
- Não alterar GitHub Secrets nem regenerar o keystore.

## Tema
Tokens base derivados do HTML de referência:
- Claro: background #F4F4F4, surface #FFFFFF, texto #111111, secundário #8A8A8A, amarelo #FFD60A, verde #34C518.
- Escuro: background #0D0D0D, surface #1B1B1B, texto #F2F2F2, secundário #8D8D8D, amarelo #FFD60A, verde #34C518.

## Navegação inicial
- Minha lista.
- Filmes.
- Descobrir.
- Perfil.
- Configurações pelo menu lateral.
- Rota preparada para detalhes.

## Validação
O workflow de CI deve executar `gradle :app:testDebugUnitTest` e `gradle :app:assembleDebug`, publicando somente o APK como artefato temporário de validação. Não criar Release nem publicar em loja nesta etapa.

## Pendências antes de encerrar a Etapa 2
- Confirmar build verde no GitHub Actions.
- Corrigir eventuais erros de compilação.
- Confirmar navegação e adaptação básica em telas móveis.
- Implementar os repositórios e a camada de domínio com compatibilidade de dados.
- Testar a leitura da biblioteca existente antes de ativar qualquer gravação/migração.
- Validar que as configurações Firebase correspondem ao mesmo applicationId e projeto antigo.

A Etapa 2 não será considerada concluída até o build e os testes passarem.

## Implementação adicional — camada de domínio e legado
- Modelo `TellaTitle`, `TellaEpisode` e `TellaLibraryStats` separado da interface.
- Regras de biblioteca em funções independentes e cobertas por testes unitários.
- `LegacyLibraryReader` lê as preferências antigas sem qualquer escrita, distingue ausência de dados e corrupção e tenta a cópia de recuperação apenas para leitura.
- `TellaBackupCodec` mantém o formato de backup versão 1.
- Contrato de repositório e casos de uso iniciais criados.
- Nenhuma migração automática ou gravação foi ativada.
