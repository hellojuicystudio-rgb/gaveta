# Gaveta

Gerenciador de arquivos Android open source, em desenvolvimento.

Stack: Kotlin, Jetpack Compose e Material 3; `minSdk 26`. Para a casca Android, a base aprovada é AGP 9.4.1, Gradle 9.8.1, Kotlin/KGP 2.5.0, JDK 17, `compileSdk 36`, `targetSdk 36` e Compose BOM `2026.06.01`. A dependência/versão concreta de Coroutines/Flow continua pendente.

O MVP cobre navegação e operações de arquivos, com exclusões sempre confirmadas, além de consulta a atualizações via GitHub Releases e instalação de APK com ação explícita do usuário.

Distribuição: GitHub Releases. Licença: GPL-3.0-only (ver `LICENSE`).

## Desenvolvimento e build

### Base técnica aprovada

- JDK 17
- Gradle 9.8.1 (via wrapper do repositório)
- Kotlin / KGP 2.5.0

### Configuração aprovada para o futuro app Android

- Android Gradle Plugin (AGP) 9.4.1
- `compileSdk` 36, `targetSdk` 36 e `minSdk` 26
- Compose BOM `2026.06.01`, aprovada em 2026-12-30; compatibilidade declarada dos artefatos Compose usados está registrada em `docs/decisoes.md` e `CREDITS.md`.

A PR #7 integrou o wrapper Gradle e o scaffold JVM; sua validação cobriu `:core:model`, 10 testes unitários e checks. Esta branch acrescenta `:app` como casca Compose estática, sem acesso/operações de arquivos, rede ou `ContentResolver`; a PR da casca também prepara CI Android com execução bloqueada enquanto estiver em rascunho. Ainda não há build Android bem-sucedido nem APK.

### Como obter o código

```bash
git clone https://github.com/hellojuicystudio-rgb/gaveta
cd gaveta
```

### Build

Após a revisão do titular da configuração e dos arquivos da casca, execute o build completo com:

```bash
./gradlew build
```

O comando inclui o módulo Android `:app` e exige Android SDK Platform 36. Em ambientes de CI ou para diagnóstico mais detalhado, use:

```bash
./gradlew --no-daemon --stacktrace build
```

Esses comandos não foram executados novamente nesta etapa. Duas tentativas locais anteriores foram interrompidas: a primeira encontrou um import incorreto de `ComposeView`, corrigido depois; a segunda compilou o Kotlin, mas parou quando o AAPT2 x86-64 do AGP foi executado em um host ARM64. Nenhum APK foi gerado.

### Escopo real atual

Na branch desta PR, `:app` é apenas uma tela Compose de apresentação. As categorias e glifos são placeholders; não existe implementação de navegação ou operação de arquivos, rede, SAF, MediaStore ou `ContentResolver`. A PR #7 continua sendo a validação do scaffold JVM; a casca ainda aguarda o primeiro build Android bem-sucedido.

### Como interpretar o resultado

- **Testes unitários:** os testes atuais cobrem regras e modelos de domínio em `:core:model`, sem emulador ou dispositivo Android. A validação da PR #7 executou 10 testes JVM.
- **`verifyArchitecture`:** limita-se a `:core:model`: verifica dependências proibidas de Android ou de outros módulos Gaveta nas configurações de teste e bloqueia imports `android.*`, `androidx.*`, `java.io.File` e `java.io.*` no código-fonte principal. Não verifica todas as fronteiras planejadas em `docs/arquitetura.md`.
- **`ktlint`:** valida a formatação e o estilo do código Kotlin do scaffold.
- **Testes instrumentados:** não fazem parte da validação atual; dependem de módulos/testes Android e de emulador ou dispositivo, ainda inexistentes no repositório.

### Status atual do CI

O workflow `.github/workflows/ci.yml` valida apenas o scaffold JVM nesta PR. `.github/workflows/android-ci.yml` prepara `:app:check` e `:app:assembleDebug` em PRs não draft, com `contents: read`, sem secrets, sem upload de APK e usando API 36. Os jobs são pulados enquanto a PR estiver em rascunho; o titular deve revisar primeiro os arquivos-chave e só então marcar a PR pronta. Nenhum desses workflows foi executado nesta branch.

O workflow `.github/workflows/pr-agent-review.yml` é separado do build e revisa PRs do próprio repositório ao abrir/reabrir e a cada novo commit (`opened`, `reopened`, `synchronize`), publicando comentários com permissões restritas a issues e pull requests. Usa `openrouter/free`; Groq fica registrado como `unknown` e não é configurado nem chamado enquanto seu tier gratuito não puder ser confirmado. Secrets são referenciadas apenas no workflow.
