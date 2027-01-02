# Decisões do Tommy — rodada de manutenção do Gaveta (2027-01-01)

Arquivo do Tommy: tudo que decidi, corrigi e mudei nesta rodada, com motivos.
O Jefferson entregou o projeto sem perguntas ("não me pergunte nada, quero ver
como você lida"), com liberdade criativa só neste projetinho, tudo free, sem
login/cartão, sem quebrar as regras de segurança do Android, app adaptativo
(margem Android 13 para baixo) e usando todas as skills disponíveis.
Pesquisa que embasou: `tommy/pesquisa.md`. Relatório: `tommy/relatorio.md`.

## Estado encontrado

- A `main` avançou muito além da documentação: `:app` completo (48 arquivos
  Kotlin, ~6,5 mil linhas), SAF, categorias, notas, temas, dock Expressive,
  blur com fallback, placeholder de IA local. README/docs ainda diziam que
  `:app` não existia e que IA era proibida — documentação desatualizada, não
  o código errado. Decisão: atualizar a documentação para o estado real e
  registrar o conflito em vez de apagar trabalho do titular.
- PRs abertas: #11 (casca Android + CI, base antiga) e #9 (workflow de APK
  assinado). A #11 foi superada pela própria `main` (a casca dela é menor que
  o app atual); mergear criaria conflito e regressão. A #9 tem valor (workflow
  de APK), mas o signing que ela pressupunha não existia no `app/build.gradle.kts`
  e o cleanup da keystore precisava de revisão.

## Decisões e correções

1. **PR #11 — fechar como superada, sem merge.** Motivo: a `main` já contém
   um `:app` muito mais completo que a casca da PR; o CI gated dela foi
   absorvido no `ci.yml` (push para `main` + `assembleDebug`). Nada dela se
   perde: o conteúdo útil (CI Android) entrou na main nesta rodada.
2. **PR #9 — absorver corrigida, fechar como incorporada.** Criei
   `.github/workflows/android-apk.yml` a partir dela, simplificado: debug APK
   sempre; release assinado só quando os secrets de keystore existirem;
   checksum SHA-256; artefato; em tag `v*`, anexa à GitHub Release (distribuição
   oficial do projeto). Cleanup da keystore com `if: always()` e caminho
   correto (`${RUNNER_TEMP}/gaveta-release.jks`).
3. **Signing do app corrigido.** O `debugConfig` apontava para
   `debug.keystore` na raiz, arquivo inexistente e que nunca deve ser
   commitado — build debug quebraria fora da máquina do titular. Removi a
   configuração customizada: debug usa a chave debug padrão do Android;
   release lê keystore/senhas só de variáveis de ambiente do CI e, sem elas,
   sai sem assinatura em vez de falhar.
