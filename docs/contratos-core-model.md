# Contratos do módulo `:core:model`

**Status:** proposta de contrato para revisão, com decisões do titular de 2026-12-29 (ver “Decisões do titular”). Ainda não contém código Kotlin, não aprova APIs de outros módulos e não autoriza implementação.

## Escopo e invariantes gerais

Os tipos deste módulo representam dados de domínio sem depender de Android ou de outros módulos do Gaveta. Não contêm `java.io.File`, `android.net.Uri`, caminhos de arquivo ou URLs de download.

Cada identificador é uma `value class` distinta, com representação textual opaca. Um identificador de um domínio não é reutilizado como o de outro. Os registros são snapshots imutáveis: campos de coleção usam `List` e nenhuma coleção mutável é exposta.

Tamanho desconhecido ou não informado é `null`; zero significa um valor conhecido igual a zero.

Capacidade de volume e bytes de itens enumerados são conceitos separados. Nenhum tipo inclui campo que some, combine ou apresente esses valores como uma única medida.

**Regra geral para texto opcional:** texto vazio ou composto só de espaços é normalizado para `null`. Isso vale para todos os campos textuais opcionais deste documento.

## Identificadores

**Sessão do app** significa o processo do aplicativo enquanto estiver aberto. Quando o processo termina, todos os identificadores da sessão deixam de valer. Nenhum identificador é persistido entre processos.

| Identificador | Campo | Tipo exato | Obrigatório? | Validação e garantia de estabilidade |
|---|---|---|---|---|
| `SourceId` | `value` | `String` | Sim | Não vazio, opaco e sem significado de caminho ou URI. Estável somente durante a sessão do app; sem garantia após o processo terminar, após reinstalação ou após troca/revogação de grant SAF. |
| `FileId` | `value` | `String` | Sim | Não vazio e opaco; identifica um item apenas junto com seu `SourceId`. Estável somente durante a sessão do app; sem garantia após o processo terminar, após reinstalação ou após troca/revogação de grant SAF. |
| `VolumeId` | `value` | `String` | Sim | Não vazio e opaco; identifica um volume apenas junto com seu `SourceId`. Estável somente durante a sessão do app; sem garantia após o processo terminar, após reinstalação ou após troca/revogação de grant SAF. |
| `ReleaseId` | `value` | `String` | Sim | Não vazio e opaco. Estável somente durante a sessão do app; sem garantia após o processo terminar, após reinstalação ou após troca/revogação de grant SAF. Grants SAF não se aplicam a este identificador remoto. |
| `ReleaseAssetId` | `value` | `String` | Sim | Não vazio e opaco; identifica um asset apenas junto com a release correspondente. Estável somente durante a sessão do app; sem garantia após o processo terminar, após reinstalação ou após troca/revogação de grant SAF. Grants SAF não se aplicam. |

`ReleaseAssetId` é um tipo distinto do `ReleaseId`, para que o identificador de asset não reutilize o tipo de release. Decidido pelo titular em 2026-12-29 (decisão 5 em “Decisões do titular”).

## `FileItem`

`FileItem` descreve um item observado em uma origem. Não presume que todos os providers ofereçam as mesmas operações ou metadados.

| Campo | Tipo exato | Obrigatório? | Validação ou invariante |
|---|---|---|---|
| `sourceId` | `SourceId` | Sim | Identifica a origem que contém o item. |
| `fileId` | `FileId` | Sim | Opaco, válido apenas no escopo de `sourceId`. |
| `parentId` | `FileId?` | Não | `null` significa **somente item raiz** da origem. Um pai que o provider não consegue informar é erro do provider, não `null`. Se presente, o pai pertence à mesma origem. |
| `name` | `String` | Sim | Nome apresentado pelo provider, sem semântica de caminho. Não pode ser vazio ou só espaços; nesse caso o provider retorna erro tipado, e o item não é criado. Não deve ser concatenado nem persistido como caminho. |
| `type` | `FileItemType` | Sim | `FILE`, `DIRECTORY` ou `UNKNOWN`. `UNKNOWN` não é convertido em arquivo ou diretório por suposição. |
| `sizeBytes` | `Long?` | Não | Se presente, não negativo. Ausente é `null`, nunca zero. Para `type == DIRECTORY`, `sizeBytes` é sempre `null`. |
| `modifiedAt` | `java.time.Instant?` | Não | Instante informado pelo provider; `null` quando não disponível. |
| `mimeType` | `String?` | Não | Tipo MIME informado pelo provider, sem inferência de segurança. Texto vazio ou só espaços vira `null`. |

`FileItem` não inclui capacidades como renomear, mover ou excluir. Essas capacidades dependem da origem e pertencem à fronteira de `:core:storage`.

## `Volume` e snapshot de capacidade

`Volume` identifica uma origem de armazenamento. A capacidade é uma observação do volume, não uma soma de arquivos enumerados.

| Campo de `Volume` | Tipo exato | Obrigatório? | Validação ou invariante |
|---|---|---|---|
| `volumeId` | `VolumeId` | Sim | Opaco, válido no escopo de `sourceId`. |
| `sourceId` | `SourceId` | Sim | Origem a que o volume pertence. |
| `name` | `String?` | Não | Nome apresentado pelo provider. Texto vazio ou só espaços vira `null`. |
| `capacity` | `VolumeCapacitySnapshot?` | Não | Snapshot independente da enumeração de itens. Ausência de snapshot não significa capacidade igual a zero. |

