# Contrato da API (Endpoints)

Descrevo aqui o contrato da API que vou implementar: o que cada endpoint faz, o que ele recebe e devolve, quais perfis podem usá-lo e quais erros ele pode retornar. Os endpoints cobrem o fluxo crítico (Pedido → Pagamento mock → Status) e o restante do MVP. Esse mesmo contrato vai orientar o Swagger e a coleção Postman.

## Regras gerais

- Os identificadores vão no caminho (`/pedidos/{id}`).
- A autenticação é por token JWT, enviado no cabeçalho `Authorization: Bearer <token>`. Todos os endpoints exigem o token, exceto `POST /auth/login` e `POST /usuarios`.
- Os perfis são CLIENTE, ATENDENTE, COZINHA, GERENTE e ADMIN. O funcionário só acessa a unidade a que está vinculado, e o cliente só acessa os próprios pedidos (RN21).
- As listagens são paginadas com `page` (começa em 1) e `limit` (padrão 10).
- Datas seguem o formato ISO 8601 em UTC, e valores em reais usam duas casas decimais.
- Nos endpoints com corpo, um JSON inválido devolve 400 (REQUISICAO_INVALIDA).
- Nas listagens, defini que `limit` vai até 100.

Formato das listagens:

```json
{
  "page": 1,
  "limit": 10,
  "totalItens": 1,
  "totalPaginas": 1,
  "dados": []
}
```

## Padrão de erro

Toda falha devolve o mesmo JSON:

```json
{
  "error": "NOME_DO_ERRO",
  "message": "Mensagem legível",
  "details": [
    { "field": "campo", "issue": "problema" }
  ],
  "timestamp": "2026-12-11T12:00:00Z",
  "path": "/rota"
}
```

| HTTP | error | Quando acontece |
|---|---|---|
| 400 | REQUISICAO_INVALIDA | O corpo da requisição não é um JSON válido |
| 401 | CREDENCIAIS_INVALIDAS | E-mail ou senha inválidos no login |
| 401 | NAO_AUTENTICADO | Token ausente, inválido ou expirado |
| 403 | ACESSO_NEGADO | O perfil não tem permissão, ou o recurso é de outra unidade ou de outro cliente |
| 404 | NAO_ENCONTRADO | Recurso inexistente |
| 409 | EMAIL_JA_CADASTRADO | Já existe usuário com esse e-mail |
| 409 | PRODUTO_FORA_DO_CARDAPIO | O produto não está no cardápio da unidade (RN03) |
| 409 | ESTOQUE_INSUFICIENTE | Não há saldo para algum item (RN09) |
| 409 | TRANSICAO_INVALIDA | A mudança de status não é permitida (RN07) |
| 409 | PEDIDO_NAO_AGUARDA_PAGAMENTO | O pedido não está em AGUARDANDO_PAGAMENTO (RN12) |
| 422 | VALIDACAO | Campo ausente, formato inválido ou valor fora do permitido |

Exemplo de erro 401 (token ausente):

```json
{
  "error": "NAO_AUTENTICADO",
  "message": "Token ausente, inválido ou expirado.",
  "details": [],
  "timestamp": "2026-12-11T12:00:00Z",
  "path": "/pedidos"
}
```

Exemplo de erro 403 (perfil sem permissão):

```json
{
  "error": "ACESSO_NEGADO",
  "message": "O perfil informado não pode executar esta operação.",
  "details": [],
  "timestamp": "2026-12-11T12:00:00Z",
  "path": "/estoque"
}
```

Exemplo de erro 404 (pedido inexistente):

```json
{
  "error": "NAO_ENCONTRADO",
  "message": "Pedido não encontrado.",
  "details": [
    { "field": "id", "issue": "Nenhum pedido com o id 9999." }
  ],
  "timestamp": "2026-12-11T12:00:00Z",
  "path": "/pedidos/9999"
}
```

Exemplo de erro 409 (estoque insuficiente):

