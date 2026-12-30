# Decisões e pendências do Gaveta

## Como interpretar este registro

Este arquivo separa decisões do titular de evidências técnicas e propostas. Uma recomendação dos relatórios não vira requisito sem aprovação. Quando este documento, um relatório antigo ou uma ideia de implementação parecer ampliar o MVP, prevalecem as decisões fixas abaixo e o `AGENTS.md`; divergências devem ser registradas em issue conforme as regras do repositório. Atualize este arquivo no mesmo assunto/PR quando uma decisão de produto mudar.

**Estados usados:**

- **Confirmado:** escolha aprovada pelo titular; não reabrir sem pedido explícito.
- **Fato técnico:** comportamento documentado por fonte externa; não é teste do Gaveta.
- **Recomendação:** caminho sugerido por pesquisa; não está adotado por si só.
- **Em aberto:** exige escolha do titular ou verificação antes de implementação.
- **Não verificado:** ainda não houve teste/auditoria do projeto.

## Decisões confirmadas

### Produto, plataforma e licença

| Tema | Decisão confirmada |
|---|---|
| Nome e propósito | **Gaveta**, gerenciador de arquivos Android open source. |
| Licença | **GPL-3.0-only**. O texto oficial está em `LICENSE`. Arquivos de código novos começam com SPDX `GPL-3.0-only`. |
| IA | O produto não terá funções de IA; não criar recursos, telas, textos ou dependências de IA. |
| Stack e piso | Kotlin, Jetpack Compose, Material 3, Coroutines/Flow e `minSdk 26`. Compose BOM `2026.06.01` aprovada; dependência/versão concreta de Coroutines/Flow e bibliotecas adicionais seguem pendentes. |
| Base técnica de build | **AGP 9.4.1 + Gradle 9.8.1 + Kotlin/KGP 2.5.0**, aprovados pelo titular em 2026-12-28; JDK 17; `compileSdk 36` e `targetSdk 36`, confirmados em 2026-12-29 e reafirmados em 2026-12-30; Compose BOM `2026.06.01`, aprovada em 2026-12-30. |
| Identidade do pacote | `applicationId`/package name confirmado pelo titular: `com.hellojuicystudio.gaveta` (2026-12-28). |
| Modularidade | Arquitetura modular desde o início; trabalho e revisão organizados por módulo/assunto. Ver [`arquitetura.md`](arquitetura.md). |
| Distribuição | APK via GitHub Releases, com geração futura por GitHub Actions. O repositório público é [hellojuicystudio-rgb/gaveta](https://github.com/hellojuicystudio-rgb/gaveta). Não criar página de download independente nem publicar em loja nesta fase. |
| Testes | **Regra de testes privados revogada pelo titular em 2026-12-29:** os testes unitários de `core:*` e os testes instrumentados ficam no repositório público. A execução em emulador, proteção de PRs e registro de falhas físicas estão descritos em “Testes públicos, emulador e registro de falhas”. |

### MVP: arquivos e armazenamento

1. Navegar por pastas e permitir seleção múltipla.
2. Criar, renomear, copiar, mover e excluir arquivos e pastas.
3. Toda exclusão exige confirmação explícita do usuário.
4. Ações dependem das capacidades de cada origem. O que não for suportado deve ficar desabilitado com explicação; não fingir acesso universal.
5. Ao mover entre origens, copiar, verificar o destino por SHA-256 e só então excluir a origem, também com confirmação. Se a verificação falhar, preservar a origem.
6. O painel mostra capacidade por volume (total, livre, disponível e horário) separada dos totais enumerados de arquivos. Totais enumerados devem ser rotulados pela origem e marcar cobertura parcial. Não somar escopos diferentes como “uso total”.

### MVP: atualização e instalação

- O atualizador consulta o repositório fixo de GitHub Releases do Gaveta; iniciar a busca exige ação do usuário.
- Stable é o padrão; prerelease só quando o usuário escolher essa opção explicitamente.
- Requisitos aprovados: cache por ETag, tratamento de limites/backoff, download do APK para área temporária, cálculo de SHA-256 e comparação com o digest publicado quando existir.
- Antes de oferecer atualização, validar package name, versão e compatibilidade de assinatura com o app instalado; bloquear downgrade por padrão. A política de signer/linhagem ainda precisa de detalhamento e teste.
- Notas de versão são texto inerte, nunca HTML executável.
- O MVP instala **APK monolítico** pelo `PackageInstaller.Session`. Verificar a permissão de instalação desta origem antes de cada uso; nenhuma instalação começa sem ação explícita e confirmação do usuário. A confirmação do sistema Android também deve ser respeitada. Só reportar sucesso depois do resultado final.
- Estados mínimos do fluxo de instalação: aguardando ação do usuário, concluído, cancelado e falha.

O briefing inicial cita uma entrada “Verificar APK” nas configurações, mas não define seu comportamento nem confirma se uma função independente de análise pertence ao MVP. O motor/base antimalware não foi escolhido, e não se deve apresentar essa entrada como antivírus. A verificação geral com `apksig` está fora do MVP; a validação do signer necessária ao updater é uma pendência separada.

### UI, acessibilidade visual e recursos de apresentação

- Tela inicial com saudação breve e convite para organizar arquivos; conteúdo claro com cantos superiores arredondados e barra inferior escura.
- Categorias previstas: Recentes, Documentos, Imagens, Vídeos, Músicas, Compactados, APKs e Mais.
- Lista de pastas do armazenamento com pastas do sistema em estilo neutro; botão central `+` para criar pastas e importar.
- Todo estado inclui texto e ícone, não apenas cor. Modo escuro é obrigatório; dynamic color somente a partir do Android 12, com paleta fixa abaixo disso e contraste revisado nos dois temas.
- O logo será criado depois e não bloqueia o desenvolvimento.
- `Limpar` deve sempre permitir revisar o que será removido e pedir confirmação. A semântica exata da ação ainda precisa ser delimitada; não implica lixeira própria.
- O nome `Cofre` só pode ser usado se existir proteção real. Sem decisão e implementação de proteção verificável, escolher outro nome.
- **PixilUI Icons é a fonte escolhida** para a base de ícones, incluindo barra de navegação e ações. O repositório oficial [`pixilui/pixilui-icons`](https://github.com/pixilui/pixilui-icons) e seu arquivo [`LICENSE`](https://github.com/pixilui/pixilui-icons/blob/main/LICENSE) foram consultados em **2026-12-28**; o projeto declara MIT com `Copyright (c) 2026 PixilUI`. A atribuição planejada consta em `CREDITS.md`. Nenhum asset foi baixado, copiado, commitado ou modificado até agora; modificações de ícones: nenhuma. Quando os arquivos forem adicionados, preservar o texto MIT upstream sem alterações em `third_party/pixilui/LICENSE` e registrar ícones modificados. O upstream esclarece que logos em `logos/` pertencem às respectivas empresas e não são cobertos por essa licença; não usar esses logos no Gaveta.
- **Inter foi aprovada como fonte tipográfica em 2026-12-29**, sob SIL Open Font License 1.1. Usar o projeto oficial `rsms/inter` como origem dos arquivos e manter o arquivo upstream `LICENSE.txt`, sem renomeá-lo, em `third_party/inter/LICENSE.txt` quando a fonte for incorporada. Nenhum arquivo de fonte foi adicionado ao repositório.
- O formato concreto de integração de PixilUI em Kotlin/Compose, os ícones individuais e eventuais versões de biblioteca/dependência ainda precisam de validação antes de copiar assets ou adicionar dependência. Coroutines/Flow seguem sem dependência ou versão concreta selecionada; confirmar licença e compatibilidade com Android 26 antes da adoção. Lottie (Apache-2.0) foi indicado no briefing, mas não adotado; confirmar versão, licença/aviso do pacote e compatibilidade com Android 26 antes de qualquer inclusão. Não incluir sons; respeitar redução de movimento com transições simples. Avisos exigidos devem ir para `NOTICE`.

### Qualidade, segurança e colaboração

- Toda lógica de decisão em `core:*` exige teste unitário. Operações de arquivo exigem teste com provider fake; mudanças que toquem SAF ou MediaStore também exigem teste instrumentado. Um teste de arquitetura deve bloquear violações das regras de dependência; a implementação atual de `verifyArchitecture` cobre apenas dependências/imports proibidos em `:core:model`. Lint e formatação devem passar no CI.
- **Decisão do titular (2026-12-29):** `Release.tag` não pode estar vazio ou conter só espaços. Em `ReleaseAsset`, nome vazio/só espaços ou SHA-256 não vazio malformado deve resultar em `InvalidReleaseAssetException`.
- Não registrar caminhos, nomes de arquivos, URLs de download ou conteúdo em logs.
- Não commitar chaves de API, tokens, certificados privados ou keystores. A chave de assinatura futura fica em segredo protegido do GitHub Actions, e o titular mantém backup seguro.
- Não adicionar `QUERY_ALL_PACKAGES` sem justificativa escrita no pull request.
- Commits usam Conventional Commits. Um PR deve alterar um módulo/assunto, explicar o que mudou, por quê, como foi testado e riscos. Fluxo pretendido: desenvolvimento → avaliação/revisão → correções → merge após aprovação e CI verde.
- A entrega final de futuras implementações deve separar: (1) implementado e verificado no código, com arquivo/módulo e teste; (2) verificado por revisão, incluindo arquitetura, licenças, segurança e escopo; (3) pendente de teste real em aparelho/emulador/providers.

### Testes públicos, emulador e registro de falhas

- **Decisão do titular (2026-12-29):** os testes unitários de `core:*` e os testes instrumentados ficam no repositório público. Esta decisão revoga explicitamente a regra anterior de manter os testes privados.
- Os testes instrumentados **deverão** rodar em emulador Android no runner padrão hospedado do GitHub Actions, somente em pull requests. Esta política continua futura: há workflow de CI desde a PR #7 para o scaffold JVM, mas ainda não há emulador nem testes instrumentados configurados.
- **Custo dos runners — pesquisa do Diretor, consultada em 2026-12-29:** a documentação oficial de [seleção de runner para um job](https://docs.github.com/en/actions/how-tos/write-workflows/choose-where-workflows-run/choose-the-runner-for-a-job) e a documentação oficial de [cobrança do GitHub Actions](https://docs.github.com/en/billing/concepts/product-billing/github-actions) informam que runners padrão hospedados são gratuitos e ilimitados em repositórios públicos e que runners maiores são cobrados. Esta base não se aplica a runners maiores nem a serviços de terceiros; não há afirmação de gratuidade para outra ferramenta de emulador.
- Testes instrumentados executados em workflows acionados por `pull_request` não usarão secrets e não exigirão permissão de escrita no repositório. Para PRs de forks, esse evento usa um `GITHUB_TOKEN` somente de leitura e não disponibiliza os demais secrets.
- Não use `pull_request_target` para executar código ou testes da PR: esse evento pode dar ao workflow acesso aos secrets e a um token com permissões do repositório base. Consulte a documentação oficial do GitHub sobre [uso seguro de pull_request_target](https://docs.github.com/en/actions/reference/security/securely-using-pull_request_target).
- Testes em aparelhos físicos são conduzidos pelo titular. Falhas observadas nesses testes devem ser registradas em [`bugs.md`](bugs.md); resultados aprovados não entram neste registro.

## Fora do MVP

Estes itens não devem ser implementados sem decisão futura registrada neste arquivo:

- XAPK e APKS; por ora, somente APK monolítico.
- Lixeira própria.
- VirusTotal ou serviço de reputação/antimalware remoto.
- Motor/base de definições de antivírus local: ainda não escolhidos. Não chamar o app de antivírus nem prometer que um APK está livre de malware.
- Transferências para outros aparelhos ou para a web.
- Verificação geral de assinaturas com `apksig` como funcionalidade do produto. A necessidade distinta do updater de conferir compatibilidade do signer do próprio app permanece no escopo; seu método, lineage e testes estão em aberto.
- Publicação em loja e página de download independente nesta fase.

O **registro no Android Developer Console deve ser planejado**, mas não bloqueia a criação do repositório nem a distribuição atual por GitHub Releases. Planejar a inscrição antes da divulgação pública do app/da necessidade de preservar o fluxo normal de instalação, acompanhando a documentação vigente; registro e data de execução ainda não foram concluídos.

## Fatos técnicos documentados e limites para o projeto

Estes itens vêm das fontes listadas e dos relatórios técnicos. Eles ajudam a desenhar e testar o app, mas não significam que o Gaveta já os implemente.

### Acesso a arquivos e armazenamento

- **SAF não dá acesso geral:** concede acesso aos documentos/árvores escolhidos e as operações/capacidades variam por provider. Grants podem ser revogados ou deixar de corresponder ao mesmo item; renomear pode devolver outra URI. Consulte [Acessar documentos e outros arquivos com SAF](https://developer.android.com/training/data-storage/shared/documents-files) e a [API DocumentsContract](https://developer.android.com/reference/android/provider/DocumentsContract).
- **MediaStore cobre coleções de mídia indexadas**, não todos os documentos do aparelho. Android também limita árvores que podem ser escolhidas pelo SAF em versões modernas. Consulte [Acessar arquivos de mídia com MediaStore](https://developer.android.com/training/data-storage/shared/media).
- Acesso amplo a armazenamento é uma permissão especial e não remove todos os limites do sandbox; o titular aprovou não usá-lo. A estratégia aprovada é SAF para seleção pelo usuário, MediaStore para leitura de mídia e área privada do app. As capacidades ainda variam por provider e precisam ser testadas; não declarar cobertura universal.
- `StatFs`/`StorageStatsManager` medem capacidade/estatísticas de volume; não equivalem à soma dos arquivos enumerados pelo app. Leituras podem ser lentas e devem ocorrer fora da thread principal. Consulte [StatFs](https://developer.android.com/reference/android/os/StatFs) e [StorageStatsManager](https://developer.android.com/reference/android/app/usage/StorageStatsManager).

### Releases, versão e confiança do APK

- GitHub Releases expõe releases, não necessariamente toda tag; `latest` tem semântica própria e não deve ser tratado como maior `versionCode`. Listagens podem exigir paginação; a REST API tem limites e recomenda cache/ETag e tratamento de `Retry-After`/403/429. Fontes: [REST Releases](https://docs.github.com/en/rest/releases/releases), [paginação REST](https://docs.github.com/en/rest/using-the-rest-api/using-pagination-in-the-rest-api) e [limites REST](https://docs.github.com/en/rest/using-the-rest-api/rate-limits-for-the-rest-api).
- `versionName`/tag é apresentação; elegibilidade de update deve considerar `longVersionCode` e metadados do APK. O repositório não deve embutir token pessoal do GitHub.
- Digest SHA-256 pode estar ausente e, quando publicado no mesmo canal, ajuda a detectar corrupção mas não prova autenticidade independente do canal. Assinatura APK prova uma relação criptográfica com uma chave, não identidade civil do autor nem que o app seja benigno. Consulte [assinatura de APK no Android](https://source.android.com/docs/security/features/apksigning).
- A pesquisa não confirmou `apksig` como compatível em runtime Android API 26; portanto a verificação geral via `apksig` continua fora do MVP. Não afirmar compatibilidade sem prova.

### Instalação e execução no Android

- Instalação por origem desconhecida exige configuração/consentimento por app-fonte em Android compatível; a permissão deve ser verificada antes do uso. Consulte [`canRequestPackageInstalls()`](https://developer.android.com/reference/android/content/pm/PackageManager#canRequestPackageInstalls()).
- `PackageInstaller.Session` tem resultado assíncrono; estado pendente de ação do usuário não é sucesso. Consulte [PackageInstaller.Session](https://developer.android.com/reference/android/content/pm/PackageInstaller.Session).
- Nenhum teste do Gaveta confirmou comportamento em fabricantes, políticas corporativas, API 26 ou versão recente.

### Registro Android

A documentação Android consultada informa que a verificação de desenvolvedor se expande gradualmente a partir de 2027 e descreve fluxo avançado para apps open source não registrados. O calendário exato por país e a data em que será necessário para a experiência planejada não foram confirmados para o projeto. Fontes: [FAQ de verificação de desenvolvedor](https://developer.android.com/developer-verification/guides/faq), [guia para apps open source](https://developer.android.com/developer-verification/guides/open-source-app-registration) e [expansão prevista](https://developer.android.com/blog/posts/android-developer-verification-2027).

### VirusTotal

VirusTotal está fora do MVP. A pesquisa encontrou restrições da Public API e lacunas de privacidade/retensão para lookup de hash; não presumir que BYO key resolva elegibilidade, nem integrar API ou busca web. Fontes: [Public vs Premium API](https://docs.virustotal.com/reference/public-vs-premium-api), [API Overview](https://docs.virustotal.com/docs/api-overview) e [relatório por hash](https://docs.virustotal.com/reference/file-info).

## Pendências para o módulo Android e as releases

Não invente estes valores por conveniência. Peça decisão ou registre uma proposta separada quando o trabalho depender deles.

1. Contratos entre módulos, modelo de erros e política de conflitos, cancelamento, resultados parciais e retomada em operações de arquivo.
2. Fingerprint/signing lineage do updater, política de rotação, recuperação/backup da chave e forma independente de confiar na release. Nenhum APK ou workflow de release foi testado.
3. Integração, versões e compatibilidade Android de PixilUI e Lottie; dependência/versão, licença e compatibilidade de Coroutines/Flow; incorporação dos arquivos aprovados de Inter.
4. Comportamento detalhado de `Limpar` e definição/proteção necessária para qualquer recurso chamado `Cofre`.
5. Estratégia de registro Android Developer Console e data concreta, acompanhando a expansão de verificação.
6. Matriz de providers/dispositivos e critérios de lançamento. Limites numéricos sugeridos nos relatórios são parâmetros experimentais, não requisitos já aprovados.

## Base técnica e escolhas ainda pendentes para o módulo Android

**Status:** em 2026-12-28, o titular confirmou **AGP 9.4.1, Gradle 9.8.1 e Kotlin/KGP 2.5.0** como base técnica. `applicationId`/package name está confirmado como `com.hellojuicystudio.gaveta`. A PR #7 integrou wrapper Gradle, scaffold JVM e CI; sua validação cobriu `:core:model`, 10 testes JVM e checks. Esta branch acrescenta `:app` como casca Compose estática e workflows com gate de draft; nenhum build Android/CI foi executado nesta etapa e nenhum APK foi produzido.

O registro preserva as decisões já fixadas: Kotlin, Jetpack Compose, Material 3, Coroutines/Flow, GPL-3.0-only, ausência de recursos de IA, APK planejado por GitHub Releases e arquitetura modular conforme [`arquitetura.md`](arquitetura.md). `compileSdk 36`, `targetSdk 36` e a estratégia de acesso a arquivos descrita abaixo foram aprovados em 2026-12-29; a BOM Compose `2026.06.01` foi aprovada em 2026-12-30. JDK 17 permanece como registrado; versões de Coroutines/Flow e outras decisões de produto continuam pendentes.

As fontes oficiais da base AGP/Gradle/KGP foram consultadas em **2026-12-28**. As fontes de Compose BOM e metadados dos AARs foram consultadas em **2026-12-30**. O titular aprovou `compileSdk 36` e `targetSdk 36` em 2026-12-29, reafirmou esses valores em 2026-12-30 e aprovou a BOM `2026.06.01` em 2026-12-30. A validação da PR #7 cobriu apenas o scaffold JVM; ela não comprova compatibilidade ou build Android.

| Item | Valor / estado atual | Fonte oficial e consulta | Risco / estado |
|---|---|---|---|
| `minSdk` | 26 | Valor já fixado no escopo do projeto; a [documentação oficial das plataformas Android](https://developer.android.com/tools/releases/platforms) identifica Android 8.0 como API 26. Consulta: 2026-12-28. | Confirmado como requisito. Exige manter compatibilidade e testes para APIs antigas; nenhum teste em Android 8/API 26 foi executado. |
| `compileSdk` | **36 — confirmado em 2026-12-29, reafirmado em 2026-12-30** | [Android 16: notas de versão](https://developer.android.com/about/versions/16/release-notes) e [mudanças para apps que usam API 36](https://developer.android.com/about/versions/16/behavior-changes-16) identificam API 36; [AGP 9.4](https://developer.android.com/build/releases/agp-9-4-0-release-notes) declara suporte máximo à API 37. Consulta técnica: 2026-12-28; decisão/reafirmação do titular: 2026-12-29 e 2026-12-30. | Aprovado pelo titular. Android SDK Platform 36 ainda não foi usada em um build Android bem-sucedido neste repositório; a decisão não comprova compatibilidade real do app. |
| `targetSdk` | **36 — confirmado em 2026-12-29, reafirmado em 2026-12-30** | [Android 16: notas de versão](https://developer.android.com/about/versions/16/release-notes) e [mudanças para apps que usam API 36](https://developer.android.com/about/versions/16/behavior-changes-16). Consulta técnica: 2026-12-28; decisão/reafirmação do titular: 2026-12-29 e 2026-12-30. | Aprovado pelo titular. Pode ativar mudanças de comportamento, incluindo edge-to-edge, predictive back e requisitos adaptativos em telas grandes; essas mudanças ainda precisam de avaliação e testes no app. |
| Android Gradle Plugin (AGP) | **9.4.1 — confirmado em 2026-12-28** | O [Google Maven metadata](https://dl.google.com/dl/android/maven2/com/android/tools/build/gradle/maven-metadata.xml) lista o artefato `com.android.tools.build:gradle:9.4.1`; as [notas do AGP 9.4](https://developer.android.com/build/releases/agp-9-4-0-release-notes) indicam Gradle mínimo 9.6.0, JDK 17 e API máxima 37. A [matriz do KGP](https://kotlinlang.org/docs/gradle-configure-project.html) lista AGP até 9.4.1. Consulta: 2026-12-28; notas atualizadas em 2026-12-24; metadata `lastUpdated` 2026-12-28 14:09:16 UTC. | Aprovado pelo titular; dentro do limite máximo do KGP 2.5.0 e com suporte publicado à API 36. As notas cobrem a linha AGP 9.4; o artefato exato 9.4.1 foi confirmado no repositório oficial. A PR #7 validou apenas o scaffold JVM; não houve build Android. |
| Gradle | **9.8.1 — confirmado em 2026-12-28** | [Notas do Gradle 9.8.1](https://docs.gradle.org/9.8.1/release-notes.html) e [índice oficial de releases](https://gradle.org/releases/) listam 9.8.1 (2026-10-07); a [matriz de compatibilidade 9.8.1](https://docs.gradle.org/9.8.1/userguide/compatibility.html) indica JVM 17–27. Consulta: 2026-12-28. | Aprovado pelo titular; dentro do limite máximo do KGP 2.5.0 e acima do mínimo 9.6.0 do AGP 9.4. A série já tem o patch 9.8.2 (2026-10-19), que corrige um falso aviso de estabilidade do grafo; foi mantido 9.8.1 por ser o teto publicado do KGP. Reavaliar se a matriz do KGP mudar. |
| Kotlin / Kotlin Gradle Plugin | **2.5.0 — confirmado em 2026-12-28** | O [histórico oficial de releases do Kotlin](https://kotlinlang.org/docs/releases.html) informa lançamento em 2026-12-02 e lista 2.5.0 como versão estável. A [matriz oficial do KGP](https://kotlinlang.org/docs/gradle-configure-project.html), datada de 2026-11-16, informa suporte total a Gradle 8.14–9.8.1 e AGP 8.8.2–9.4.1. Consulta: 2026-12-28. | Aprovado pelo titular. AGP 9.4.1 e Gradle 9.8.1 ficam nos limites superiores publicados para KGP 2.5.0; o AGP exige Gradle mínimo 9.6.0, atendido por 9.8.1. A matriz confirma alinhamento das versões; a PR #7 validou apenas `:core:model` como JVM, não um app Android. |
| JDK usado pelo build | 17 | As [notas do AGP 9.4](https://developer.android.com/build/releases/agp-9-4-0-release-notes) indicam JDK 17 mínimo e padrão; a [matriz do Gradle 9.8.1](https://docs.gradle.org/9.8.1/userguide/compatibility.html) indica execução com JVM 17–27. Consulta: 2026-12-28; notas do AGP atualizadas em 2026-12-24. | O scaffold JVM foi validado na PR #7; isso não constitui validação de build Android ou compatibilidade do app. |
| Jetpack Compose / Compose BOM | **2026.06.01 — aprovada em 2026-12-30** | [Compose BOM mapping](https://developer.android.com/develop/ui/compose/bom/bom-mapping) e [POM oficial no Google Maven](https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/2026.06.01/compose-bom-2026.06.01.pom), consultados em 2026-12-30: UI/Foundation 1.11.4 e Material3 1.4.0. Metadados Android AAR oficiais dos três artefatos diretos declaram `minCompileSdk=35`. O [guia oficial de migração do Compose Compiler](https://kotlinlang.org/docs/compose-compiler-migration-guide.html) confirma que o plugin acompanha e é compatível com a mesma versão do Kotlin; consulta em 2026-12-30. | A seleção aprovada é compatível com o `compileSdk 36` segundo os metadados dos AARs diretos. Isso não prova o grafo transitivo nem substitui um build; o primeiro CI Android continua bloqueado até a revisão do titular. |
| Coroutines/Flow e demais bibliotecas | Dependência e versões concretas ainda não selecionadas. | Integração, licença e compatibilidade com Android 26 não foram confirmadas. | Registrar a origem, versão e licença de cada dependência antes de incluí-la; não presumir compatibilidade ou adoção. |

### Outras escolhas de produto ainda pendentes

- **Acesso a arquivos:** SAF para seleção pelo usuário, MediaStore para leitura de mídia e área privada do app, sem acesso amplo ao armazenamento — aprovado em 2026-12-29.
- **Fonte:** Inter, sob SIL OFL 1.1, aprovada em 2026-12-29. Distribuir a partir do projeto oficial `rsms/inter` e manter o arquivo upstream `LICENSE.txt`, sem renomeá-lo, em `third_party/inter/LICENSE.txt` quando os arquivos forem incorporados.
- **Ações rápidas:** semântica de `Limpar` e qualquer proteção que justificaria o nome `Cofre` continuam em aberto.
- **Atualizador:** política de assinatura/linhagem, rotação/recuperação de chave e confiança independente da release continuam em aberto.

### Compatibilidade e riscos da base técnica

As versões aprovadas (AGP 9.4.1 + Gradle 9.8.1 + KGP 2.5.0) ficam dentro das faixas publicadas da matriz oficial do KGP 2.5.0; o Gradle escolhido também supera o mínimo 9.6.0 indicado pelo AGP 9.4. O Gradle 9.8.2 é patch posterior ao teto 9.8.1 da matriz do KGP e permanece risco para reavaliação quando a matriz mudar. `compileSdk 36` e `targetSdk 36` estão aprovados. A BOM `2026.06.01` foi selecionada após consulta ao mapeamento e aos metadados AAR: UI/Foundation 1.11.4 e Material3 1.4.0 declaram `minCompileSdk=35`, inferior a 36; em comparação, BOM 2026.08.00 mapeia UI/Foundation 1.12.0, cujos AARs declaram `minCompileSdk=37`. Esta evidência cobre os artefatos diretos consultados, não todo o grafo de dependências. Em tentativas locais anteriores, o Kotlin compilou, mas AAPT2 x86-64 parou em host ARM64; nenhum APK foi gerado. A PR #7 validou apenas o scaffold JVM.

## O que ainda não foi verificado

A casca Android `:app` e o workflow Android estão nesta branch, mas ainda não há build Android bem-sucedido, APK ou release do Gaveta, nem testes instrumentados, teste em aparelho/emulador, fuzzing, benchmark, auditoria completa de dependências/licenças ou SBOM. Duas tentativas locais anteriores: a primeira falhou por import incorreto de `ComposeView`, corrigido depois; a segunda compilou Kotlin, mas AAPT2 x86-64 parou ao executar em host ARM64. Nenhum APK foi gerado. O CI da casca não foi iniciado e os jobs pulam enquanto a PR estiver em rascunho; o primeiro build Android aguarda revisão do titular. A PR #7 cobriu apenas `:core:model`, 10 testes JVM e checks. Também não foram verificados providers SAF/MediaStore reais, instalação em Android 8/API 26, updater contra release real ou recuperação de processo.

### Decisões e histórico de build/acesso registrados em 2026-12-29 e 2026-12-30

- `compileSdk` 36 e `targetSdk` 36, confirmados em 2026-12-29 e reafirmados em 2026-12-30.
- Acesso a arquivos: SAF para seleção pelo usuário, MediaStore para leitura de mídia e área privada do app; sem acesso amplo ao armazenamento.
- Compose BOM `2026.06.01`, aprovada em 2026-12-30; mapeia UI/Foundation 1.11.4 e Material3 1.4.0, com `minCompileSdk=35` nos metadados dos AARs Android diretos consultados. O build integral ainda não foi verificado.
- Fonte: Inter (SIL OFL 1.1), aprovada pelo titular em 2026-12-29, distribuída a partir do projeto oficial `rsms/inter`, com o arquivo upstream `LICENSE.txt`, sem renomear, em `third_party/inter/LICENSE.txt`.
- Limpar: pendente de definição pelo titular. Não implementar.
- Cofre: fora do escopo por enquanto. Não implementar.
