# Arquitetura do Gaveta

## Estado deste documento

Esta é a arquitetura planejada do Gaveta. O repositório contém o scaffold Gradle e o módulo puro de domínio `:core:model`; esta PR acrescenta o módulo Android `:app` como casca Compose estática. A casca não implementa acesso/operações de arquivos, rede ou `ContentResolver`. Este documento define responsabilidades e direção de dependências; não fixa APIs, nomes de classes ou contratos além dos já registrados. Decisões pendentes estão em [`decisoes.md`](decisoes.md).

## Princípios

- O projeto é modular desde o início e será desenvolvido por módulo ou assunto pequeno.
- A UI é uma camada de apresentação: envia eventos ao ViewModel e observa estado imutável em `StateFlow`.
- Telas e ViewModels não acessam diretamente `ContentResolver`, `File` ou clientes HTTP. O acesso passa pelas abstrações apropriadas de `core:*`.
- Providers de arquivos têm capacidades e limitações diferentes. A arquitetura não deve fingir que SAF, MediaStore e armazenamento acessível ao app são um filesystem universal.
- `:app` é a raiz de composição: monta navegação e injeção de dependências, sem regra de negócio.
- O escopo atual e os limites do MVP prevalecem sobre recomendações ou ideias dos relatórios de pesquisa. Consulte [`decisoes.md`](decisoes.md).

## Módulos planejados

| Módulo | Responsabilidade | Limites principais |
|---|---|---|
| `:app` | Raiz de composição Android; nesta etapa contém Activity launcher, tema e preview estático da tela inicial. | Não contém regra de negócio; sem acesso a arquivos ou rede. A tela é somente apresentação; ícones e categorias continuam placeholders. |
| `:core:model` | Modelos puros do domínio, como itens de arquivo, volumes e releases de atualização. Proposta de contratos em [`contratos-core-model.md`](contratos-core-model.md). | Sem Android e sem dependência de outros módulos do projeto. |
| `:core:common` | Tipos/utilitários compartilhados, como resultado tipado, dispatchers injetáveis e formatação de tamanho. | Sem Android e sem dependência de outros módulos do projeto. |
| `:core:designsystem` | Tema Material 3, cores, tipografia, componentes visuais e ícones reutilizáveis. PixilUI Icons foi escolhida como base de ícones para navegação e ações; **Inter** (`SIL OFL 1.1`, aprovada em 2026-12-29, ainda sem arquivos adicionados) foi escolhida como fonte tipográfica. | Apresentação compartilhada; não contém acesso a arquivos ou regra de negócio. Assets e fontes ainda não foram incorporados; origem, licença e pendências estão em `docs/decisoes.md` e `CREDITS.md`. |
| `:core:storage` | Acesso a origens de arquivos, incluindo armazenamento acessível ao app, SAF e MediaStore, exposto por interfaces. | Representa capacidades e erros de cada origem; não promete cobertura universal. |
| `:core:operations` | Casos de uso de criar, renomear, copiar, mover e excluir. | Mantém a política de confirmar exclusão e verificar destino antes de remover uma origem em movimento entre origens. |
| `:core:network` | Comunicação HTTP com as GitHub Releases do projeto. | Trata cache/ETag, paginação, limites de taxa e erros sem expor clientes de rede à UI. |
| `:core:apk` | Leitura de metadados de APK e integração com instalação do sistema via `PackageInstaller`. | O formato do MVP é APK monolítico. Não presume um scanner antimalware nem adota `apksig` como funcionalidade geral. |
| `:feature:browser` | Navegação de pastas, seleção múltipla e apresentação das operações de arquivo. | Depende apenas de módulos `core:*`; não chama APIs de storage diretamente. |
| `:feature:storage` | Painel de capacidade por volume e totais enumerados com origem e cobertura indicadas. | Mantém separados capacidade do volume e inventário parcial de arquivos. |
| `:feature:updates` | Verificação manual de releases, escolha de canal e apresentação de atualização disponível. | Stable por padrão; prerelease somente por opção explícita; nenhuma instalação automática. |
| `:feature:install` | Fluxo visível de confirmação e instalação de APK. | A confirmação do app não substitui a confirmação/ação exigida pelo Android. |
| `:feature:settings` | Configurações e busca manual de atualizações. O briefing cita “Verificar APK”, mas seu escopo ainda está em aberto. | Não implementar scanner sem decisão; não introduzir comportamentos ainda indefinidos, como “Cofre” sem proteção real. |
| `:testing` | Fakes e utilitários compartilhados pelos testes. | Código de suporte a testes; não é dependência de produção do app. |

A lista mistura módulos existentes e planejados. Nesta branch, `:app` e `:core:model` são os módulos incluídos em `settings.gradle.kts`; os demais continuam planejados. Não crie módulo novo sem atualizar este documento no mesmo commit e registrar a decisão de escopo quando necessária.

## Regras de dependência