| Campo de `VolumeCapacitySnapshot` | Tipo exato | Obrigatório? | Validação ou invariante |
|---|---|---|---|
| `totalBytes` | `Long?` | Não | Se conhecido, não negativo; `null` significa não informado. |
| `freeBytes` | `Long?` | Não | Se conhecido, não negativo; armazenado como reportado pelo provider, sem assumir equivalência com `availableBytes`. |
| `availableBytes` | `Long?` | Não | Se conhecido, não negativo; armazenado como reportado pelo provider, sem assumir equivalência com `freeBytes`. |
| `sampledAt` | `java.time.Instant` | Sim | Instante da observação. |

A camada de armazenamento rotula a origem de cada valor de espaço. O modelo não impõe relação entre `freeBytes` e `availableBytes`, pois ela depende das métricas de cada provider. Os campos não implicam que a soma dos itens enumerados seja a capacidade usada do volume.

## `Release` e `ReleaseAsset`

`Release` representa metadados remotos. Tag e título são informações de apresentação; não determinam sozinhos se uma atualização é elegível. Notas são conteúdo remoto inerte e texto puro, nunca executadas como HTML ou JavaScript. Markdown restrito exige nova decisão do titular.

| Campo de `Release` | Tipo exato | Obrigatório? | Validação ou invariante |
|---|---|---|---|
| `releaseId` | `ReleaseId` | Sim | Identificador opaco do registro remoto. |
| `tag` | `String` | Sim | Tag reportada pela origem; não pode ser vazia ou só espaços. Não equivale a `versionCode` nem ordena releases por si só. |
| `title` | `String?` | Não | Título remoto. Texto vazio ou só espaços vira `null`. |
| `notes` | `String?` | Não | Texto remoto inerte e puro; não é interpretado como Markdown. Texto vazio ou só espaços vira `null`. |
| `isPrerelease` | `Boolean` | Sim | Indicador reportado pela origem; não representa uma noção de “latest”. |
| `publishedAt` | `java.time.Instant?` | Não | Instante de publicação reportado; `null` quando ausente ou não interpretável. |
| `assets` | `List<ReleaseAsset>` | Sim | Snapshot somente de leitura. **Lista vazia significa que a release não tem assets.** Assets não carregados ou falha ao obtê-los não são representados aqui; pertencem ao resultado de `:core:network`. Não expõe URL de download. |

| Campo de `ReleaseAsset` | Tipo exato | Obrigatório? | Validação ou invariante |
|---|---|---|---|
| `id` | `ReleaseAssetId` | Sim | Opaco, no escopo da release correspondente. |
| `name` | `String` | Sim | Nome apresentado do asset; não é URL. Não pode ser vazio ou só espaços; nesse caso o construtor lança `InvalidReleaseAssetException` e não cria o asset. |
| `sizeBytes` | `Long?` | Não | Se presente, não negativo. Ausência é `null`, nunca zero. |
| `sha256` | `String?` | Não | Se presente, exatamente 64 caracteres hexadecimais, normalizado para minúsculas. Valor não vazio malformado lança `InvalidReleaseAssetException`, não cria `ReleaseAsset`; texto vazio ou só espaços vira `null`. SHA-256 detecta divergência ou corrupção, mas não autentica o publicador. |

`InvalidReleaseAssetException` é uma exceção de domínio do módulo `:core:model`, lançada pelo construtor de `ReleaseAsset` para nome vazio ou SHA-256 não vazio malformado.

`Release` não contém `isLatest` nem `versionCode`. O modelo não contém URL de download. Um digest, quando disponível, não substitui uma política de confiança ou verificação de assinatura.

## Fora deste módulo

Esta seção marca somente fronteiras; não define contratos para outros módulos.

- `:core:storage` cuida da interação com providers e grants, das capacidades disponíveis e do acesso a itens e volumes. O modelo não transporta handles de provider, URI ou caminho.
- `:core:network` cuida da comunicação com GitHub Releases, paginação, cache/ETag, limites, resultados de carregamento parcial e transporte de downloads. URL de download não faz parte de `Release` ou `ReleaseAsset`.
- `:core:apk` cuida da leitura de metadados de APK e da integração com instalação. `versionCode` e compatibilidade de assinatura do APK não são campos de `Release`.

## Decisões do titular (2026-12-29)

1. **Texto vazio ou só espaços** em campos textuais opcionais vira `null`.
2. **`parentId == null`** significa somente item raiz; pai não informado é erro do provider.
3. **`sizeBytes` de diretório** é sempre `null`.
4. **Lista vazia de assets** significa release sem assets; carregamento parcial fica fora do modelo.
5. **`ReleaseAssetId`** é uma `value class` distinta do `ReleaseId`.
6. **Métricas de espaço:** `freeBytes` e `availableBytes` são armazenados como o provider informa, sem assumir que sejam iguais. A camada de armazenamento rotula a origem de cada valor.
7. **Formato das notas:** texto puro. Markdown restrito exige nova decisão do titular.
8. **SHA-256:** aceitar somente 64 caracteres hexadecimais, converter para minúsculas e tratar valor não vazio malformado como `InvalidReleaseAssetException`.
9. **Persistência dos identificadores (opção A, escolhida pelo titular em 2026-12-29):** nenhuma garantia além da sessão do app, conforme definida acima. Nenhum identificador pode ser guardado como permanente; o app resolve os identificadores novamente quando precisa. Garantia maior exige decisão própria por origem em `docs/decisoes.md`.

## Decisões em aberto

Nenhuma decisão dos campos e invariantes desta proposta permanece em aberto. Qualquer garantia de persistência além da sessão do app exige decisão própria por origem em `docs/decisoes.md`.

Este documento continua sendo uma proposta de contrato, não uma implementação nem uma autorização para iniciar código. Nenhum tipo ou invariante deve ser convertido em código antes da revisão do titular.
