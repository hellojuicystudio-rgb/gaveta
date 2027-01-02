# Relatório do Tommy — Gaveta (2027-01-01)

## Estado encontrado

- `main` com `:app` completo (48 arquivos Kotlin) + `:core:model`; README/docs
  desatualizados dizendo que `:app` não existia.
- PRs abertas: #11 (casca + CI, base antiga) e #9 (workflow APK assinado).
- Build quebrado em duas frentes: signing debug apontando para
  `debug.keystore` inexistente e ~2.400 violações de ktlint em `:app`
  (CI de PR nunca tinha rodado sobre o app atual).
- Identificadores aceitavam valores só com espaços; fonte Roboto Flex morta;
  licença da Inter ausente; catálogo de licenças incompleto.

## O que foi feito

- **PR #12** (`tommy/manutencao-20270101`, merge `22f9fc1`): signing corrigido
  (debug padrão; release só via env do CI), identificadores `isNotBlank` +
  teste, ktlint formatado (42 arquivos) + `@Composable` liberado no
  `.editorconfig`, README/CREDITS ao estado real, catálogo completo de
  licenças (tudo free), `third_party/inter/LICENSE.txt`, acessibilidade
  (`Role.Button` na dock), pasta `tommy/` com decisões/pesquisa/relatório.
- **PR #11**: fechada como superada pela `main`, com comentário. Branch
  preservada.
- **PR #9**: mergeada (`08f379f`) — workflow de APK interno na `main`, agora
  funcional porque o signing release lê as variáveis que ela injeta.
- Permissões conferidas: só `INTERNET`; sem `MANAGE_EXTERNAL_STORAGE`,
  SAF/MediaStore, exclusões confirmadas, minSdk 26 com fallbacks Android
  12/13+. Nenhuma dependência paga; IA embutida é placeholder local sem rede.

## Build/testes (resultados reais)

- CI da PR #12, primeira rodada: **failure** (ktlint). Depois da formatação:
  **success** — run `53209522120`, job "Build, architecture, lint, and unit
  tests" verde, incluindo compilação do `:app`, testes de `:core:model`,
  `verifyArchitecture` e ktlint.
- Build local nesta VM: **não rodou** — o daemon do Gradle não alcança os
  repositórios pela rede isolada/proxy do ambiente (plugin AGP 9.1.1 não
  resolve localmente, embora o artefato exista e responda 200 via curl).
  Por isso o APK debug local não foi gerado aqui; o caminho oficial é o
  workflow `android-apk.yml` (manual na `main` ou tag `v*`) ou
  `./gradlew :app:assembleDebug` na máquina do Jefferson.

## Pendências honestas

1. **APK instalável**: gerar pelo workflow (Actions → Android Internal APK →
   Run workflow na `main`; exige secrets de keystore para o release assinado)
   ou localmente com `assembleDebug`. Não inventei APK sem build.
2. **Workflows corrigidos no commit local** (`android-apk.yml` com debug +
   release opcional + GitHub Release em tag, e `ci.yml` com push na main +
   `assembleDebug`): o connector do GitHub não tem permissão de `workflows`
   (403), então esses dois arquivos e a remoção binária do
   `roboto_flex.ttf` estão no commit local `168f58d`/`e96a05f` aguardando
   push do Jefferson (`git push` do clone) ou concessão da permissão.
3. Secrets de keystore do release: confirmar se existem no repo; sem eles o
   workflow da PR #9 falha por design (secret obrigatório ausente).
4. Chave `gaveta-2` (OpenRouter) criada no Android do Jefferson: cópia ainda
   não confirmada. Nenhuma chave foi embutida no app.
5. Testes instrumentados/SAF em aparelho real: ainda não executados.

## Rodada 2027-01-01 (noite) — acesso a todas as pastas

- Feedback do titular no aparelho: ter que selecionar pasta via SAF não
  serve; quer todas as pastas, sem root.
- Implementado: fonte "Todos os arquivos" (`ALL_FILES`) via `java.io.File`,
  permissão especial no Android 11+ com tela explicativa e detecção ao
  voltar das configurações, permissões clássicas no Android 10 e abaixo,
  volumes secundários (SD) no Android 11+, SAF mantido como reserva.
- Preview, compartilhamento, busca/categorias e operações de arquivo passam
  a funcionar também sobre o armazenamento inteiro.
- Trade-off da Play Store registrado em `tommy/decisions.md`.

## Rodada 2027-01-01 (noite 2) — sheet de autorização

- Feedback: permissão não encontrada nas configurações (Xiaomi/HyperOS);
  pedido de um sheet dentro do app pedindo a autorização.
- Causa do sumiço do pedido anterior: "dispensado" em `rememberSaveable`
  sobrevivia à morte do processo e não havia reentrada.
- Implementado: `AllFilesAccessSheet` (ModalBottomSheet) ao abrir sem
  acesso, com permitir/SAF/agora não e caminho manual HyperOS; banner
  permanente de reentrada acima da dock; sem loop ao voltar das
  configurações sem conceder.
