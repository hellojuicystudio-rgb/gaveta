# Pesquisa — base das decisões do Tommy (2027-01-01)

Pesquisa rápida feita em 1º de janeiro de 2027 para embasar as correções do Gaveta.
Tudo aqui é gratuito/open source; nada exige conta paga, cartão ou login.

## Armazenamento Android: SAF, MediaStore e permissões

- **SAF (Storage Access Framework)** é o caminho correto para um gerenciador de
  arquivos sem permissão ampla: o usuário escolhe documentos/árvores
  (`ACTION_OPEN_DOCUMENT`, `ACTION_OPEN_DOCUMENT_TREE`), o app recebe URIs
  opacas e acessa via `ContentResolver`; concessões persistentes exigem
  `takePersistableUriPermission`. Não requer permissão de armazenamento.
- **MediaStore** cobre coleções de mídia indexadas. No Android 13+ (API 33),
  `READ_EXTERNAL_STORAGE` não é mais concedida; valem as permissões granulares
  `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO` e `READ_MEDIA_AUDIO`. No Android 14+,
  acesso parcial usa `READ_MEDIA_VISUAL_USER_SELECTED`.
- **Photo Picker** (`PickVisualMedia`) não exige permissão nenhuma e tem
  fallback via AndroidX para versões abaixo do Android 13.
- **`MANAGE_EXTERNAL_STORAGE`** ("acesso a todos os arquivos") é exceção
  sensível de política: a Play Store só aceita para gerenciadores de arquivos,
  backup, antivírus e afins, e mesmo assim não expõe diretórios privados de
  outros apps. A decisão já registrada do Gaveta é **não usar** — SAF +
  MediaStore + área privada do app.
- Android 11+ bloqueia conceder pelo SAF a raiz do armazenamento interno e a
  pasta `Download` como árvore; capacidades variam por provedor e precisam ser
  tratadas como parciais, nunca como acesso universal.
- Conclusão para o Gaveta (minSdk 26, margem "Android 13 para baixo"): manter
  SAF como base (funciona desde o Android 4.4), MediaStore só para leitura de
  mídia com permissões granulares no 13+ e `READ_EXTERNAL_STORAGE` limitada a
  `maxSdkVersion=32` se um dia for necessária, e nenhum recurso exigindo
  Android 12/13+ sem fallback (dynamic color já é opcional e está desligada
  por decisão de tema; blur usa fallback próprio em `BlurCompatibility`).

Fontes (consultadas em 2027-01-01):

- https://developer.android.com/training/data-storage (referência oficial)
- https://developer.android.com/training/data-storage/shared/documents-files
- https://github.com/ichintansoni/skills-master/blob/HEAD/skills/android/code/data/scoped-storage/SKILL.md
- https://learn.teamzlab.com/lessons/android-interview-mastery/34-android-permissions-storage-changes-privacy-safe-handling.html
- https://medium.com/@mahesh31.ambekar/android-storage-in-2025-everything-developers-must-know-photo-picker-to-all-files-access-efeacd152b1e
- https://www.itechguides.com/android-storage-where-private-data-media-and-documents-belong/

## Material 3 Expressive

- Expressive é expansão do Material 3 (não uma nova versão): motion por
  springs (`MotionScheme.standard()` / `expressive()`), 35 formas
  (`MaterialShapes`) que fazem morph, tipografia com variantes "emphasized" e
  componentes novos (button groups, split buttons, FAB menu, floating
  toolbars, loading indicator com morph, progress ondulado).
- No Compose, o grosso chegou no `material3` 1.4.0 e estabilizou no 1.5.0
  (Compose BOM 2026.11.01+). O Gaveta já usa `material3:1.5.0-alpha04` e
  `graphics-shapes` — ou seja, já está no trilho Expressive; o cuidado é não
  deixar tudo "gritando": Expressive fortalece hierarquia, não é licença para
  enfeitar cada elemento (regra da skill material-design-3-ui).
- Motion com propósito (skills emil_*): animar só o que comunica estado,
  springs carregando velocidade do dedo, nada de animação decorativa em loop
  competindo com o conteúdo, respeitar redução de movimento.

Fontes (consultadas em 2027-01-01):

- https://design.ainurhq.com/journal/material-3-expressive
- https://appmama.app/blog/material-3-expressive
- https://github.com/sami-khleaf/m3-design-skill/blob/HEAD/skills/m3-design/references/expressive.md
- https://m3.material.io/ (referência oficial)

## Licenças das dependências (tudo free)

| Dependência | Licença | Observação |
|---|---|---|
| AndroidX (core-ktx, lifecycle, activity-compose, Compose UI/Material3, graphics-shapes) | Apache-2.0 | Google; minSdk das libs ≤ 23, app usa 26 |
| Kotlin / Compose compiler | Apache-2.0 | JetBrains |
| kotlinx-coroutines | Apache-2.0 | JetBrains |
| JUnit Jupiter (teste) | EPL-2.0 | só teste, não vai no APK |
| ktlint + plugin (build) | MIT | só build |
| Gradle / AGP | Apache-2.0 | só build |
| Inter (fonte) | SIL OFL 1.1 | manter licença upstream em `third_party/inter/` |
| Roboto Flex (fonte, sem uso) | SIL OFL 1.1 | removível |
| Solar Icons | CC BY 4.0 | atribuição obrigatória (já em CREDITS.md) |
| PixilUI Icons (referência, não incorporado) | MIT | logos de terceiros fora da licença |

Nenhuma dependência paga, nenhum SDK proprietário, nenhuma chave obrigatória.
O agente de IA atual é placeholder local (sem rede, sem chave); chaves
OpenRouter/Groq do titular são opcionais e ficam fora do repositório.
