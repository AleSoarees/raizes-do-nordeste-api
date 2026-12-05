# Regras de Negócio (RN)

## 1. Pedido

| ID | Regra |
|---|---|
| RN01 | Todo pedido exige `canalPedido` válido (APP, TOTEM, BALCAO, PICKUP, WEB); ausente ou inválido retorna erro 422 |
| RN02 | O pedido precisa de ao menos um item, e a quantidade de cada item é um inteiro maior que zero (senão 422) |
| RN03 | Unidade ou produto inexistente retorna 404; unidade inativa, produto fora do cardápio da unidade ou fora do período sazonal retorna 409 |
| RN04 | O preço de cada item vem do cardápio da unidade no momento da compra e fica gravado no pedido; total = soma de (quantidade × preço) menos o desconto |
| RN05 | O pedido nasce com status AGUARDANDO_PAGAMENTO |
| RN06 |APP e WEB exigem cliente identificado; TOTEM, BALCAO e PICKUP aceitam cliente não identificado, sempre com o pedido criado por usuário autenticado (no totem, um usuário de serviço da unidade com perfil ATENDENTE); `identificacao` (mesa ou senha) é opcional |

## 2. Status do pedido

| ID | Regra |
|---|---|
| RN07 | Transições válidas: AGUARDANDO_PAGAMENTO → EM_PREPARO → PRONTO → ENTREGUE; CANCELADO só a partir de AGUARDANDO_PAGAMENTO ou EM_PREPARO; ENTREGUE e CANCELADO são finais; transição inválida retorna 409 |
| RN08 | Quem muda o status: COZINHA (EM_PREPARO → PRONTO), ATENDENTE (PRONTO → ENTREGUE), o sistema (após o pagamento). O cancelamento exige motivo: o cliente cancela o próprio pedido só em AGUARDANDO_PAGAMENTO; ATENDENTE e GERENTE cancelam os pedidos da sua unidade |

## 3. Estoque

| ID | Regra |
|---|---|
| RN09 | A baixa acontece na criação do pedido, tudo ou nada: se um item não tiver saldo, retorna 409 informando o saldo disponível e nada é baixado |
| RN10 | O estoque volta ao cancelar o pedido ou ao pagamento ser recusado |
| RN11 | O saldo nunca fica negativo; o ajuste manual exige motivo e gera auditoria |

## 4. Pagamento (mock)

| ID | Regra |
|---|---|
| RN12 | O pagamento só pode ser solicitado para pedido em AGUARDANDO_PAGAMENTO; repetir a mesma chave de idempotência devolve o resultado anterior, sem nova cobrança |
| RN13 | Aprovado: o pedido vai para EM_PREPARO. Recusado: o pedido vai para CANCELADO com o motivo "pagamento recusado" e o estoque volta. Falha ou timeout do gateway: o pagamento fica PENDENTE e o pedido continua AGUARDANDO_PAGAMENTO |
| RN14 | O pagamento é um registro separado do pedido (status, valor, forma e resposta do gateway). O mock aprova por padrão e permite simular recusa e falha por um parâmetro de teste |
| RN22 | Ao cancelar um pedido já pago, o pagamento passa a ESTORNADO (simulado) e os pontos creditados por ele são estornados |

## 5. Fidelização

| ID | Regra |
|---|---|
| RN15 | Pontos só para cliente identificado com consentimento, creditados após pagamento aprovado: 1 ponto a cada R$ 1,00 pago |
| RN16 | Resgate (Projetado, sem implementação): cada ponto vale R$ 0,05 de desconto, exige saldo e consentimento e não pode passar o valor do pedido; os pontos saem ao criar o pedido e voltam se ele for cancelado |
| RN17 | Cada pedido aceita no máximo um desconto (resgate de pontos ou promoção). A promoção é descrita como regra documentada, sem implementação |

## 6. LGPD e auditoria

| ID | Regra |
|---|---|
| RN18 | O consentimento é gravado no cadastro com data e finalidade; sem consentimento não há pontos nem resgate, e a compra funciona normalmente |
| RN19 | Auditoria obrigatória em: criação de pedido, cancelamento, desconto aplicado, ajuste de estoque, mudança de status e acesso a dados pessoais de outro usuário, registrando usuário, data e hora, ação e entidade |

## 7. Cardápio e acesso

| ID | Regra |
|---|---|
| RN20 | Um produto aparece no cardápio se estiver ativo no catálogo, ativado na unidade, a unidade estiver ativa e, se for sazonal, dentro do período. O horário de funcionamento é só informativo |
| RN21 | Só o ADMIN cria ou altera produtos do catálogo; a unidade define preço e disponibilidade. Funcionário e gerente só acessam dados da unidade a que estão vinculados |

## Decisões adotadas nas regras

- **D05 (pagamento recusado):** a recusa cancela o pedido e devolve o estoque. Uma nova tentativa é um novo pedido, o que evita controlar várias tentativas de pagamento.
- **D06 (cancelamento):** permitido até EM_PREPARO. Pedido já pago e cancelado tem o pagamento estornado de forma simulada (RN22).
- **D07 (pontos):** 1 ponto por R$ 1,00 e cada ponto vale R$ 0,05. 
- **D08 (descontos):** um desconto por pedido, para evitar combinações complexas (RN17).
- **D09 (status por perfil):** a cozinha prepara, o atendente entrega e o sistema muda o status após o pagamento (RN08).
- **D10 (contrato do pedido):** O contrato adotado reúne: `unidadeId`, `canalPedido`, `clienteId` (opcional), `itens` e `formaPagamento`.
- **D11 (autenticação no totem):** o totem não é um usuário do estudo de caso. Para manter a autorização por perfil em todos os endpoints, ele usa credenciais de um usuário de serviço da unidade com perfil ATENDENTE (RN06).
