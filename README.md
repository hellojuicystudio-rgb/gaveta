# Gaveta

Gerenciador de arquivos Android open source, em desenvolvimento.

Stack planejada: Kotlin, Jetpack Compose, Material 3 e Coroutines/Flow; a integração e as versões das bibliotecas ainda estão pendentes. `minSdk 26`.

O MVP cobre navegação e operações de arquivos, com exclusões sempre confirmadas, além de consulta a atualizações via GitHub Releases e instalação de APK com ação explícita do usuário.

Distribuição: GitHub Releases. Licença: GPL-3.0-only (ver `LICENSE`).

## Desenvolvimento e build

### Pré-requisitos do scaffold JVM atual

- JDK 17
- Gradle 9.8.1 (via wrapper do repositório)
- Kotlin / KGP 2.5.0

### Configuração aprovada para o futuro app Android

- Android Gradle Plugin (AGP) 9.4.1
- `compileSdk` 36, `targetSdk` 36 e `minSdk` 26
- Histórico da Compose BOM: `2026.09.00` foi aprovada em 2026-12-29 e depois superada pela decisão B de `compileSdk`/`targetSdk` 36. Hoje não há aprovação vigente/específica de BOM; a escolha compatível segue pendente de aprovação.

A PR #7 integrou à `main` o wrapper Gradle e o scaffold JVM. A validação da PR #7 cobriu `:core:model` como módulo JVM, 10 testes unitários e os checks do scaffold. O build abaixo se limita ao scaffold JVM; não constrói nem valida um app Android ou APK, pois o módulo `:app` ainda não existe. A configuração Android acima se aplica quando esse módulo for incorporado.

### Como obter o código

```bash
git clone https://github.com/hellojuicystudio-rgb/gaveta
cd gaveta
```

### Build

Execute o build do scaffold JVM atual (`:core:model`, testes JVM e checks de arquitetura/lint) com:

```bash
./gradlew build
```

Em ambientes de CI ou para diagnóstico mais detalhado, use:

```bash
./gradlew --no-daemon --stacktrace build
```

Esses comandos validam somente o scaffold JVM. Não compilam um app Android nem geram ou validam APK.

### Escopo real atual

Na base atual de `main`, o build está limitado ao módulo JVM `:core:model` e aos checks automatizados; o módulo Android `:app` e a geração/validação de APK ainda não existem.

### Como interpretar o resultado

- **Testes unitários:** os testes atuais cobrem regras e modelos de domínio em `:core:model`, sem emulador ou dispositivo Android. A validação da PR #7 executou 10 testes JVM.
- **`verifyArchitecture`:** limita-se a `:core:model`: verifica dependências proibidas de Android ou de outros módulos Gaveta nas configurações de teste e bloqueia imports `android.*`, `androidx.*`, `java.io.File` e `java.io.*` no código-fonte principal. Não verifica todas as fronteiras planejadas em `docs/arquitetura.md`.
- **`ktlint`:** valida a formatação e o estilo do código Kotlin do scaffold.
- **Testes instrumentados:** não fazem parte da validação atual; dependem de módulos/testes Android e de emulador ou dispositivo, ainda inexistentes no repositório.

### Status atual do CI

O workflow `.github/workflows/ci.yml` está presente em `main` desde a PR #7 (gatilho `pull_request` para `main`, permissão `contents: read` e sem uso de secrets). A validação da PR #7 cobriu o scaffold JVM: `:core:model`, 10 testes unitários e checks. Ela não valida app Android nem APK.

O workflow `.github/workflows/pr-agent-review.yml` é separado do build e executa revisão automatizada de PRs; usa secrets e tem permissões de escrita em issues e pull requests para publicar comentários.
