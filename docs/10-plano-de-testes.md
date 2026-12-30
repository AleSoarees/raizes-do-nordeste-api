# Plano de testes

Testei a API com uma coleção Postman, que salvei em `postman/raizes-do-nordeste.postman_collection.json`. Organizei as requisições nas pastas Auth, Unidades, Pedidos, Pagamentos, Estoque e Erros.

## Como executo

Subo o banco e a API, importo a coleção no Postman e executo a coleção inteira, na ordem original. Os logins guardam os tokens em variáveis, e as requisições seguintes usam esses tokens.

Preparei a coleção para ser executada mais de uma vez: ela guarda os ids dos pedidos criados, gera um e-mail e chaves de idempotência novos e repõe no estoque a unidade consumida pelo pedido aprovado. Cada execução cria um cliente, pedidos, pagamentos e registros de auditoria.

## Cenários

| ID | Endpoint | Pré-condição | Entrada | Saída esperada | Requisição |
|---|---|---|---|---|---|
| CT01 | POST /auth/login | Usuário do seed | E-mail e senha válidos | 200, com token e sem senha | Login Cliente (200) |
| CT02 | POST /usuarios | E-mail ainda não cadastrado | Nome, e-mail, senha e consentimento | 201, perfil CLIENTE, sem senha | Cadastrar cliente (201) |
| CT03 | GET /unidades | Token de cliente | Sem corpo | 200 | Listar unidades (200) |
| CT04 | GET /unidades/{id}/cardapio | Token de cliente | Unidade 1 | 200 | Cardápio da unidade (200) |
| CT05 | POST /pedidos | Token de cliente e saldo em estoque | Canal APP, produto 1, quantidade 1 | 201, AGUARDANDO_PAGAMENTO | Criar pedido (201) |
| CT06 | POST /pagamentos | Pedido do CT05 | simulacao = FALHA | 202, PENDENTE; pedido AGUARDANDO_PAGAMENTO | Falha do gateway (202) |
| CT07 | POST /pagamentos | Pedido aguardando pagamento | Chave nova | 201, APROVADO; pedido EM_PREPARO | Pagamento aprovado (201) |
| CT08 | POST /pagamentos | CT07 executado | Mesma chave do CT07 | 200, mesmo pagamento | Chave repetida (200) |
| CT09 | POST /pagamentos | Segundo pedido criado | simulacao = RECUSADO | 201, RECUSADO; pedido CANCELADO | Pagamento recusado (201) |
| CT10 | PATCH /pedidos/{id}/status | Pedido EM_PREPARO, token da cozinha | PRONTO | 200, PRONTO | Marcar PRONTO (200) |
| CT11 | PATCH /pedidos/{id}/status | Pedido PRONTO, token do atendente | ENTREGUE | 200, ENTREGUE | Marcar ENTREGUE (200) |
| CT12 | POST /estoque/entradas | Token do gerente da unidade | Produto 1, quantidade 1 | 201, com o saldo | Entrada de estoque (201) |
| CT13 | GET /pedidos | Nenhuma | Sem token | 401 NAO_AUTENTICADO | Sem token (401) |
| CT14 | GET /estoque | Token de cliente | unidadeId = 1 | 403 ACESSO_NEGADO | Perfil sem permissão (403) |
| CT15 | POST /pedidos | Token de cliente | Sem canalPedido | 422 VALIDACAO | Campo ausente (422) |
| CT16 | POST /pedidos | Token de cliente | Quantidade -1 | 422 VALIDACAO | Quantidade negativa (422) |
| CT17 | POST /pedidos | Token de cliente | Produto 999999 | 404 NAO_ENCONTRADO | Produto inexistente (404) |
| CT18 | POST /pedidos | Token de cliente | Quantidade 100000 | 409 ESTOQUE_INSUFICIENTE | Estoque insuficiente (409) |
| CT19 | POST /pedidos | CT05 executado | SELECT na tabela auditoria | Registro CRIACAO_PEDIDO do pedido | Criar pedido (201) |