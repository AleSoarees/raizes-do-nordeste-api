# Descrição de Feature: Realizar pedido e solicitar pagamento

**Casos de uso:** UC04 Realizar pedido (inclui UC15 Validar itens e estoque) e UC05 Solicitar pagamento (inclui UC16 Processar pagamento, mock).

**Requisitos:** RF14, RF15, RF24, RF25, RF26, RF27, RF28 e RF38.

## Descrição

Permite criar um pedido em uma unidade, por um canal de atendimento, validando os itens e o estoque, e pagar esse pedido por meio do gateway de pagamento (mock). O resultado do pagamento atualiza o status do pedido.

## Ator principal

Cliente (APP e WEB) ou Atendente (BALCAO, TOTEM e PICKUP). No totem, o pedido é criado por um usuário de serviço da unidade com perfil ATENDENTE (RN06).

## Demais atores

Gateway de pagamento (mock).

## Pré-condições

1. O usuário está autenticado, com token válido e perfil CLIENTE ou ATENDENTE.
2. A unidade e os produtos existem, e os produtos fazem parte do cardápio da unidade.
3. Em pedidos de APP e WEB, o cliente está identificado.

## Pós-condições

1. O pedido fica gravado com `canalPedido`, itens, preço de cada item, total e status AGUARDANDO_PAGAMENTO, e o estoque tem a baixa dos itens.
2. O pagamento fica registrado em registro próprio, separado do pedido.
3. Pagamento aprovado: o pedido passa para EM_PREPARO.
4. Pagamento recusado: o pedido passa para CANCELADO, com o motivo "pagamento recusado", e o estoque volta.
5. Falha ou timeout do gateway: o pagamento fica PENDENTE e o pedido continua AGUARDANDO_PAGAMENTO.
6. A criação do pedido e a mudança de status ficam registradas na auditoria.

## Fluxo base

### Realizar pedido (UC04)

1. O usuário informa a unidade, o `canalPedido`, os itens (produto e quantidade), a forma de pagamento e, se houver, a `identificacao` (mesa ou senha) e o cliente.
2. O sistema valida o token e o perfil do usuário.
3. O sistema valida os dados: canal válido (RN01), ao menos um item com quantidade inteira maior que zero (RN02) e cliente conforme o canal (RN06).
4. O sistema confirma que a unidade e os produtos existem e que os produtos estão no cardápio da unidade (RN03 e RN20).
5. O sistema verifica o estoque de todos os itens (RN09).
6. O sistema grava o pedido, registra o preço de cada item do cardápio, calcula o total (RN04) e define o status AGUARDANDO_PAGAMENTO (RN05).
7. O sistema dá baixa no estoque, na mesma transação da criação do pedido (RN09).
8. O sistema registra a auditoria da criação do pedido (RN19) e responde com o pedido criado (201).

### Solicitar pagamento (UC05)

9. O usuário solicita o pagamento do pedido, enviando uma chave de idempotência.
10. O sistema confere que o pedido é do usuário (ou da unidade do atendente) e que está em AGUARDANDO_PAGAMENTO (RN12).
11. O sistema envia a solicitação ao gateway (mock) e registra o pagamento (RN14).
12. O gateway aprova o pagamento.
13. O sistema registra o resultado, passa o pedido para EM_PREPARO (RN13) e registra a auditoria da mudança de status.
14. O sistema responde ao cliente com o status do pagamento e os dados retornados pelo gateway.

## Fluxo alternativo e exceções

| ID | Condição | Resposta do sistema |
|---|---|---|
| A1 | Sem token ou token inválido | 401 com o erro padrão |
| A2 | Perfil sem permissão | 403 com o erro padrão |
| A3 | `canalPedido` ausente ou inválido, pedido sem item ou quantidade menor ou igual a zero | 422 com o erro padrão (RN01, RN02) |
| A4 | Unidade ou produto inexistente | 404 com o erro padrão (RN03) |
| A5 | Produto fora do cardápio da unidade | 409 com o erro padrão (RN03) |
| A6 | Estoque insuficiente em algum item | 409 com o erro padrão; nada é baixado (RN09) |
| A7 | Pagamento solicitado para pedido que não está em AGUARDANDO_PAGAMENTO | 409 com o erro padrão (RN12) |
| A8 | Pagamento repetido com a mesma chave de idempotência | Devolve o resultado anterior (aprovado, recusado ou pendente), sem nova cobrança (RN12) |
| A9 | Pagamento recusado pelo gateway | Pagamento RECUSADO; pedido CANCELADO com o motivo "pagamento recusado"; estoque devolvido; resposta com status e mensagem coerentes (RN13 e RN10) |
| A10 | Falha ou timeout do gateway | Pagamento PENDENTE; o pedido não se perde e continua AGUARDANDO_PAGAMENTO; para tentar de novo, o usuário solicita o pagamento com outra chave de idempotência (RN12 e RN13) |

## Regras de negócio

| ID | Regra |
|---|---|
| RN01 | Todo pedido exige `canalPedido` válido |
| RN02 | Ao menos um item, com quantidade inteira maior que zero |
| RN03 | Unidade ou produto inexistente retorna 404; produto fora do cardápio da unidade retorna 409 |
| RN04 | Preço gravado no pedido no momento da compra; total é a soma de quantidade × preço |
| RN05 | O pedido nasce com status AGUARDANDO_PAGAMENTO |
| RN06 | APP e WEB exigem cliente identificado; TOTEM, BALCAO e PICKUP aceitam cliente não identificado |
| RN09 | Baixa de estoque na criação do pedido, tudo ou nada |
| RN10 | O estoque volta ao cancelar o pedido ou ao recusar o pagamento |
| RN12 | Pagamento só para pedido em AGUARDANDO_PAGAMENTO; mesma chave de idempotência não gera nova cobrança |
| RN13 | Resultado do pagamento (aprovado, recusado ou falha) define o status do pedido |
| RN14 | O pagamento é um registro separado; o mock aprova por padrão e permite simular recusa e falha |
| RN19 | Auditoria da criação do pedido e da mudança de status |
