# TELLA — Etapa 1: Análise e preparação

## Objetivo
Reconstruir o TELLA em um novo repositório Android nativo com Kotlin e Jetpack Compose, usando o HTML de referência enviado como fonte visual e preservando as funcionalidades e os dados existentes. O repositório antigo permanece como backup e não deve ser alterado durante esta reconstrução.

## Repositórios
- Novo projeto: https://github.com/juliaemanuelep/Tella-new
- Projeto antigo (somente referência/backup): https://github.com/juliaemanuelep/Tella

## Referência visual
Arquivo analisado: `Séries – app de acompanhamento (1).html` (270 linhas).

Diretrizes visuais extraídas:
- Interface mobile, largura de referência até 460 px.
- Tema claro: fundo cinza muito claro, cartões brancos, texto preto/cinza.
- Destaque amarelo; verde para estado concluído/assistido.
- Tema escuro alternativo.
- Cabeçalho com menu lateral; navegação inferior com Minha lista, Filmes, Descobrir e Perfil.
- Cartazes verticais/retangulares, com cantos discretamente arredondados.
- Estética compacta inspirada no TV Time.

## Telas e fluxos identificados no HTML
1. **Minha lista**: abas Para assistir e Em breve; lista de episódios com série, temporada/episódio, título e ação de marcar como visto.
2. **Filmes**: abas Para assistir e Lançamentos; itens de filmes com gênero, título, duração/ano e estado assistido.
3. **Descobrir**: busca de séries e filmes; seções Séries para você e Séries em alta; abertura de detalhes e ação de adicionar.
4. **Detalhes da série**: cabeçalho/hero, abas Episódios e Sobre, temporadas e episódios individuais.
5. **Perfil**: capa, avatar, nome, episódios assistidos, tempo gasto, progresso das séries, filmes, favoritos e acesso às configurações.
6. **Menu lateral**: Perfil, Na lista, Filmes, Painel, Explorar, Configurações e Ajuda e avaliação.
7. **Configurações**: tema escuro, aviso de novos episódios e ocultar spoilers.

O HTML é um protótipo visual. Há dados demonstrativos, textos de exemplo e ações locais que não constituem integrações reais. Esses dados não devem ser migrados como biblioteca real nem aparecer na versão final.

## Auditoria técnica do Android antigo
Projeto Android em Kotlin/Jetpack Compose, namespace/applicationId `com.juliaemanuelep.tella`, minSdk 24, compile/target SDK 36 e JVM 17.

Componentes e integrações encontrados:
- **TVmaze**: busca de séries, episódios, temporadas, sugestões e títulos semelhantes.
- **TMDB**: busca de filmes, sugestões, títulos semelhantes e informações de lançamentos; chave configurada nas preferências locais.
- **Persistência local**: SharedPreferences `tella_library`, coleção de títulos e cópia de recuperação; preferências em `tella_settings`.
- **Backup JSON**: formato TELLA, backupVersion 1, com dados de títulos.
- **Firebase Authentication / Google Sign-In** e **Cloud Firestore**: sincronização em `users/{uid}/library/current`, campo `backupJson`.
- **Notificações**: WorkManager com verificação periódica de 24 horas; TVmaze para séries e TMDB para filmes; deduplicação de notificações.
- **Atualizador**: consulta GitHub Releases e fluxo de download/instalação de APK.
- **Lógica de biblioteca**: avanço de episódios, marcar temporada como assistida, histórico, cálculo de tempo assistido, estatísticas, favoritos e prevenção de duplicatas.

## Dados que precisam ser preservados
A estrutura antiga armazena, entre outros:
- Identificador local, nome, ano, gênero e tipo.
- Status, temporada e episódio.
- Pendências e quantidade de episódios assistidos.
- Avaliação, URL do pôster e sinopse.
- ID e origem do catálogo (TVmaze/TMDB).
- Data do último episódio assistido.
- Favorito e minutos assistidos.