1. Features (`:feature:*`) podem depender de `:core:*`, mas nunca umas das outras.
2. `:core:*` não depende de `:feature:*`.
3. `:core:model` e `:core:common` não dependem de Android nem de qualquer outro módulo do projeto.
4. `:app` pode compor as features e os módulos necessários para iniciar a aplicação; nenhuma outra feature conhece todas as demais.
5. Navegação/coordenação entre features ocorre pela composição em `:app` ou por contratos compartilhados apropriados em `core`, nunca por referência direta entre features.
6. Tela/Compose/ViewModel não chama `ContentResolver`, `java.io.File` ou cliente de rede. A UI interage com interfaces de `core:*` e apresenta resultados.
7. Declare versões de bibliotecas externas no catálogo `libs.versions.toml`; antes de adicionar dependência, confirme licença e compatibilidade com `minSdk 26`, registre-a em `CREDITS.md` e inclua avisos obrigatórios em `NOTICE`.
8. Atualizar `docs/arquitetura.md` no mesmo commit que adicionar ou reorganizar módulos.

### Direção permitida, em resumo

```text
:app  ->  :feature:*  ->  :core:*
  └────────────────────> :core:*

:core:* -X-> :feature:*
:feature:* -X-> :feature:*
:core:model e :core:common -X-> Android e outros módulos do projeto
```

O diagrama mostra apenas direção permitida. Não define quais interfaces existem nem o grafo exato de dependências entre cada feature e cada core.

## Fronteiras dos fluxos

### Arquivos e providers

A feature de navegação apresenta seleção e ações; abstrações em `core:storage` representam as origens e suas capacidades; `core:operations` coordena as regras de domínio. Cada operação deve respeitar o que o provider permite e devolver estados/erros que a UI consiga explicar. Não deduza suporte a renomear, mover ou excluir apenas por a origem parecer uma pasta local.

Em movimento entre origens, a regra do produto é copiar, verificar o destino (incluindo SHA-256) e somente depois excluir a origem após confirmação explícita. Falha de cópia, verificação, permissão ou exclusão não pode ser relatada como sucesso integral; a origem é preservada se a verificação falhar. Os detalhes de retomada, conflitos de nome e recuperação precisam de decisões e testes próprios.

### Painel de armazenamento

A feature recebe dados claramente identificados como capacidade do volume ou como enumeração de itens acessíveis em uma origem. Apresente fonte, escopo e horário; indique resultado parcial quando houver limites, falhas ou acesso incompleto. Não some fontes com cobertura diferente como “uso total”.

### Atualizações e instalação

`core:network` trata a consulta à API de releases e seus limites. `:feature:updates` inicia verificação por ação do usuário, aplica stable como padrão e oferece prerelease apenas após opção explícita. O APK baixado fica temporário até ser inspecionado e validado; digest, quando presente, é comparado, mas não deve ser apresentado como autenticação independente do canal. A feature de instalação entrega o fluxo ao `PackageInstaller` e aguarda o resultado final do sistema.

Não invente endpoint final, formato de manifesto assinado, política de fingerprint/rotação de chaves ou mecanismo de verificação de assinatura. As pendências de confiança do updater estão em `docs/decisoes.md`.

## Concorrência, estado e erros

- Mantenha estado de tela imutável em `StateFlow`; eventos da UI são tratados pelo ViewModel.
- I/O e trabalho caro ocorrem fora da thread principal, usando dispatcher injetado. Código de negócio não fixa `Dispatchers.IO`.
- Operações longas devem cooperar com cancelamento, com atenção a laços; a interface deve distinguir progresso, cancelamento, falha parcial e estado terminal quando aplicável.
- Use erros tipados em vez de `Exception` genérica como controle de fluxo.
- Não converter falha, volume inacessível ou varredura parcial em zero ou sucesso.
- Caminhos, nomes de arquivos, URLs de download e conteúdo não devem ir para logs.

Estas regras não escolhem uma biblioteca de persistência ou serviço em background. WorkManager, UIDT e foreground service aparecem nos relatórios como opções conforme necessidade, não como tecnologias aprovadas por este documento.

## Testes e evolução

- Toda lógica de decisão em `core:*` exige teste unitário.
- Operações de arquivo exigem testes com provider fake; mudanças que toquem SAF ou MediaStore também exigem testes instrumentados.
- Um teste de arquitetura deve falhar quando as regras de dependência forem violadas.
- Lint e formatação devem passar no CI antes do merge.
- Testes unitários de `core:*` e testes instrumentados ficam no repositório público, conforme `docs/decisoes.md` (decisão de 2026-12-29). Qualquer mudança nessa regra exige nova decisão registrada lá.
- A PR da casca ainda não teve CI/build Android executado. Duas tentativas locais anteriores: a primeira falhou por import incorreto de `ComposeView`, corrigido depois; a segunda compilou o Kotlin, mas o AAPT2 x86-64 falhou no host ARM64. Nenhum APK foi gerado. Os workflows da casca pulam PRs em rascunho; o primeiro CI Android aguarda revisão do titular.

Módulos e contratos podem evoluir quando houver necessidade real, mas uma mudança deve ser pequena, explicada, testada e compatível com o escopo. Registre no mesmo PR qualquer alteração de fronteira ou decisão que afete arquitetura.
