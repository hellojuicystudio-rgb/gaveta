# Créditos e origem de assets

Este arquivo registra fontes de assets e dependências planejadas ou incorporadas ao Gaveta. Uma fonte escolhida não significa que seus arquivos já foram copiados para o repositório ou integrados ao app.

## Solar Icons — iconografia incorporada ao app

- **Uso:** ícones do app em estilo Outline e transição Outline → Bold para a aba selecionada na dock (`res/drawable/solar_<nome>_outline.xml` e `res/drawable/solar_<nome>_bold.xml`).
- **Autor/copyright:** 480 Design (`Solar Icon Set`).
- **Licença:** CC BY 4.0 (Creative Commons Attribution 4.0 International), compatível com atribuição.
- **Origem:** pacote `@iconify-json/solar` via jsDelivr CDN.
- **Modificações:** convertidos de SVG para Android Vector Drawable (`<vector>`) mantendo geometria original e cor tintável (`#FFFFFFFF`).

## PixilUI Icons — referência histórica

- **Uso:** origem oficial dos ícones do app completo, adaptados para uso em Kotlin e Jetpack Compose, incluindo navegação, categorias e ações.
- **Autor/copyright:** PixilUI — `Copyright (c) 2026 PixilUI`.
- **Licença:** MIT, conforme o arquivo [`LICENSE`](https://github.com/pixilui/pixilui-icons/blob/main/LICENSE) upstream, consultado em **2026-12-28**.
- **Origem:** [github.com/pixilui/pixilui-icons](https://github.com/pixilui/pixilui-icons).
- **Atribuição e texto da licença:** preservar a atribuição de copyright acima e o texto integral da licença MIT upstream, sem alterações, em `third_party/pixilui/LICENSE` quando os assets forem incorporados.
- **Estado:** PixilUI é a fonte oficial escolhida para a iconografia do app. Nenhum ícone foi baixado, copiado, adicionado ao repositório ou modificado. A seleção dos ícones individuais e a integração em Kotlin/Compose ainda precisam de validação. **Modificações de ícones: nenhuma até agora.** Quando houver alteração, listar aqui os ícones afetados e descrever as adaptações.
- **Limite de licença:** o repositório upstream informa que os logos em `logos/` pertencem às respectivas empresas e não são cobertos pela licença MIT do projeto. Não usar esses logos como assets do Gaveta.

## Inter — fonte tipográfica aprovada, arquivos ainda não incorporados

- **Autor/copyright:** conforme o arquivo de licença upstream do projeto Inter.
- **Origem:** [github.com/rsms/inter](https://github.com/rsms/inter).
- **Licença:** SIL Open Font License 1.1 (SIL OFL 1.1).
- **Arquivo de licença no Gaveta:** quando os arquivos da fonte forem incorporados, manter o arquivo upstream `LICENSE.txt` com esse nome exato em `third_party/inter/LICENSE.txt`, sem renomear.
- **Estado:** fonte aprovada pelo titular em 2026-12-29. Nenhum arquivo de fonte foi incluído ao repositório. Ao incorporar, registrar aqui a versão, o arquivo exato usado e eventuais modificações.

## Roboto Flex — fonte variável incorporada ao app

- **Uso:** tipografia variável com eixos de peso (`wght`) e largura (`wdth`) para títulos, cards, textos de apoio e números tabulares (`res/font/roboto_flex.ttf`).
- **Autor/copyright:** Google / The Roboto Project Authors.
- **Licença:** SIL Open Font License 1.1 (SIL OFL 1.1).
- **Origem:** Google Fonts (via `font-util`).

## AndroidX Graphics Shapes & Material 3 Expressive

- **Uso:** `androidx.graphics:graphics-shapes:1.1.0` e `androidx.compose.material3:material3:1.5.0-alpha04` para `Morph`, `MaterialShapes`, `LinearWavyProgressIndicator` e `LoadingIndicator`.
- **Licença:** Apache-2.0 (AndroidX / Google).
- **Versão mínima de Android:** API 23+ (app usa `minSdk = 26`).


## Logo do Gaveta — asset próprio

- **Origem:** asset próprio do Gaveta, desenvolvido separadamente e não derivado da PixilUI Icons nem de outro projeto.
- **Licença:** parte do próprio projeto, sob GPL-3.0-only.
- **Estado:** rascunho em SVG; ainda não integrado ao app nem convertido para `ImageVector`.

## Compose BOM — aprovação histórica superada, versão vigente pendente

- **Histórico:** a Compose BOM `2026.09.00` foi aprovada em **2026-12-29**, mas depois foi superada pela decisão B de `compileSdk`/`targetSdk` 36.
- **Estado atual:** não há aprovação vigente/específica para uma BOM. A seleção de uma versão compatível ainda depende de aprovação; `2026.09.00` não é a versão vigente.

## Coroutines/Flow — uso planejado, dependência ainda pendente

- **Uso planejado:** concorrência e fluxos de estado do app.
- **Estado:** nenhuma dependência/versão concreta foi selecionada ou adotada. A licença e a compatibilidade com Android 26 devem ser verificadas antes da inclusão; registrar a fonte e os avisos aplicáveis quando houver decisão.

## Lottie — indicado no briefing, adoção pendente

- **Uso planejado:** animações leves pontuais (conforme indicado no briefing).
- **Licença indicada:** `Apache-2.0`.
- **Estado:** não adotado; versão concreta, licença/avisos do pacote e compatibilidade com Android 26 ainda precisam de confirmação antes de qualquer inclusão.

## Ferramentas de build, lint e teste

Estas ferramentas são usadas somente para build, lint e testes. JUnit e ktlint são ferramentas de desenvolvimento/teste, não dependências do app.

- **Gradle Wrapper 9.8.1:** build JVM. Licença Apache-2.0 conforme o [repositório oficial do Gradle](https://github.com/gradle/gradle/blob/master/LICENSE); versão e matriz JVM consultadas em **2026-12-29** na [release 9.8.1](https://docs.gradle.org/9.8.1/release-notes.html) e [matriz de compatibilidade](https://docs.gradle.org/9.8.1/userguide/compatibility.html).
- **Kotlin Gradle Plugin 2.5.0:** compila `:core:model` como JVM. Licença Apache-2.0 conforme o [repositório oficial Kotlin](https://github.com/JetBrains/kotlin); release e suporte Gradle consultados em **2026-12-29** na [página de releases Kotlin](https://kotlinlang.org/docs/releases.html) e [matriz oficial do KGP](https://kotlinlang.org/docs/gradle-configure-project.html).
- **JUnit Jupiter 6.1.3:** testes unitários JVM públicos; licença EPL-2.0 conforme o [repositório oficial](https://github.com/junit-team/junit-framework); release notes consultadas em **2026-12-29** em [JUnit 6.1.3](https://docs.junit.org/6.1.3/release-notes/index.html). A documentação oficial requer Java 17 ou superior em runtime e inclui exemplo Gradle/Kotlin no [guia atual](https://docs.junit.org/current/user-guide/).
- **ktlint-gradle 15.0.1:** plugin de build para tarefas de lint/format; licença MIT conforme o [arquivo upstream](https://github.com/JLLeitschuh/ktlint-gradle/blob/main/LICENSE.txt); versão consultada em **2026-12-29** no [Gradle Plugin Portal](https://plugins.gradle.org/plugin/org.jlleitschuh.gradle.ktlint/15.0.1). A documentação upstream declara suporte mínimo a Gradle 8.5 e Kotlin 1.9.
- **ktlint 1.8.0:** engine fixado explicitamente pelo plugin para não herdar mudanças de patch; licença MIT conforme o [arquivo upstream](https://github.com/ktlint/ktlint/blob/master/LICENSE); release consultada em **2026-12-29** no [repositório oficial](https://github.com/ktlint/ktlint/releases/tag/1.8.0). O engine foi executado na validação JVM do projeto com Kotlin/KGP 2.5.0 e JDK 17.

Nenhum asset de JUnit ou ktlint foi copiado para o app; por isso não foi criado aviso de distribuição para essas ferramentas de desenvolvimento/teste.
