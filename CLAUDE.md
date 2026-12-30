# Gaveta — contexto do projeto para Claude Code

Este arquivo resume o produto e as decisões atuais para orientar o trabalho no repositório público [hellojuicystudio-rgb/gaveta](https://github.com/hellojuicystudio-rgb/gaveta). Ele é contexto de projeto; não substitui as regras obrigatórias do repositório.

## Antes de qualquer alteração

1. Leia `AGENTS.md`, `docs/arquitetura.md` e `docs/decisoes.md` antes de planejar ou editar código. Se algum deles ainda não existir na cópia de trabalho, peça ao responsável para sincronizar a branch antes de implementar.
2. `AGENTS.md` contém regras obrigatórias. Em conflito, siga-o e registre a divergência em um issue, conforme a regra do próprio arquivo.
3. Trabalhe por módulo e por assunto. Não crie dependência de uma feature para outra, não amplie o MVP por conveniência e não invente decisões técnicas que ainda estão abertas.
4. Relate com precisão o que foi implementado, revisado e testado. Nunca marque como verificado algo que não foi executado.

## Identidade e decisões fixas

- **Produto:** Gaveta, gerenciador de arquivos para Android, open source e em desenvolvimento.
- **Licença do projeto:** `GPL-3.0-only`; o arquivo `LICENSE` contém o texto oficial. Todo novo arquivo de código começa com o identificador SPDX `GPL-3.0-only`.
- **Stack escolhida:** Kotlin, Jetpack Compose, Material 3 e Coroutines/Flow. **minSdk 26**. Base aprovada: AGP 9.4.1, Gradle 9.8.1, Kotlin/KGP 2.5.0 e JDK 17; `compileSdk 36`, `targetSdk 36` e Compose BOM `2026.06.01`.
- **Identidade do pacote:** `applicationId`/package name confirmado pelo titular: `com.hellojuicystudio.gaveta` (2026-12-28).
- **IA:** o aplicativo não terá recursos de IA. Não acrescente funções, telas, textos promocionais ou dependências de IA ao produto.
- **Distribuição planejada:** APK por GitHub Releases; o APK deverá ser gerado por GitHub Actions quando o build/CI forem aprovados. Testes unitários de `core:*` e testes instrumentados ficam no repositório público; consulte `docs/decisoes.md` para a política.
- **Arquitetura:** modular desde o início; desenvolver e revisar por módulo para manter mudanças pequenas e fáceis de manter.
- **Estado atual desta branch:** contém scaffold Gradle, `:core:model` e uma casca Android `:app` com Activity launcher e preview Compose estático. A tela não acessa arquivos ou rede e não implementa operações. O build Android e o APK ainda não foram validados com sucesso; detalhes das tentativas estão em `README.md` e `docs/decisoes.md`.

## Escopo funcional do MVP

### Navegação e operações de arquivos

- Navegar por pastas e permitir seleção múltipla.
- Criar, renomear, copiar, mover e excluir arquivos/pastas, respeitando as capacidades reais de cada origem.
- Desabilitar uma ação não suportada pelo provider e explicar o motivo; não apresentar todos os providers como um filesystem uniforme.
- Toda exclusão exige confirmação explícita. A ação “Limpar”, se implementada, precisa mostrar os itens e pedir revisão/confirmação antes de apagar; seu conjunto exato de regras ainda deve ser decidido.
- Ao mover entre origens, copiar primeiro, verificar o destino (incluindo SHA-256) e só então excluir a origem, com confirmação explícita. Se cópia, verificação ou permissão falhar, preservar a origem e explicar o resultado, inclusive quando restarem duas cópias.

### Armazenamento

- Mostrar capacidade por volume: total, livre, disponível e horário da leitura.
- Separar capacidade do volume de totais de arquivos efetivamente enumerados por origem.
- Rotular os dados por volume/provider/escopo e indicar cobertura parcial, limites, falhas e horário. Nunca somar escopos diferentes nem chamar uma varredura incompleta de “uso total do dispositivo”.

### Atualizações e instalação

- O repositório fixo de releases do produto é `hellojuicystudio-rgb/gaveta`.
- A consulta é iniciada por ação explícita do usuário; stable é o canal padrão e prerelease só é consultado quando o usuário optar explicitamente.
- Planejar cliente REST com paginação, cache por ETag e backoff/limites de taxa. Não embutir token pessoal do GitHub no APK.
- Baixar o APK para área temporária, calcular SHA-256 e comparar com o digest da release quando existir. Digest/checksum não prova sozinho a autenticidade do publicador.
- Antes de oferecer atualização, conferir package name, versão Android e relação de assinatura/linhagem com o app instalado. Bloquear downgrade por padrão. A identidade do pacote, fingerprint/linhagem confiável, rotação e recuperação de chave ainda precisam de decisão e testes.
- Notas de versão são conteúdo remoto não confiável e devem ser exibidas como texto puro, sem HTML executável, JavaScript, bridges ou carregamento automático de conteúdo remoto. Markdown restrito exige nova decisão do titular.
- O MVP instala **APK monolítico**. A instalação só começa após ação explícita e confirmação do usuário; a confirmação do sistema Android continua obrigatória quando solicitada.
- Usar `PackageInstaller.Session`, conferir a permissão de instalação desta origem antes de cada uso e tratar os estados pendente de ação do usuário, concluído, cancelado e falha. Só apresentar sucesso após o resultado terminal do sistema.

O briefing inicial cita uma entrada “Verificar APK” nas configurações, mas não fecha o que ela verifica nem se uma função independente de análise pertence ao MVP. Não existe motor/base antimalware escolhido; não a implemente nem a descreva como antivírus. A verificação geral com `apksig` está fora do MVP. A checagem de compatibilidade do signer para atualizar o próprio Gaveta é um requisito separado e ainda precisa de método e testes.

### Interface e apresentação já definidas

- Tela inicial com saudação breve e convite para organizar arquivos.
- Conteúdo claro, com cantos superiores arredondados; barra de navegação inferior escura.
- Categorias: Recentes, Documentos, Imagens, Vídeos, Músicas, Compactados, APKs e Mais.
- Lista de pastas do armazenamento, com pastas de sistema em estilo neutro; botão central `+` para criar pasta e importar.
- Todo estado deve ter texto e ícone; não depender somente de cor.
- Modo escuro obrigatório. Dynamic color somente no Android 12+; usar paleta fixa abaixo disso e revisar contraste nos dois temas.
- O logo será criado depois e não deve bloquear o desenvolvimento.
- A ação “Cofre” só pode receber esse nome se houver proteção real demonstrável; caso contrário, usar outro nome. A proteção e o comportamento do recurso ainda não estão definidos.

### Ícones selecionados e outras referências visuais

**PixilUI Icons é a fonte escolhida para a base de ícones do app, incluindo navegação e ações.** A licença foi conferida diretamente em `https://github.com/pixilui/pixilui-icons` e no arquivo upstream [`LICENSE`](https://github.com/pixilui/pixilui-icons/blob/main/LICENSE) em 2026-12-28: MIT, `Copyright (c) 2026 PixilUI`. A entrada de atribuição está em `CREDITS.md`. Quando os arquivos de ícones forem incorporados, copiar o texto MIT upstream sem alterações para `third_party/pixilui/LICENSE`. Até agora nenhum asset foi baixado, copiado, adicionado ao repositório ou modificado; modificações de ícones: nenhuma. Se ícones forem alterados no futuro, liste quais e o que mudou em `CREDITS.md`. A pasta upstream `logos/` contém marcas pertencentes às respectivas empresas e não é coberta pela licença MIT do projeto; não use esses logos como assets do Gaveta.

O formato de integração dos ícones PixilUI em Kotlin/Compose e os ícones individuais ainda precisam de validação; a escolha da fonte não autoriza adicionar pacote React/Vue/Svelte nem copiar o catálogo inteiro. **Inter (SIL OFL 1.1) foi aprovada como família tipográfica em 2026-12-29**, mas nenhum arquivo de fonte foi incluído; preserve `LICENSE.txt` upstream quando incorporada. O briefing também cita Lottie; antes de adicioná-lo, confirme versão, licença efetiva e compatibilidade com Android 26, registre em `CREDITS.md` e inclua avisos obrigatórios em `NOTICE`. Não copie código, telas, texto, marcas ou assets de outros projetos. Não incluir sons nesta fase; respeitar redução de movimento.

## Arquitetura planejada

Os módulos e suas fronteiras estão descritos em `docs/arquitetura.md`. A lista planejada é:

- `:app`: montagem da navegação e injeção de dependências; sem regra de negócio.
- `:core:model`, `:core:common`, `:core:designsystem`, `:core:storage`, `:core:operations`, `:core:network` e `:core:apk`.
- `:feature:browser`, `:feature:storage`, `:feature:updates`, `:feature:install` e `:feature:settings`.
- `:testing`: fakes e utilitários compartilhados de teste.

Features podem depender de `core:*`, nunca de outra feature. `core:*` nunca depende de feature. `:core:model` e `:core:common` não dependem de Android nem de outros módulos do projeto. A UI não acessa `ContentResolver`, `File` ou cliente de rede diretamente; usa interfaces de `core:*`. A inclusão de módulo exige atualizar `docs/arquitetura.md` no mesmo commit. Não invente APIs, módulos adicionais ou grafo de dependências concreto sem decisão registrada.

## Segurança, qualidade e contribuição

- Não registre em logs caminhos, nomes de arquivos, URLs de download ou conteúdo de arquivos.
- Não versione chaves de API, tokens, certificados privados ou keystores. A chave de assinatura futura deve ficar em segredo protegido do GitHub Actions, com backup controlado pelo titular.
- Não adicione `QUERY_ALL_PACKAGES` sem justificativa escrita no pull request.
- I/O fora da thread principal, com dispatcher injetado; não fixe `Dispatchers.IO` no código de negócio. Use cancelamento cooperativo em laços longos, `StateFlow` imutável para estado de tela e erros tipados.
- Toda lógica de decisão em `core:*` precisa de teste unitário. Operações de arquivo precisam de testes com provider fake; alterações que toquem SAF ou MediaStore também precisam de teste instrumentado. O teste de arquitetura deve bloquear violações de dependência; lint e formatação precisam passar no CI.
- Testes unitários de `core:*` e testes instrumentados ficam no repositório público; política de execução e proteção de PRs está em `docs/decisoes.md`.
- Commits em Conventional Commits. Um pull request deve tratar um módulo ou assunto, informando o que mudou, por que, como foi testado e riscos. Fluxo esperado: implementação → revisão → correções → merge somente após aprovação e CI verde.

## Fora do MVP

Não implementar sem decisão futura registrada em `docs/decisoes.md`:

- XAPK e APKS; somente APK monolítico faz parte do escopo atual.
- Lixeira própria.
- VirusTotal ou outro serviço remoto de reputação/antimalware.
- Motor local/base de definições antimalware: ainda não escolhidos; não chamar o app de antivírus nem prometer ausência de malware.
- Transferência de arquivos para outros aparelhos ou para a web.
- Verificação geral de assinaturas com `apksig` como funcionalidade do produto; está fora do MVP. Isso não elimina a necessidade de resolver como o updater valida compatibilidade do signer do próprio app.
- Publicação em loja ou página de download independente nesta fase.

A distribuição atual planejada por GitHub Releases não depende de lançar na Play Store. O plano do projeto é avaliar registro do app e chave no Android Developer Console antes da divulgação pública planejada, considerando o rollout de verificação de desenvolvedor do Android; consulte `docs/decisoes.md`. Isso não é trabalho deste commit documental.

## Decisões técnicas que ainda não devem ser inventadas

Continuam pendentes: versões de Coroutines/Flow e outras bibliotecas não selecionadas, APIs concretas entre módulos, política de assinatura/linhagem/rotação/recuperação da chave do updater e contratos de colisão, retomada e resultado parcial. `compileSdk 36`, `targetSdk 36` e BOM `2026.06.01` foram aprovados; o acesso a arquivos usa a estratégia aprovada SAF/MediaStore/área privada, sem acesso amplo. AGP 9.4.1, Gradle 9.8.1 e Kotlin/KGP 2.5.0 estão dentro das faixas publicadas. `applicationId` está confirmado como `com.hellojuicystudio.gaveta`. A casca não afirma suporte universal a providers. O primeiro build/CI Android ainda aguarda revisão do titular; nenhuma execução de CI foi feita nesta branch. Consulte `docs/decisoes.md` para fontes e limites.

## Limites da evidência disponível

Há relatórios técnicos, mas ainda não há build Android bem-sucedido, APK, teste em aparelho/emulador, benchmark, fuzzing, auditoria completa, validação de release ou integração. Duas tentativas locais anteriores: a primeira encontrou um import incorreto de `ComposeView`, depois corrigido; a segunda compilou Kotlin, mas parou no AAPT2 x86-64 em host ARM64. Nenhum APK foi gerado. Os workflows da PR da casca pulam enquanto ela estiver em rascunho. Registre resultados futuros com comandos, arquivos e ambiente efetivamente verificados.
