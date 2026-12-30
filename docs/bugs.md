# Registro de bugs de testes físicos

Este arquivo registra **somente falhas encontradas em testes físicos conduzidos pelo titular em aparelhos reais**. Resultados aprovados não entram neste registro.

Uma falha pode ser registrada manualmente, mesmo quando ainda não existe teste automatizado que a reproduza. Nesse caso, o campo "teste que falha" indica `sem teste automatizado` e os passos para reproduzir são obrigatórios.

## Formato de cada entrada

Cada entrada deve incluir:

- **ID:** `BUG-AAAA-NNN`.
- **Sintoma:** descrição objetiva da falha.
- **Origem:** somente `aparelho físico`.
- **Dispositivo e versão do Android:** modelo do aparelho e versão do sistema testada.
- **Passos para reproduzir:** sequência observada no aparelho. Obrigatório mesmo sem teste automatizado.
- **Teste que falha:** caminho relativo ao repositório para o teste relacionado, quando existir. Se não existir, escreva `sem teste automatizado`. Nunca use um caminho local do aparelho ou da máquina.
- **Status:** `aberto`, `em correção`, `corrigido` ou `não reproduzível`.

Não inclua nomes de arquivos pessoais, caminhos do usuário, URLs de download ou conteúdo de arquivos.

## Entradas

Nenhuma falha física registrada ainda.
