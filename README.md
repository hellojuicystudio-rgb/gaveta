# Gaveta

Gerenciador de arquivos Android open source, em desenvolvimento.

Stack: Kotlin, Jetpack Compose, Material 3 (Expressive) e Coroutines/Flow.
`minSdk 26` (Android 8.0), `compileSdk`/`targetSdk 36`. O app é adaptativo:
recursos de Android 12/13+ (blur/RenderEffect, permissões granulares de mídia)
têm fallback para versões abaixo; nada exige Android 13+.

Acesso a todas as pastas sem root: no Android 11+ o app pede a permissão
oficial "Acesso a todos os arquivos" (`MANAGE_EXTERNAL_STORAGE`, concedida
nas configurações do sistema) e navega o armazenamento inteiro, incluindo
cartão SD; no Android 10 e abaixo usa as permissões clássicas de
armazenamento. Quem não quiser conceder pode continuar só com pastas
escolhidas via SAF, além da área privada do app. Sem conta, sem login, sem
cartão e sem nenhuma dependência paga — tudo open source (ver `CREDITS.md`).
Exclusões sempre pedem confirmação explícita.

Distribuição: GitHub Releases. Licença: GPL-3.0-only (ver `LICENSE`).

## Estado atual

A `main` contém o app Android completo em `:app` (navegação pelo armazenamento inteiro e por origens SAF,
categorias, busca, notas, configurações, temas claro/escuro, dock Material 3
Expressive) e o módulo puro `:core:model` com testes unitários. O assistente
de IA embutido é um placeholder local: não faz chamadas de rede e não exige
chave de API.

## Desenvolvimento e build

Pré-requisitos: JDK 17 e Android SDK (platform 36, build-tools 36).

```bash
git clone https://github.com/hellojuicystudio-rgb/gaveta
cd gaveta
./gradlew :core:model:test :app:assembleDebug
```

O APK debug sai em `app/build/outputs/apk/debug/`. O build completo
(`./gradlew build`) roda testes, `verifyArchitecture` e ktlint.

Assinatura release: somente via variáveis de ambiente do CI
(`ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`,
`ANDROID_KEY_PASSWORD`); nenhuma keystore é commitada. Sem essas variáveis, o
build release sai sem assinatura e o debug usa a chave debug padrão do Android.

## CI e APK

- `.github/workflows/ci.yml` — build, testes, arquitetura, lint e
  `assembleDebug` em PRs e pushes para `main`, sem secrets.
- `.github/workflows/android-apk.yml` — manual (`workflow_dispatch`) ou por
  tag `v*`: gera APK debug (e release assinado quando os secrets de keystore
  existem), publica artefato com SHA-256 e, em tags, anexa os APKs à GitHub
  Release.
- `.github/workflows/pr-agent-review.yml` — revisão automatizada de PRs com
  modelos gratuitos (OpenRouter Free/Groq); separado do build.

## Documentação

- `docs/arquitetura.md`, `docs/decisoes.md`, `docs/contratos-core-model.md`,
  `docs/bugs.md`
- `tommy/` — decisões, relatório e pesquisa da rodada de manutenção do Tommy
  (2027-01-01)
- `CREDITS.md` — origem e licença de dependências e assets
