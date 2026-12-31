# Créditos e origem de assets

Este arquivo registra fontes de assets e dependências planejadas ou incorporadas ao Gaveta; cada seção informa o estado de integração. A atribuição e adaptação dos vetores Solar incorporados estão descritas abaixo.

## Solar Icons — iconografia incorporada
- **Arte original:** Solar Icon Set de Damir Tuarshe / [480 Design](https://github.com/480-Design/Solar-Icon-Set).
- **Origem dos vetores:** [repositório oficial de SVGs](https://github.com/480-Design/Solar-Icon-Set/tree/main/icons/SVG) e [catálogo Solar](https://solar-icons.dev/pt-br/icons?style=outline).
- **Licenças distintas, conforme os termos oficiais:** a arte original do Solar e as correções seguem [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), com atribuição; o código do pacote e ícones novos originais do pacote seguem MIT. Esta casca usa os SVGs da arte original, não o código do pacote. Fonte dos termos: [Solar Icons — licença](https://solar-icons.dev/docs/v2/community/license).
- **Atribuição:** “Solar Icon Set by Damir Tuarshe / 480 Design, CC BY 4.0”, com links para a origem e a licença. O aviso também está em `app/src/main/assets/third-party-licenses.txt`.
- **Ícones incorporados:** Clock Circle (Linear e Bold), Folder Open (Linear e Bold), Settings (Linear e Bold), Bell (Linear), Document Text (Linear), Gallery (Linear), Video Frame Play Horizontal (Linear), Music Note (Linear), Archive (Linear), Smartphone (Linear), Menu Dots (Linear) e Info Circle (Linear).
- **Adaptação:** SVGs convertidos para Android VectorDrawable; as formas originais foram mantidas. Nas abas, usa-se Linear sem seleção e Bold com a cor de estado mais indicador dot quando selecionada. Os itens restantes usam Linear.
- **Header da casca:** avatar circular com “G” e sino Bell Linear estático, sem interação nem fluxo de notificações.
- **Decisão vigente:** Solar Icons substitui a escolha anterior de Iconly. Não há assets Iconly no app.

## Inter — fonte tipográfica aprovada, arquivos ainda não incorporados

- **Autor/copyright:** conforme o arquivo de licença upstream do projeto Inter.
- **Origem:** [github.com/rsms/inter](https://github.com/rsms/inter).
- **Licença:** SIL Open Font License 1.1 (SIL OFL 1.1).
- **Arquivo de licença no Gaveta:** quando os arquivos da fonte forem incorporados, manter o arquivo upstream `LICENSE.txt` com esse nome exato em `third_party/inter/LICENSE.txt`, sem renomear.
- **Estado:** fonte aprovada pelo titular em 2026-12-29. Nenhum arquivo de fonte foi incluído ao repositório. Ao incorporar, registrar aqui a versão, o arquivo exato usado e eventuais modificações.

## Logo do Gaveta — asset próprio

- **Origem:** asset próprio do Gaveta, desenvolvido separadamente e não derivado de Solar Icons nem de outro projeto.
- **Licença:** parte do próprio projeto, sob GPL-3.0-only.
- **Estado:** rascunho em SVG; ainda não integrado ao app nem convertido para `ImageVector`.

## Jetpack Compose — BOM aprovada para a casca Android

- **BOM:** `2026.06.01`, aprovada pelo titular em **2026-12-30**, para `compileSdk 36` e `targetSdk 36`.
- **Mapeamento oficial consultado em 2026-12-30:** [Compose BOM mapping](https://developer.android.com/develop/ui/compose/bom/bom-mapping) e [POM oficial no Google Maven](https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/2026.06.01/compose-bom-2026.06.01.pom) — Compose UI 1.11.4, Foundation 1.11.4 e Material3 1.4.0.
- **Compatibilidade declarada dos AARs Android diretos usados pela casca:** UI 1.11.4, Foundation 1.11.4 e Material3 1.4.0 declaram `minCompileSdk=35` em seus metadados oficiais do Google Maven, abaixo do `compileSdk 36` aprovado. Isso não substitui o build do grafo completo, ainda pendente.
- **Plugin Compose:** `org.jetbrains.kotlin.plugin.compose` 2.5.0 usa a mesma versão de Kotlin/KGP 2.5.0. A [documentação oficial da migração do Compose Compiler](https://kotlinlang.org/docs/compose-compiler-migration-guide.html), consultada em 2026-12-30, confirma que o compiler acompanha Kotlin e é compatível com a mesma versão. AGP 9 incorpora suporte a Kotlin; o app não aplica plugin Android Kotlin separado.
- **Licença:** AndroidX sob Apache License 2.0, conforme o [arquivo de licença upstream](https://github.com/androidx/androidx/blob/androidx-main/LICENSE.txt), consultado em 2026-12-30.
- **Estado:** os artefatos Compose são dependências da casca em revisão. Os vetores Solar incorporados têm atribuição em `app/src/main/assets/third-party-licenses.txt`; o pacote Solar não é dependência. O mesmo aviso inclui o texto integral Apache-2.0 para AndroidX Compose e componentes Kotlin.

## AndroidX Activity Compose — integração de Activity e Compose

- **Artefato:** `androidx.activity:activity-compose:1.13.0`, usado por `ComponentActivity.setContent` e `enableEdgeToEdge()`.
- **Autor/copyright:** The Android Open Source Project.
- **Licença:** Apache License 2.0, declarada no [POM oficial do Google Maven](https://dl.google.com/dl/android/maven2/androidx/activity/activity-compose/1.13.0/activity-compose-1.13.0.pom), consultado em **2026-12-30**.
- **Compatibilidade:** o Manifest do AAR declara `minSdkVersion 23`; seus metadados declaram `minCompileSdk=36`. Compatível com `minSdk 26` e `compileSdk 36` deste módulo.
- **Origem:** [release notes oficiais do AndroidX Activity 1.13.0](https://developer.android.com/jetpack/androidx/releases/activity#1.13.0).
- **Estado:** dependência declarada na casca nesta branch; o app ainda não foi compilado.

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