```json
{
  "error": "ESTOQUE_INSUFICIENTE",
  "message": "Não há quantidade suficiente para um ou mais itens.",
  "details": [
    { "field": "itens[0].quantidade", "issue": "Disponível: 1" }
  ],
  "timestamp": "2026-12-11T12:00:00Z",
  "path": "/pedidos"
}
```

Exemplo de erro 422 (validação):

```json
{
  "error": "VALIDACAO",
  "message": "Dados inválidos.",
  "details": [
    { "field": "canalPedido", "issue": "Valor inválido. Use APP, TOTEM, BALCAO, PICKUP ou WEB." }
  ],
  "timestamp": "2026-12-11T12:00:00Z",
  "path": "/pedidos"
}
```

## Resumo dos endpoints

| Recurso | Método e rota | Perfis | Requisitos |
|---|---|---|---|
| /auth | POST /auth/login | Público | RF02 |
| /usuarios | POST /usuarios | Público | RF01 |
| /unidades | GET /unidades | Qualquer perfil autenticado | RF40 |
| /unidades | GET /unidades/{id}/cardapio | Qualquer perfil autenticado | RF13 |
| /pedidos | POST /pedidos | CLIENTE, ATENDENTE | RF14, RF15, RF24, RF25 |
| /pedidos | GET /pedidos | CLIENTE, ATENDENTE, COZINHA, GERENTE, ADMIN | RF17, RF20 |
| /pedidos | GET /pedidos/{id} | CLIENTE, ATENDENTE, COZINHA, GERENTE, ADMIN | RF16 |
| /pedidos | PATCH /pedidos/{id}/status | CLIENTE, ATENDENTE, COZINHA, GERENTE | RF18, RF19 |
| /pagamentos | POST /pagamentos | CLIENTE, ATENDENTE | RF26, RF27, RF28 |
| /estoque | GET /estoque | GERENTE | RF23 |
| /estoque | POST /estoque/entradas | GERENTE | RF22 |

## /auth

### Login

**Finalidade:** autenticar o usuário e devolver o token de acesso.

**Método e rota:** `POST /auth/login`

**Autenticação e permissão:** público.

**Parâmetros:** nenhum.

**Request:**

```json
{
  "email": "maria@exemplo.com",
  "senha": "Senha@123"
}
```