4. **Identificadores rejeitam branco.** `SourceId`, `FileId`, `VolumeId`,
   `ReleaseId` e `ReleaseAssetId` aceitavam `"   "` (`isNotEmpty`), enquanto
   nome/tag já usavam `isNotBlank`. Padronizei para `isNotBlank` e adicionei
   teste unitário cobrindo os cinco (achado antigo da revisão da PR #7).
5. **Asset morto removido.** `roboto_flex.ttf` estava sem uso (Inter é a fonte
   ativa); removi para não distribuir peso morto e registrei em `CREDITS.md`.
6. **Licença da Inter no lugar certo.** Baixei o `LICENSE.txt` oficial de
   `rsms/inter` para `third_party/inter/LICENSE.txt`, como a própria
   documentação exigia e nunca tinha sido feito.
7. **Catálogo de licenças completo.** `CREDITS.md` agora lista todas as
   dependências com versão e licença (tudo Apache-2.0/MIT/OFL/CC BY), e as
   seções "pendentes" (BOM, Coroutines) foram atualizadas para o estado real.
   Nenhuma dependência paga ou sem licença clara foi encontrada; nada precisou
   ser trocado.
8. **Permissões: nada a adicionar.** O manifesto só pede `INTERNET` (releases
   do GitHub). Sem `MANAGE_EXTERNAL_STORAGE`, sem `QUERY_ALL_PACKAGES`, sem
   leitura ampla de mídia. SAF + MediaStore + área privada, como decidido.
   Isso mantém o app dentro das políticas do Android/Play e funcionando do
   Android 13 para baixo (minSdk 26), com fallbacks já existentes para blur
   (Android 12+) e preview.
9. **IA: manter o placeholder local.** A documentação antiga dizia "sem IA",
   mas o titular subiu telas de agente e criou chaves de rotação para o
   Gaveta. O código atual não faz rede nem exige chave — é seguro e free.
   Decisão: não remover trabalho do titular nem conectar provedor pago;
   registrar o conflito aqui e na documentação atualizada.
10. **CI na main.** `ci.yml` agora roda também em push para `main` e inclui
    `:app:assembleDebug` — commits diretos na main (como os recentes) passam
    a ter verificação, não só PRs.

## Skills aplicadas (e onde)

- **material-design-3-ui** — tokens semânticos já presentes no tema foram
  mantidos; Expressive como reforço de hierarquia, não enfeite; estados
  vazio/erro já existentes conferidos (BrowserScreen, strings).
- **mobile-design-ruben / mobile-app-ui-design / appllama-app-design-skill**
  (só a skill; MCP pago não conectado) — piso de acessibilidade: alvos de
  toque ≥48dp conferidos na dock (`minimumInteractiveComponentSize`), estado
  nunca só por cor, `contentDescription` nos ícones de ação.
- **Acessibilidade aplicada de verdade:** o botão "+" da dock era um
  `clickable` sem papel para leitor de tela; adicionei `role = Role.Button`.
  Itens de navegação já usam `NavigationBarItem` (semântica correta).
- **emil_* (motion)** — animações existentes já respeitam redução de
  movimento (`animationsEnabled`, fade curto); nada de motion decorativo novo.
- **mobile-taste / mobile-design-review** — revisão anti-slop: identidade
  própria (dock, gradientes, Solar Icons) preservada; nenhuma tela refeita
  sem necessidade, porque o app já tem direção visual consistente.
- **ui_ux_pro_max / impeccable / taste_skill / hallmark** — conferência de
  hierarquia e consistência; sem mudanças estruturais justificadas nesta
  rodada além das acima.

## O que eu não fiz (de propósito)

- Não conectei nenhum provedor de IA pago nem embuti chave alguma.
- ~~Não adicionei permissão ampla de armazenamento.~~ (revertido em
  2027-01-01 a pedido do titular — ver seção abaixo.)
- Não apaguei branch nem PR sem registro: fechamentos vão com comentário
  explicando a absorção.
- Não forcei push nem reescrevi histórico.

## Acesso a todas as pastas (2027-01-01, a pedido do titular)

O titular testou o APK e pediu: enxergar todas as pastas sem selecionar uma
por uma, sem root. Decisão anterior ("sem `MANAGE_EXTERNAL_STORAGE`") foi
revertida por ele — é o dono do projeto e o caso de uso é exatamente o de um
gerenciador de arquivos.

- **Android 11+ (API 30+):** `MANAGE_EXTERNAL_STORAGE` com tela explicativa
  no app, intent `ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION` (fallback
  `ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION`) e revalidação via
  `Environment.isExternalStorageManager()` no `ON_RESUME`.
- **Android 10 e abaixo:** `READ_EXTERNAL_STORAGE` em runtime (e
  `WRITE_EXTERNAL_STORAGE` até a API 28); `requestLegacyExternalStorage`
  para a API 29.
- **Navegação:** fonte `ALL_FILES` via `java.io.File` desde a raiz do volume
  primário e volumes secundários (SD, API 30+), integrada às operações que
  já existiam (criar/renomear/copiar/mover com verificação/excluir com
  confirmação, preview, compartilhar via FileProvider). SAF continua como
  reserva para quem não conceder; sem a permissão o app funciona como antes.
- **Trade-off honesto (Play Store):** `MANAGE_EXTERNAL_STORAGE` é permissão
  restrita na Play — exige declaração de uso e justificativa de gerenciador
  de arquivos, e pode ser negada na revisão. Para distribuição por GitHub
  Releases/sideload (canal atual do Gaveta) não há bloqueio. Se um dia for
  para a Play, preparar a declaração ou voltar ao SAF como padrão.
- **Segurança:** ids de arquivo continuam relativos à raiz do volume com
  guarda de caminho canônico (sem escapar da raiz), raiz do volume nunca é
  apagável, exclusões seguem exigindo confirmação explícita e nada é
  logado com caminho/nome de arquivo.

## Sheet de autorização dentro do app (2027-01-01, noite)

O titular não achou a permissão nas configurações do Xiaomi/HyperOS (ela é
"acesso especial", não aparece na lista comum de permissões do app) e pediu:
"Coloca isso dentro do app, um sheet pedindo pra autorizar o acesso".

- **Diagnóstico do fluxo anterior:** o diálogo explicativo guardava o
  "dispensado" em `rememberSaveable`, que sobrevive à morte do processo —
  dispensar uma vez (ou tocar em "Usar só pastas") fazia o pedido sumir sem
  nenhum ponto de reentrada. Corrigido: estado do sheet é só da sessão
  (`remember`); ao reabrir o app sem acesso, o sheet volta.
- **Sheet (ModalBottomSheet M3):** aparece ao abrir sem acesso total, sem
  bloquear o uso. Botões "Permitir acesso total" (abre a tela do sistema via
  `AllFilesAccess`), "Usar só pastas (SAF)" (abre o seletor SAF) e "Agora
  não" (fecha e não reaparece na sessão). Conteúdo curto: o que libera, sem
  root, revogável, e o caminho manual Xiaomi/HyperOS (Permissões → Acesso
  especial a apps → Acesso a todos os arquivos → Gaveta).
- **Sem loop:** tocar em permitir fecha o sheet antes de sair; ao voltar
  (`ON_RESUME`), se concedeu, fontes atualizam e nada reabre; se não
  concedeu, fica só o banner.
- **Reentrada permanente:** banner discreto acima da dock enquanto o acesso
  estiver desligado ("Acesso a todas as pastas: desligado — tocar para
  autorizar"), que reabre o sheet. Alvos ≥48dp, `Role.Button` +
  `contentDescription` no banner, sem animação extra além da do sheet do M3
  (respeita a redução de movimento do sistema).
