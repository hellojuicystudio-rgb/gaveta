# AGENTS.md: regras de desenvolvimento do Gaveta

Estas regras valem para qualquer pessoa ou agente que alterar este repositório. Elas são obrigatórias. Em caso de conflito com outro documento, esta regra prevalece e a divergência deve ser registrada em um issue.

## 1. Arquitetura modular

- Respeite a estrutura de módulos e as regras de dependência descritas em `docs/arquitetura.md`.
- Não crie dependência de uma feature para outra feature.
- Não acesse `ContentResolver`, `File` ou clientes de rede a partir de telas ou ViewModels. Use as interfaces de `core:*`.
- Não adicione um módulo novo sem atualizar `docs/arquitetura.md` no mesmo commit.
- Não adicione dependência de Android em `core:model` nem em `core:common`.

## 2. Código

- Linguagem: Kotlin. Interface: Jetpack Compose com Material 3.
- Estado de tela em `StateFlow` imutável. Eventos da UI sobem para o ViewModel.
- I/O sempre fora da thread principal, com dispatcher injetado. Nunca use `Dispatchers.IO` fixo em código de negócio.
- Cancelamento cooperativo: verifique cancelamento em laços longos.
- Erros tipados. Não use `Exception` genérica para fluxo de controle.
- Não registre caminhos, nomes de arquivo, URLs de download ou conteúdo em logs.

## 3. Licença e créditos

- Todo arquivo de código novo começa com o cabeçalho SPDX `GPL-3.0-only`.
- Antes de adicionar uma dependência, confirme a licença e a versão mínima de Android. Registre-a em `CREDITS.md` e, se houver aviso obrigatório, em `NOTICE`.
- Não copie código, textos, ícones, telas ou assets de outros projetos sem registro de origem e licença compatível.
- Não use personagens, ilustrações ou marcas de terceiros.

## 4. Segurança

- Não commitar chaves de API, tokens, certificados privados ou arquivos de keystore.
- Não adicionar `QUERY_ALL_PACKAGES` sem justificativa escrita no pull request.
- Operações de exclusão exigem confirmação explícita do usuário. Nunca apague sem essa confirmação.
- Mover entre origens: copie, verifique o destino e só então exclua a origem.
- Atualizações e instalações só começam por ação explícita do usuário.

## 5. Testes e qualidade

- Toda lógica de decisão em `core:*` tem teste unitário.
- Alterações em operações de arquivo exigem teste com provedor fake e teste instrumentado quando tocam SAF ou MediaStore.
- Testes instrumentados deverão rodar em emulador Android no runner padrão hospedado do GitHub Actions, somente em pull requests, sem secrets e sem permissão de escrita; a política, ainda não configurada, está em `docs/decisoes.md`.
- O teste de arquitetura deve passar antes do merge.
- Lint e formatação devem passar no CI.

## 6. Commits e pull requests

- Commits no formato Conventional Commits (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`, `chore:`).
- Um pull request altera um módulo ou um assunto. Mudanças amplas são divididas.
- A descrição do pull request informa: o que mudou, por que, como foi testado e quais riscos existem.

## 7. Escopo

- Não implemente funcionalidades fora do MVP sem decisão registrada em `docs/decisoes.md`.
- XAPK, APKS, lixeira própria, VirusTotal e transferências para outros aparelhos ficam fora do MVP.