**Response 200:**

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "user": {
    "id": 10,
    "nome": "Maria Souza",
    "perfil": "CLIENTE"
  }
}
```

**Status codes:** 200, 400, 401 (CREDENCIAIS_INVALIDAS), 422 (VALIDACAO).

**Erros:** seguem o padrão de erro. A resposta nunca devolve a senha nem o hash.

## /usuarios

### Cadastrar cliente

**Finalidade:** cadastrar um novo cliente e registrar o consentimento LGPD.

**Método e rota:** `POST /usuarios`

**Autenticação e permissão:** público.

**Parâmetros:** nenhum.

**Request:**

```json
{
  "nome": "Maria Souza",
  "email": "maria@exemplo.com",
  "senha": "Senha@123",
  "consentimentoFidelidade": true
}
```

O campo `consentimentoFidelidade` é opcional e vale `false` quando não é enviado. O consentimento é gravado com a finalidade, a situação e a data e hora (RN18).

**Response 201:**

```json
{
  "id": 10,
  "nome": "Maria Souza",
  "email": "maria@exemplo.com",
  "perfil": "CLIENTE",
  "consentimentos": [
    {
      "finalidade": "FIDELIDADE",
      "concedido": true,
      "dataHora": "2026-12-11T12:00:00Z"
    }
  ]
}
```

**Status codes:** 201, 400, 409 (EMAIL_JA_CADASTRADO), 422 (VALIDACAO: nome, e-mail ou senha ausentes, e e-mail em formato inválido).

**Erros:** seguem o padrão de erro.

## /unidades

### Listar unidades

**Finalidade:** listar as unidades da rede para o usuário escolher onde pedir.

**Método e rota:** `GET /unidades`

**Autenticação e permissão:** JWT, qualquer perfil.

**Parâmetros:**

- Query: `page` e `limit`.

**Request:** não tem corpo.

**Response 200:**

```json
{
  "page": 1,
  "limit": 10,
  "totalItens": 2,
  "totalPaginas": 1,
  "dados": [
    { "id": 1, "nome": "Raízes do Nordeste - Recife", "regiao": "Nordeste", "tipoCozinha": "COMPLETA" },
    { "id": 2, "nome": "Raízes do Nordeste - Fortaleza", "regiao": "Nordeste", "tipoCozinha": "REDUZIDA" }
  ]
}
```

**Status codes:** 200, 401.

**Erros:** seguem o padrão de erro.

### Consultar o cardápio de uma unidade

**Finalidade:** listar os produtos disponíveis em uma unidade, com o preço dela.

**Método e rota:** `GET /unidades/{id}/cardapio`

**Autenticação e permissão:** JWT, qualquer perfil.

**Parâmetros:**

- Caminho: `id` (número), o identificador da unidade.
- Query: `page` e `limit`.

**Request:** não tem corpo.

**Response 200:**

```json
{
  "page": 1,
  "limit": 10,
  "totalItens": 3,
  "totalPaginas": 1,
  "dados": [
    { "produtoId": 10, "nome": "Tapioca de queijo", "preco": 12.00 },
    { "produtoId": 11, "nome": "Cuscuz recheado", "preco": 15.00 },
    { "produtoId": 13, "nome": "Suco de caju", "preco": 8.00 }
  ]
}
```

Só aparecem os produtos ativos no catálogo e ativados na unidade (RN20).

**Status codes:** 200, 401, 404 (NAO_ENCONTRADO: unidade inexistente).

**Erros:** seguem o padrão de erro.

## /pedidos

### Criar pedido

**Finalidade:** criar um pedido em uma unidade, validando os itens e o estoque, calculando o total e dando baixa no estoque.

**Método e rota:** `POST /pedidos`

**Autenticação e permissão:** JWT, perfis CLIENTE e ATENDENTE.

**Parâmetros:** nenhum.

**Request (cliente pelo aplicativo):**

```json
{
  "unidadeId": 2,
  "canalPedido": "APP",
  "itens": [
    { "produtoId": 10, "quantidade": 2 },
    { "produtoId": 13, "quantidade": 1 }
  ],
  "formaPagamento": "MOCK"
}
```

**Request (atendente no totem, cliente não identificado):**

```json
{
  "unidadeId": 2,
  "canalPedido": "TOTEM",
  "identificacao": "Senha 42",
  "itens": [
    { "produtoId": 11, "quantidade": 1 }
  ],
  "formaPagamento": "MOCK"
}
```

Os campos obrigatórios são `unidadeId`, `canalPedido`, `itens` (com ao menos um item) e `formaPagamento`. Os campos `clienteId` e `identificacao` são opcionais. Quando o usuário é CLIENTE, o pedido é dele, e o `clienteId` vem do token. Quando o canal é APP ou WEB, o cliente precisa estar identificado (RN06).

**Response 201:**

```json
{
  "id": 9001,
  "canalPedido": "APP",
  "status": "AGUARDANDO_PAGAMENTO",
  "unidadeId": 2,
  "clienteId": 10,
  "identificacao": null,
  "formaPagamento": "MOCK",
  "total": 32.00,
  "itens": [
    { "produtoId": 10, "quantidade": 2, "precoUnitario": 12.00 },
    { "produtoId": 13, "quantidade": 1, "precoUnitario": 8.00 }
  ],
  "criadoEm": "2026-12-11T12:00:00Z"
}
```

**Status codes:**

- 201: pedido criado.
- 401: NAO_AUTENTICADO.
- 403: ACESSO_NEGADO (perfil COZINHA, GERENTE ou ADMIN).
- 404: NAO_ENCONTRADO (unidade ou produto inexistente).
- 409: PRODUTO_FORA_DO_CARDAPIO ou ESTOQUE_INSUFICIENTE (nada é baixado).
- 422: VALIDACAO (`canalPedido` ausente ou inválido, pedido sem itens, quantidade menor ou igual a zero, ou canal APP ou WEB sem cliente identificado).

**Erros:** seguem o padrão de erro.

### Listar pedidos

**Finalidade:** listar pedidos com filtros e paginação, em ordem de chegada.

**Método e rota:** `GET /pedidos`

**Autenticação e permissão:** JWT. O CLIENTE vê só os seus pedidos, ATENDENTE, COZINHA e GERENTE veem os da unidade a que estão vinculados, e o ADMIN vê todos.

**Parâmetros:**

- Query: `canalPedido` (APP, TOTEM, BALCAO, PICKUP ou WEB), `status`, `unidadeId` (usado só pelo ADMIN), `page` e `limit`.
- Exemplo: `GET /pedidos?canalPedido=APP&status=AGUARDANDO_PAGAMENTO&page=1&limit=10`.

**Request:** não tem corpo.

**Response 200:**

```json
{
  "page": 1,
  "limit": 10,
  "totalItens": 1,
  "totalPaginas": 1,
  "dados": [
    {
      "id": 9001,
      "canalPedido": "APP",
      "status": "EM_PREPARO",
      "unidadeId": 2,
      "identificacao": null,
      "total": 32.00,
      "criadoEm": "2026-12-11T12:00:00Z"
    }
  ]
}
```

Os pedidos vêm do mais antigo para o mais recente, que é a ordem de chegada que a cozinha precisa (RF17).

**Status codes:** 200, 401, 403 (ACESSO_NEGADO: `unidadeId` de outra unidade), 422 (VALIDACAO: `canalPedido` ou `status` com valor inválido).

**Erros:** seguem o padrão de erro.

### Consultar pedido

**Finalidade:** consultar um pedido, com os itens e o status atual.

**Método e rota:** `GET /pedidos/{id}`

**Autenticação e permissão:** JWT. O CLIENTE só consulta os seus pedidos, e ATENDENTE, COZINHA e GERENTE só os da sua unidade. O ADMIN consulta qualquer um.

**Parâmetros:**

- Caminho: `id` (número), o identificador do pedido.

**Request:** não tem corpo.

**Response 200:**

```json
{
  "id": 9001,
  "canalPedido": "APP",
  "status": "EM_PREPARO",
  "unidadeId": 2,
  "clienteId": 10,
  "identificacao": null,
  "formaPagamento": "MOCK",
  "total": 32.00,
  "motivoCancelamento": null,
  "itens": [
    { "produtoId": 10, "quantidade": 2, "precoUnitario": 12.00 },
    { "produtoId": 13, "quantidade": 1, "precoUnitario": 8.00 }
  ],
  "criadoEm": "2026-12-11T12:00:00Z"
}
```

**Status codes:** 200, 401, 403 (ACESSO_NEGADO), 404 (NAO_ENCONTRADO).

**Erros:** seguem o padrão de erro.

### Atualizar o status ou cancelar o pedido

**Finalidade:** mudar o status do pedido (PRONTO, ENTREGUE) ou cancelá-lo, com o motivo.

**Método e rota:** `PATCH /pedidos/{id}/status`

**Autenticação e permissão:** JWT, conforme a RN08:

- COZINHA muda de EM_PREPARO para PRONTO.
- ATENDENTE muda de PRONTO para ENTREGUE.
- CLIENTE cancela o próprio pedido, só em AGUARDANDO_PAGAMENTO.
- ATENDENTE e GERENTE cancelam os pedidos da sua unidade.

A passagem para EM_PREPARO é feita apenas pelo sistema, depois do pagamento aprovado.

**Parâmetros:**

- Caminho: `id` (número), o identificador do pedido.

**Request (marcar como pronto):**

```json
{
  "status": "PRONTO"
}
```

**Request (cancelar):**

```json
{
  "status": "CANCELADO",
  "motivo": "Cliente desistiu do pedido"
}
```

**Response 200:**

```json
{
  "id": 9001,
  "status": "CANCELADO",
  "motivoCancelamento": "Cliente desistiu do pedido"
}
```

No cancelamento, o estoque volta (RN10) e, se o pedido já estava pago, o pagamento passa a ESTORNADO, de forma simulada (RN22). A mudança fica registrada na auditoria (RN19).

**Status codes:**

- 200: status atualizado.
- 401: NAO_AUTENTICADO.
- 403: ACESSO_NEGADO (o perfil não pode fazer essa mudança, ou o pedido é de outra unidade ou de outro cliente).
- 404: NAO_ENCONTRADO.
- 409: TRANSICAO_INVALIDA.
- 422: VALIDACAO (status inválido, ou cancelamento sem `motivo`).

Exemplo de erro 409:

```json
{
  "error": "TRANSICAO_INVALIDA",
  "message": "Não é possível mudar o pedido de ENTREGUE para PRONTO.",
  "details": [
    { "field": "status", "issue": "Transição de ENTREGUE para PRONTO não permitida." }
  ],
  "timestamp": "2026-12-11T12:00:00Z",
  "path": "/pedidos/9001/status"
}
```

## /pagamentos

### Solicitar pagamento

**Finalidade:** solicitar o pagamento de um pedido ao gateway (mock), registrar o resultado e atualizar o status do pedido.

**Método e rota:** `POST /pagamentos`

**Autenticação e permissão:** JWT, perfis CLIENTE (dono do pedido) e ATENDENTE (da unidade do pedido).

**Parâmetros:** nenhum.

**Request:**

```json
{
  "pedidoId": 9001,
  "chaveIdempotencia": "2f6c1f5e-0d7e-4b8e-9d3a-1a2b3c4d5e6f"
}
```

O campo `simulacao` é opcional e serve só para testar o mock (RN14). Ele aceita `APROVADO` (o padrão), `RECUSADO` ou `FALHA`:

```json
{
  "pedidoId": 9001,
  "chaveIdempotencia": "7b1d9a40-3c52-4f0e-8a6b-5d4c3b2a1f00",
  "simulacao": "RECUSADO"
}
```

**Response 201 (aprovado):**

```json
{
  "id": 501,
  "pedidoId": 9001,
  "status": "APROVADO",
  "valor": 32.00,
  "forma": "MOCK",
  "mensagem": "Pagamento aprovado.",
  "gateway": { "retorno": "APROVADO", "mensagem": "Pagamento aprovado pelo gateway (mock)." },
  "pedido": { "id": 9001, "status": "EM_PREPARO" },
  "criadoEm": "2026-12-11T12:01:00Z"
}
```

**Response 201 (recusado):**

```json
{
  "id": 502,
  "pedidoId": 9001,
  "status": "RECUSADO",
  "valor": 32.00,
  "forma": "MOCK",
  "mensagem": "Pagamento recusado pelo gateway.",
  "gateway": { "retorno": "RECUSADO", "mensagem": "Pagamento recusado pelo gateway (mock)." },
  "pedido": { "id": 9001, "status": "CANCELADO" },
  "criadoEm": "2026-12-11T12:01:00Z"
}
```

**Response 202 (falha ou timeout do gateway):**

```json
{
  "id": 503,
  "pedidoId": 9001,
  "status": "PENDENTE",
  "valor": 32.00,
  "forma": "MOCK",
  "mensagem": "O gateway não respondeu. O pedido continua aguardando pagamento; solicite o pagamento novamente com outra chave de idempotência.",
  "gateway": null,
  "pedido": { "id": 9001, "status": "AGUARDANDO_PAGAMENTO" },
  "criadoEm": "2026-12-11T12:01:00Z"
}
```

**Repetição da mesma chave:** enviar de novo a mesma `chaveIdempotencia` para o mesmo pedido devolve 200 com o resultado anterior, sem nova cobrança (RN12).

**Status codes:**

- 201: pagamento registrado, aprovado ou recusado.
- 202: falha ou timeout do gateway, com o pagamento PENDENTE.
- 200: repetição da mesma chave, com o resultado anterior.
- 401: NAO_AUTENTICADO.
- 403: ACESSO_NEGADO (o pedido é de outro cliente ou de outra unidade).
- 404: NAO_ENCONTRADO (pedido inexistente).
- 409: PEDIDO_NAO_AGUARDA_PAGAMENTO.
- 422: VALIDACAO (`pedidoId` ou `chaveIdempotencia` ausentes, ou `simulacao` inválida).

**Erros:** seguem o padrão de erro.

## /estoque

### Consultar o saldo de estoque de uma unidade

**Finalidade:** consultar o saldo de cada produto no estoque de uma unidade.

**Método e rota:** `GET /estoque`

**Autenticação e permissão:** JWT, perfil GERENTE, somente da própria unidade.

**Parâmetros:**

- Query: `unidadeId` (obrigatório), `page` e `limit`.
- Exemplo: `GET /estoque?unidadeId=2&page=1&limit=10`.

**Request:** não tem corpo.

**Response 200:**

```json
{
  "page": 1,
  "limit": 10,
  "totalItens": 2,
  "totalPaginas": 1,
  "dados": [
    { "produtoId": 10, "produto": "Tapioca de queijo", "quantidade": 40 },
    { "produtoId": 13, "produto": "Suco de caju", "quantidade": 25 }
  ]
}
```

**Status codes:** 200, 401, 403 (ACESSO_NEGADO: perfil diferente de GERENTE, ou unidade que não é a do gerente), 404 (NAO_ENCONTRADO: unidade inexistente), 422 (VALIDACAO: `unidadeId` ausente).

**Erros:** seguem o padrão de erro.

### Registrar entrada de estoque

**Finalidade:** registrar a entrada de um produto no estoque de uma unidade.

**Método e rota:** `POST /estoque/entradas`

**Autenticação e permissão:** JWT, perfil GERENTE, somente da própria unidade.

**Parâmetros:** nenhum.

**Request:**

```json
{
  "unidadeId": 2,
  "produtoId": 10,
  "quantidade": 50
}
```

**Response 201:**

```json
{
  "unidadeId": 2,
  "produtoId": 10,
  "saldo": 90
}
```

A entrada fica registrada na auditoria (RN19).

**Status codes:** 201, 401, 403 (ACESSO_NEGADO), 404 (NAO_ENCONTRADO: unidade ou produto inexistente), 422 (VALIDACAO: `quantidade` menor ou igual a zero, ou campos ausentes).

**Erros:** seguem o padrão de erro.

## Decisões do contrato

- **D14 (falha do gateway):** defini que a falha ou o timeout do gateway devolve 202, com o pagamento PENDENTE e uma mensagem clara. Escolhi 202 porque a solicitação foi registrada e o pedido não se perde, e porque o pagamento pode ser tentado de novo. Isso fecha a pendência da Descrição de Feature (exceção A10).
- **D15 (chave de idempotência e simulação):** optei por receber a chave no corpo, no campo `chaveIdempotencia`, com o mesmo nome da coluna da tabela `pagamento`. O parâmetro de teste do mock é o campo `simulacao`, com os valores APROVADO, RECUSADO e FALHA (RN14).
- **D16 (pagamento recusado):** defini que a recusa devolve 201 com o status RECUSADO, porque a tentativa de pagamento foi registrada. O cancelamento do pedido aparece no campo `pedido.status`.
- **D17 (login em todos os endpoints):** optei por exigir o token em todos os endpoints, exceto o cadastro e o login. Isso inclui a consulta de unidades e de cardápio, como no diagrama de casos de uso.
- **D18 (cadastro público):** defini que o cadastro público cria sempre um usuário com perfil CLIENTE. Os usuários da equipe entram pela carga inicial (seed).
