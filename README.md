# Gaveta

Gerenciador de arquivos Android open source, em desenvolvimento.

Stack: Kotlin, Jetpack Compose, Material 3 e Coroutines/Flow; minSdk 26.

O MVP cobre navegação e operações de arquivos, com exclusões sempre confirmadas, além de consulta a atualizações via GitHub Releases e instalação de APK com ação explícita do usuário.

Distribuição: GitHub Releases. Licença: GPL-3.0-only (ver `LICENSE`).
## Desenvolvimento e build

### Pré-requisitos

- JDK 17
- Gradle 9.8.1 (via wrapper do repositório)
- Android Gradle Plugin (AGP) 9.4.1
- Kotlin / KGP 2.5.0
- `compileSdk` 36, `targetSdk` 36 e `minSdk` 26

### Como obter o código

```bash
git clone https://github.com/hellojuicystudio-rgb/gaveta
cd gaveta
```

### Build

Execute o build completo com:

```bash
./gradlew build
```

Em ambientes de CI ou para diagnóstico mais detalhado, use:

```bash
./gradlew --no-daemon --stacktrace build
```

### Escopo real atual

Atualmente, na PR #7, apenas o módulo `:core:model` e os checks automatizados estão presentes; o scaffold Android `:app` ainda não foi implementado.

### Como interpretar o resultado

- **Testes unitários:** validam regras e modelos de domínio sem necessidade de emulador ou dispositivo Android.
- **`verifyArchitecture`:** verifica o cumprimento das fronteiras modulares e regras de arquitetura definidas em `docs/arquitetura.md`.
- **`ktlint`:** valida a formatação e o estilo do código Kotlin.
- **Testes instrumentados:** dependem de emulador ou dispositivo Android e só se aplicam quando houver módulos/testes Android instrumentados.

### Status atual do CI

O workflow `.github/workflows/ci.yml` está incluído na PR #7 (gatilho `pull_request` para `main`, permissão `contents: read` e sem uso de secrets), mas ainda está ausente na branch `main`.
