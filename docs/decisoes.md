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
| Stack e piso | Kotlin, Jetpack Compose, Material 3, Coroutines/Flow e `minSdk 26`. |
| Identidade do pacote | `applicationId`/package name confirmado pelo titular: `com.hellojuicystudio.gaveta` (2026-12-28). |
| Modularidade | Arquitetura modular desde o início; trabalho e revisão organizados por módulo/assunto. Ver [`arquitetura.md`](arquitetura.md). |
| Distribuição | APK via GitHub Releases, com geração futura por GitHub Actions. O repositório público é [hellojuicystudio-rgb/gaveta](https://github.com/hellojuicystudio-rgb/gaveta). Não criar página de download independente nem publicar em loja nesta fase. |
| Testes | Permanecem privados nesta fase. Não colocar testes no repositório público sem decisão posterior explícita. |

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
- Google Fonts foi escolhida como fonte tipográfica; a família ainda não está escolhida. Quando uma família for selecionada e empacotada, preservar no repositório o arquivo de licença exato fornecido no pacote (`OFL.txt` ou `LICENSE.txt`) e registrar família, autoria, versão, origem e licença em `CREDITS.md`. Nenhum arquivo de fonte foi incluído.
- O formato concreto de integração de PixilUI em Kotlin/Compose, os ícones individuais e as versões ainda precisam de validação antes de copiar assets ou adicionar dependência. Lottie (Apache-2.0) foi indicado no briefing para animações pontuais; confirmar versão, licença/aviso do pacote e compatibilidade com Android 26 antes de adoção. Não incluir sons; respeitar redução de movimento com transições simples. Avisos exigidos devem ir para `NOTICE`.

### Qualidade, segurança e colaboração

- Toda lógica de decisão em `core:*` exige teste unitário. Operações de arquivo exigem teste com provider fake; mudanças que toquem SAF ou MediaStore também exigem teste instrumentado. Um teste de arquitetura deve bloquear violações das regras de dependência; lint e formatação devem passar no CI.
- Não registrar caminhos, nomes de arquivos, URLs de download ou conteúdo em logs.
- Não commitar chaves de API, tokens, certificados privados ou keystores. A chave de assinatura futura fica em segredo protegido do GitHub Actions, e o titular mantém backup seguro.
- Não adicionar `QUERY_ALL_PACKAGES` sem justificativa escrita no pull request.
- Commits usam Conventional Commits. Um PR deve alterar um módulo/assunto, explicar o que mudou, por quê, como foi testado e riscos. Fluxo pretendido: desenvolvimento → avaliação/revisão → correções → merge após aprovação e CI verde.
- A entrega final de futuras implementações deve separar: (1) implementado e verificado no código, com arquivo/módulo e teste; (2) verificado por revisão, incluindo arquitetura, licenças, segurança e escopo; (3) pendente de teste real em aparelho/emulador/providers.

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
- Acesso amplo a armazenamento é uma permissão especial e não remove todos os limites do sandbox. A estratégia final por origem — SAF, MediaStore, armazenamento acessível ao app e eventual permissão ampla — segue em aberto. Não declarar cobertura universal antes de testar.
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

## Pendências antes do scaffold e das releases

Não invente estes valores por conveniência. Peça decisão ou registre uma proposta separada quando o trabalho depender deles.

1. `targetSdk` final e versões aprovadas de Gradle, Android Gradle Plugin, Kotlin, JDK, Compose e dependências; ver proposta não aprovada abaixo.
2. Estratégia definitiva de permissões e cobertura: quais origens entram primeiro, onde SAF/MediaStore bastam e se há justificativa para acesso amplo. A recomendação inicial SAF + MediaStore + arquivos privados, sem acesso amplo, ainda não foi aprovada.
3. Contratos entre módulos, modelo de erros e política de conflitos, cancelamento, resultados parciais e retomada em operações de arquivo.
4. Fingerprint/signing lineage do updater, política de rotação, recuperação/backup da chave e forma independente de confiar na release. Nenhum APK ou workflow de release foi testado.
5. Versões concretas, origem e compatibilidade Android das bibliotecas de ícones/animações/fontes citadas.
6. Comportamento detalhado de `Limpar` e definição/proteção necessária para qualquer recurso chamado `Cofre`.
7. Estratégia de registro Android Developer Console e data concreta, acompanhando a expansão de verificação.
8. Matriz de providers/dispositivos e critérios de lançamento. Limites numéricos sugeridos nos relatórios são parâmetros experimentais, não requisitos já aprovados.

## Proposta de base técnica para scaffold (pendente de aprovação)

**Status:** proposta registrada em 2026-12-28; nenhuma configuração de build, workflow ou scaffold foi criada, e nenhum item desta proposta está aprovado. `applicationId`/package name não é pendência: `com.hellojuicystudio.gaveta` foi confirmado pelo titular em 2026-12-28.

A proposta preserva as decisões já fixadas: Kotlin, Jetpack Compose, Material 3, Coroutines/Flow, GPL-3.0-only, ausência de recursos de IA, APK planejado por GitHub Releases e arquitetura modular conforme [`arquitetura.md`](arquitetura.md). Ela não define a estratégia de acesso a arquivos nem altera outras decisões de produto ainda abertas.

As fontes oficiais abaixo foram consultadas em **2026-12-28**. Quando uma fonte exibe uma data própria de atualização ou lançamento, ela também é indicada. Esta tabela registra a proposta submetida para avaliação, não comprova compatibilidade executada no projeto.

| Item | Valor candidato | Fonte oficial e consulta | Risco / estado |
|---|---|---|---|
| `minSdk` | 26 | Valor já fixado no escopo do projeto; a [documentação oficial das plataformas Android](https://developer.android.com/tools/releases/platforms) identifica Android 8.0 como API 26. Consulta: 2026-12-28. | Confirmado como requisito. Exige manter compatibilidade e testes para APIs antigas; nenhum teste em Android 8/API 26 foi executado. |
| `compileSdk` | 36 | [Android 16: notas de versão](https://developer.android.com/about/versions/16/release-notes) e [mudanças para apps que usam API 36](https://developer.android.com/about/versions/16/behavior-changes-16) identificam API 36; [AGP 9.5](https://developer.android.com/build/releases/agp-9-5-0-release-notes) declara suporte máximo à API 37. Consulta: 2026-12-28; a página do AGP indica atualização em 2026-12-24. | Apenas candidato. `compileSdk` 36 permite compilar contra Android 16, mas não decide `targetSdk` nem garante compatibilidade real; a SDK não foi instalada nem testada neste repositório. |
| `targetSdk` | 36, somente como proposta | [Android 16: notas de versão](https://developer.android.com/about/versions/16/release-notes) e [mudanças para apps que usam API 36](https://developer.android.com/about/versions/16/behavior-changes-16). Consulta: 2026-12-28. | **A decisão final continua pendente.** Pode ativar mudanças de comportamento, incluindo edge-to-edge, predictive back e requisitos adaptativos em telas grandes; precisa de avaliação e testes antes da aprovação. |
| Android Gradle Plugin (AGP) | 9.5.3 | [Notas oficiais do AGP 9.5](https://developer.android.com/build/releases/agp-9-5-0-release-notes), que registram 9.5.3 e a matriz de compatibilidade. Consulta: 2026-12-28; atualização indicada pela página: 2026-12-24. | A versão aparece na fonte oficial, mas a combinação proposta **não está dentro das faixas totalmente suportadas publicadas pelo Kotlin Gradle Plugin 2.5.0**: a [matriz oficial de compatibilidade do Kotlin](https://kotlinlang.org/docs/gradle-configure-project.html) lista AGP até 9.4.1. Não tratar o conjunto como compatibilidade confirmada. |
| Gradle | 9.9.4 | [Notas oficiais do Gradle 9.9.4](https://docs.gradle.org/current/release-notes.html), que recomendam essa versão e a identificam como patch de Gradle 9.9.0, lançado em 2026-12-10. Consulta: 2026-12-28. | A combinação com KGP 2.5.0 também excede a faixa totalmente suportada publicada pelo Kotlin (até Gradle 9.8.1). O AGP 9.5, isoladamente, exige Gradle mínimo 9.6; isso não elimina a incompatibilidade de faixa documentada pelo KGP. |
| Kotlin / Kotlin Gradle Plugin | 2.5.0 | [Histórico oficial de releases do Kotlin](https://kotlinlang.org/docs/releases.html) informa lançamento em 2026-12-02 e lista 2.5.0 como a versão 2.5 estável disponível. A [matriz oficial do KGP](https://kotlinlang.org/docs/gradle-configure-project.html) informa faixas totalmente suportadas. Consulta: 2026-12-28. | A versão é estável, mas a combinação proposta com AGP 9.5.3 e Gradle 9.9.4 fica além das faixas totalmente suportadas publicadas: KGP 2.5.0 lista AGP até 9.4.1 e Gradle até 9.8.1. O conjunto precisa ser ajustado ou validado antes de aprovação; nenhuma validação foi executada. |
| JDK usado pelo build | 17 | As [notas oficiais do AGP 9.5](https://developer.android.com/build/releases/agp-9-5-0-release-notes) indicam JDK 17 mínimo e padrão; a [compatibilidade do Gradle 9.9.4](https://docs.gradle.org/current/userguide/compatibility.html) indica execução com JVM 17 a 27. Consulta: 2026-12-28. | Compatível com os requisitos publicados do AGP e do Gradle considerados isoladamente. O JDK do runner ainda não foi configurado nem o build executado. |
| Jetpack Compose / Compose BOM | Nenhum número foi proposto anteriormente; versão **não verificada** para o Gaveta | A [documentação oficial do BOM do Compose](https://developer.android.com/develop/ui/compose/bom) explica o alinhamento de versões e o uso com catálogo Gradle; consulta: 2026-12-28, página atualizada em 2026-12-24. Ela não foi usada nesta proposta para escolher uma versão específica do BOM. | Não há número aprovado ou anteriormente proposto. A compatibilidade da versão escolhida com Kotlin, AGP, Material 3 e `minSdk 26` precisa ser verificada e registrada antes do scaffold. |
| Material 3, Coroutines/Flow e demais bibliotecas | Nenhum número foi proposto; versões **não verificadas** | Nenhuma versão concreta foi selecionada nem pesquisada nesta proposta; fontes/consultas: não aplicável. | Não presumir compatibilidade, licença ou suporte ao Android 26. Escolher e registrar cada dependência e sua licença antes de incluí-la. |

### Outras escolhas de produto ainda pendentes

- **Acesso a arquivos:** SAF, MediaStore e arquivos privados do app, sem acesso amplo, é apenas uma recomendação não aprovada; a estratégia final permanece em aberto.
- **Fonte:** a família Google Fonts ainda não foi escolhida; verificar e preservar a licença do pacote antes de incluir assets.
- **Ações rápidas:** semântica de `Limpar` e qualquer proteção que justificaria o nome `Cofre` continuam em aberto.
- **Atualizador:** política de assinatura/linhagem, rotação/recuperação de chave e confiança independente da release continuam em aberto.

### Compatibilidade e riscos gerais da proposta

As versões de AGP, Gradle e Kotlin foram consultadas individualmente, mas suas faixas de suporte publicadas não se sobrepõem para a combinação inicialmente sugerida (AGP 9.5.3 + Gradle 9.9.4 + KGP 2.5.0). A matriz oficial do KGP 2.5.0 registra suporte total até AGP 9.4.1 e Gradle 9.8.1. Portanto, essa combinação não deve ser tratada como base verificada; é necessário ajustar versões ou receber aprovação explícita para testar uma combinação fora da faixa plenamente suportada. Nenhum build foi realizado.

## O que ainda não foi verificado

Não há código de app, build, teste automatizado executado, teste em aparelho/emulador, fuzzing, benchmark, auditoria completa de dependências/licenças, SBOM, CI, APK ou release do Gaveta. Também não foram verificados providers SAF/MediaStore reais, instalação em Android 8/API 26, comportamento de updater contra release real ou recuperação de processo. As recomendações e exemplos dos relatórios não são resultados de teste do projeto.
