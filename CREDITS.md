# Créditos e origem de assets

Este arquivo registra fontes de assets e dependências planejadas ou incorporadas ao Gaveta. Uma fonte escolhida não significa que seus arquivos já foram copiados para o repositório ou integrados ao app.

## PixilUI Icons — base oficial de iconografia do Gaveta

- **Uso:** origem oficial dos ícones do app completo, adaptados para uso em Kotlin e Jetpack Compose, incluindo navegação, categorias e ações.
- **Autor/copyright:** PixilUI — `Copyright (c) 2026 PixilUI`.
- **Licença:** MIT, conforme o arquivo [`LICENSE`](https://github.com/pixilui/pixilui-icons/blob/main/LICENSE) upstream, consultado em **2026-12-28**.
- **Origem:** [github.com/pixilui/pixilui-icons](https://github.com/pixilui/pixilui-icons).
- **Atribuição e texto da licença:** preservar a atribuição de copyright acima e o texto integral da licença MIT upstream, sem alterações, em `third_party/pixilui/LICENSE` quando os assets forem incorporados.
- **Estado:** PixilUI é a fonte oficial escolhida para a iconografia do app. Quando os assets forem incorporados ou modificados, listar aqui os ícones afetados e descrever as adaptações para Kotlin/Compose.
- **Limite de licença:** o repositório upstream informa que os logos em `logos/` pertencem às respectivas empresas e não são cobertos pela licença MIT do projeto. Não usar esses logos como assets do Gaveta.

## Google Fonts — fonte escolhida, família ainda não selecionada

- **Uso planejado:** tipografia do app.
- **Família, versão e arquivo:** ainda não escolhidos; nenhum arquivo de fonte foi incluído.
- **Atribuição/licença:** quando uma família for selecionada e empacotada, manter no repositório o arquivo exato incluído no pacote (`OFL.txt` ou `LICENSE.txt`) e registrar aqui o nome da família, autoria, versão, origem, licença e eventuais modificações.

## Logo do Gaveta — asset próprio

- **Origem:** asset próprio do Gaveta, desenvolvido separadamente e não derivado da PixilUI Icons nem de outro projeto.
- **Licença:** parte do próprio projeto, sob GPL-3.0-only.
- **Estado:** rascunho em SVG; ainda não integrado ao app nem convertido para `ImageVector`.

## Ferramentas de build, lint e teste

Estas ferramentas são usadas somente para build, lint e testes. JUnit e ktlint não são empacotados no app.

- **Gradle Wrapper 9.8.1:** build JVM. Licença Apache-2.0 conforme o [repositório oficial do Gradle](https://github.com/gradle/gradle/blob/master/LICENSE); versão e matriz JVM consultadas em **2026-12-29** na [release 9.8.1](https://docs.gradle.org/9.8.1/release-notes.html) e [matriz de compatibilidade](https://docs.gradle.org/9.8.1/userguide/compatibility.html).
- **Kotlin Gradle Plugin 2.5.0:** compila `:core:model` como JVM. Licença Apache-2.0 conforme o [repositório oficial Kotlin](https://github.com/JetBrains/kotlin); release e suporte Gradle consultados em **2026-12-29** na [página de releases Kotlin](https://kotlinlang.org/docs/releases.html) e [matriz oficial do KGP](https://kotlinlang.org/docs/gradle-configure-project.html).
- **JUnit Jupiter 6.1.3:** testes unitários JVM públicos; licença EPL-2.0 conforme o [repositório oficial](https://github.com/junit-team/junit-framework); release notes consultadas em **2026-12-29** em [JUnit 6.1.3](https://docs.junit.org/6.1.3/release-notes/index.html). A documentação oficial requer Java 17 ou superior em runtime e inclui exemplo Gradle/Kotlin no [guia atual](https://docs.junit.org/current/user-guide/).
- **ktlint-gradle 15.0.1:** plugin de build para tarefas de lint/format; licença MIT conforme o [arquivo upstream](https://github.com/JLLeitschuh/ktlint-gradle/blob/main/LICENSE.txt); versão consultada em **2026-12-29** no [Gradle Plugin Portal](https://plugins.gradle.org/plugin/org.jlleitschuh.gradle.ktlint/15.0.1). A documentação upstream declara suporte mínimo a Gradle 8.5 e Kotlin 1.9.
- **ktlint 1.8.0:** engine fixado explicitamente pelo plugin para não herdar mudanças de patch; licença MIT conforme o [arquivo upstream](https://github.com/ktlint/ktlint/blob/master/LICENSE); release consultada em **2026-12-29** no [repositório oficial](https://github.com/ktlint/ktlint/releases/tag/1.8.0). O engine foi executado no build do projeto com Kotlin/KGP 2.5.0 e JDK 17.

Nenhum asset de JUnit ou ktlint foi copiado para o app; por isso não foi criado aviso de distribuição para essas ferramentas de desenvolvimento/teste.