O backup atual usa `app=TELLA` e `backupVersion=1`. A migração deve ler e validar os dados antes de qualquer gravação, manter cópia de segurança e nunca substituir uma biblioteca existente por dados de demonstração ou uma lista vazia em caso de falha.

## Matriz inicial de cobertura

| Área | HTML de referência | Android antigo | Diretriz para o novo |
|---|---|---|---|
| Minha lista / episódios | Visual e interação demonstrativa | Implementado | Reproduzir o visual e preservar a lógica real |
| Próximos episódios | Dados demonstrativos | Integração e notificações | Manter dados reais e atualização automática |
| Filmes | Visual e interação demonstrativa | TMDB e biblioteca | Reproduzir visual e manter integração |
| Descobrir | Busca/áreas de sugestões demonstrativas | Busca e sugestões de catálogo | Implementar filtros e recomendações acordados |
| Detalhes/temporadas | Estrutura demonstrativa | Detalhes e episódios via TVmaze | Reproduzir a hierarquia visual com dados reais |
| Perfil/estatísticas | Progresso, tempo e favoritos demonstrativos | Estatísticas e favoritos | Preservar cálculos e ações funcionais |
| Configurações | Tema, avisos, spoilers | Preferências e configurações existentes | Consolidar sem perder opções necessárias |
| Backup/sincronização | Não implementado no HTML | Backup local e Firebase | Preservar e testar migração |
| Notificações | Apenas controle visual | WorkManager e APIs | Preservar e validar |
| Atualização do APK | Não implementada | GitHub Releases | Reavaliar para o novo repositório sem publicar na Play Store |

## Requisitos adicionais já definidos para o TELLA
Além do que aparece no HTML:
- Aplicativo pessoal, sem recursos sociais, comentários, avaliações públicas ou comunidade.
- Não incluir recomendação de onde assistir/plataformas de streaming.
- Descobrir com filtros Todas, Animes e Reality Shows.
- Sugestões em grade de três cartazes por fileira, com títulos; cartazes quadrados conforme solicitação anterior para essa tela.
- Recomendações de títulos semelhantes por gênero, incluindo a seção “Outras pessoas também assistiram”.
- Minha lista com Watch List/Para assistir e Upcoming/Em breve; manter seções Watch Next e Haven't Started conforme o desenho funcional aprovado.
- Filmes em aba própria; manter a apresentação de cartazes e o gesto de puxar para baixo para consultar o histórico recente, sem botão WATCHED.
- Perfil com capa, resumo de estatísticas, conquistas, favoritos e listas personalizadas.
- Estatísticas detalhadas abertas ao tocar em Tempo assistido; não criar botões separados de progresso e gêneros na tela de estatísticas.
- Não incluir calendário.
- Atualização/verificação diária de lançamentos e episódios.
- Não inserir conteúdo fictício no produto final.

## Cuidados de compatibilidade e segurança
- Não alterar o repositório antigo.
- Não apagar nem resetar biblioteca, favoritos, histórico, backups ou sincronização.
- Para atualização instalada sobre a versão anterior, manter o mesmo applicationId e a mesma chave de assinatura. Não regenerar chave nem alterar GitHub Secrets.
- Não copiar cegamente configurações Firebase: validar o vínculo do app Android e o package name antes de reutilizar.
- Não disponibilizar APK antes de build e testes concluídos com sucesso.
- Não publicar na Play Store.
- Não solicitar ao usuário que edite YAML ou código manualmente; realizar alterações pelo fluxo autorizado de GitHub quando disponível.

## Pontos pendentes para fechar a Etapa 1
- Confirmar formalmente o acesso de escrita do conector ao repositório novo.
- Registrar este relatório no repositório novo.
- Na Etapa 2, definir a arquitetura e validar o plano de migração/compatibilidade antes de implementar telas.

## Critério de saída da Etapa 1
A análise visual e técnica está concluída. A etapa só será considerada administrativamente encerrada quando este relatório estiver registrado no repositório novo e os pontos de acesso/compatibilidade estiverem confirmados.
