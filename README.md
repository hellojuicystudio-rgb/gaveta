# Gaveta

Gerenciador de arquivos Android open source, em desenvolvimento.

Stack: Kotlin, Jetpack Compose e Material 3 na casca Android; integração e versão de Coroutines/Flow ainda estão pendentes. `minSdk 26`.

O MVP cobre navegação e operações de arquivos, com exclusões sempre confirmadas, além de consulta a atualizações via GitHub Releases e instalação de APK com ação explícita do usuário.

Distribuição: GitHub Releases. Licença: GPL-3.0-only (ver `LICENSE`).

## Desenvolvimento e build

### Pré-requisitos do scaffold JVM atual

- JDK 17
- Gradle 9.8.1 (via wrapper do repositório)
- Kotlin / KGP 2.5.0

### Configuração aprovada para a casca Android

- Android Gradle Plugin (AGP) 9.4.1
- `compileSdk` 36, `targetSdk` 36 e `minSdk` 26
- Compose BOM `2026.06.01`, aprovada pelo titular para esta casca.

A PR #7 integrou à `main` o wrapper Gradle e o scaffold JVM. Esta branch também contém o módulo `:app`, uma casca estática em Compose: acesso a arquivos e operações ainda não estão habilitados. A validação anterior da PR #7 cobriu somente o módulo JVM, não esta casca Android.

### Como obter o código

```bash
git clone https://github.com/hellojuicystudio-rgb/gaveta
cd gaveta
```

### Build

Execute o build de todos os módulos configurados, incluindo `:app`, com o Android SDK 36 instalado:

```bash
./gradlew build
```

Em ambientes de CI ou para diagnóstico mais detalhado, use:

```bash
./gradlew --no-daemon --stacktrace build
```

A execução bem-sucedida desses comandos é necessária para validar a casca Android; a existência do módulo não significa que o build ou um APK já tenham sido validados.

### Escopo real atual

Nesta branch, `:app` apresenta uma tela inicial estática, um header com avatar circular “G” e sino Solar apenas visual, e uma dock escura inspirada na referência aprovada. Não há rotas novas nem fluxo de notificações. O `+` é um marcador indisponível. A iconografia usa Solar Icons: Linear nas abas não selecionadas e Bold mais dot na aba selecionada; as categorias usam Linear. Consulte `CREDITS.md` para a atribuição CC BY 4.0.

### Como interpretar o resultado

- **Testes unitários:** os testes atuais cobrem regras e modelos de domínio em `:core:model`, sem emulador ou dispositivo Android. A validação da PR #7 executou 10 testes JVM.
- **`verifyArchitecture`:** limita-se a `:core:model`: verifica dependências proibidas de Android ou de outros módulos Gaveta nas configurações de teste e bloqueia imports `android.*`, `androidx.*`, `java.io.File` e `java.io.*` no código-fonte principal. Não verifica todas as fronteiras planejadas em `docs/arquitetura.md`.
- **`ktlint`:** valida a formatação e o estilo do código Kotlin do scaffold.
- **Testes instrumentados:** ainda não configurados; exigem testes Android e emulador ou dispositivo.

### Status atual do CI

O workflow `.github/workflows/ci.yml` está presente em `main` desde a PR #7 (gatilho `pull_request` para `main`, permissão `contents: read` e sem uso de secrets). A validação da PR #7 cobriu o scaffold JVM: `:core:model`, 10 testes unitários e checks. Ela não valida app Android nem APK.

O workflow `.github/workflows/pr-agent-review.yml` é separado do build e executa revisão automatizada de PRs; usa secrets e tem permissões de escrita em issues e pull requests para publicar comentários.
