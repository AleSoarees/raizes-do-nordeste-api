# MVP e Fluxo Crítico

**Fluxo: Pedido → Pagamento mock → Atualização de status.**
## Passos do fluxo

| # | Passo | Endpoint (provisório) | Requisitos | Regras |
|---|---|---|---|---|
| 0 | Cadastrar o cliente, com consentimento | `POST /usuarios` | RF01 | RN18 |
| 1 | Login e recebimento do token | `POST /auth/login` | RF02 | RNF01, RNF02 |
| 2 | Listar unidades | `GET /unidades` | RF40 | RN20 |
| 3 | Consultar o cardápio da unidade | `GET /unidades/{id}/cardapio` | RF13 | RN20 |
| 4 | Criar o pedido | `POST /pedidos` | RF14, RF15, RF24, RF25 | RN01 a RN06, RN09 |
| 5 | Solicitar o pagamento (mock) | `POST /pagamentos` | RF26, RF27, RF28 | RN12 a RN14 |
| 6 | Cozinha lista os pedidos da unidade | `GET /pedidos?status=EM_PREPARO` | RF17, RF20 | RN08 |
| 7 | Atualizar o status (PRONTO, ENTREGUE) | `PATCH /pedidos/{id}/status` | RF18 | RN07, RN08 |
| 8 | Cliente acompanha o pedido | `GET /pedidos/{id}` | RF16 | RNF03 |
| 9 | Cancelar o pedido, com motivo | `PATCH /pedidos/{id}/status` (CANCELADO) | RF19 | RN08, RN10, RN22 |

## Resultado do pagamento

| Resultado | Pagamento | Pedido | Estoque e pontos |
|---|---|---|---|
| Aprovado | APROVADO | EM_PREPARO | Pontos creditados (RN15) |
| Recusado | RECUSADO | CANCELADO, motivo "pagamento recusado" | Estoque devolvido (RN10) |
| Falha ou timeout do gateway | PENDENTE | Continua AGUARDANDO_PAGAMENTO | Sem alteração; nova tentativa com a mesma chave de idempotência |

## Perfis no fluxo

| Perfil | Papel no fluxo |
|---|---|
| CLIENTE | Consulta o cardápio, cria o pedido, paga, acompanha e cancela o próprio pedido em AGUARDANDO_PAGAMENTO |
| ATENDENTE | Cria pedidos no balcão e no totem (por usuário de serviço da unidade), solicita o pagamento desses pedidos, marca ENTREGUE e cancela pedidos da unidade |
| COZINHA | Lista os pedidos da unidade e marca PRONTO |
| GERENTE | Cancela pedidos e registra a entrada de estoque da sua unidade |
| ADMIN | Mantém o sistema; unidades, catálogo e usuários vêm do seed (a gestão pela API é projetada) |
| Gateway (sistema externo) | Aprova, recusa ou falha, simulado pelo mock |

## O que acompanha o fluxo no MVP

- Autenticação com token e autorização por perfil em todos os endpoints.
- Estoque por unidade: entrada e consulta de saldo pelo GERENTE, baixa na criação do pedido e devolução no cancelamento.
- Auditoria das ações sensíveis (RN19).
- Erro padronizado em JSON e documentação Swagger.

## Dados iniciais (seed)

- 5 usuários, um por perfil (cliente, atendente, cozinha, gerente e administrador), mais um usuário de serviço do totem com perfil ATENDENTE.
- 2 unidades: uma com cozinha completa e outra com cozinha reduzida.
- Cerca de 5 produtos no catálogo (tapioca, cuscuz recheado, bolo de macaxeira, suco regional e café).
- Cardápio e estoque iniciais para cada unidade.

## Critérios do MVP

| Critério | Evidência |
|---|---|
| Login retorna token válido | `POST /auth/login` retorna 200 |
| Acesso sem token retorna 401 e perfil sem permissão retorna 403 | Testes de autorização |
| Campo ausente ou quantidade negativa retorna 422 | Testes de validação |
| E-mail inválido no cadastro retorna 422 | `POST /usuarios` |
| Pedido válido é criado com status AGUARDANDO_PAGAMENTO | `POST /pedidos` retorna 201 |
| Produto ou unidade inexistente retorna 404 | Teste do fluxo |
| Estoque insuficiente retorna 409 | Teste do fluxo |
| Pagamento aprovado atualiza o pedido para EM_PREPARO | Teste de pagamento |
| Pagamento recusado cancela o pedido, com mensagem coerente | Teste de pagamento |
| Uma ação sensível gera registro de auditoria | Teste de auditoria |
| `canalPedido` é registrado na criação e filtrável na listagem | `GET /pedidos?canalPedido=TOTEM` |

## Fora do MVP (projetado)

Programa de pontos e resgate, promoções, cadastro de unidades, produtos, cardápio e usuários pela API, sazonalidade, relatórios da matriz e os demais itens projetados no arquivo 02 ficam documentados.
