# Regras de Negócio (RN)

## 1. Pedido

| ID | Regra |
|---|---|
| RN01 | Todo pedido exige `canalPedido` válido (APP, TOTEM, BALCAO, PICKUP, WEB); ausente ou inválido retorna erro 422 |
| RN02 | O pedido precisa de ao menos um item, e a quantidade de cada item é um inteiro maior que zero (senão 422) |
| RN03 | Unidade ou produto inexistente retorna 404; produto fora do cardápio da unidade retorna 409 |
| RN04 | O preço de cada item vem do cardápio da unidade no momento da compra e fica gravado no pedido; total = soma de (quantidade × preço) |
| RN05 | O pedido nasce com status AGUARDANDO_PAGAMENTO |
| RN06 | APP e WEB exigem cliente identificado; TOTEM, BALCAO e PICKUP aceitam cliente não identificado, sempre com o pedido criado por usuário autenticado (no totem, um usuário de serviço da unidade com perfil ATENDENTE); `identificacao` (mesa ou senha) é opcional |

## 2. Status do pedido

| ID | Regra |
|---|---|
| RN07 | Transições válidas: AGUARDANDO_PAGAMENTO → EM_PREPARO → PRONTO → ENTREGUE; CANCELADO só a partir de AGUARDANDO_PAGAMENTO ou EM_PREPARO; ENTREGUE e CANCELADO são finais; transição inválida retorna 409 |
| RN08 | Quem muda o status: COZINHA (EM_PREPARO → PRONTO), ATENDENTE (PRONTO → ENTREGUE), o sistema (após o pagamento). O cancelamento exige motivo: o cliente cancela o próprio pedido só em AGUARDANDO_PAGAMENTO; ATENDENTE e GERENTE cancelam os pedidos da sua unidade |

## 3. Estoque

| ID | Regra |
|---|---|
| RN09 | A baixa acontece na criação do pedido, tudo ou nada: se um item não tiver saldo, retorna 409 e nada é baixado |
| RN10 | O estoque volta ao cancelar o pedido ou ao pagamento ser recusado |
| RN11 | O saldo nunca fica negativo; a entrada de estoque gera auditoria |

## 4. Pagamento (mock)

| ID | Regra |
|---|---|
| RN12 | O pagamento só pode ser solicitado para pedido em AGUARDANDO_PAGAMENTO; repetir a mesma chave de idempotência devolve o resultado anterior, sem nova cobrança |
| RN13 | Aprovado: o pedido vai para EM_PREPARO. Recusado: o pedido vai para CANCELADO com o motivo "pagamento recusado" e o estoque volta. Falha ou timeout do gateway: o pagamento fica PENDENTE e o pedido continua AGUARDANDO_PAGAMENTO |
| RN14 | O pagamento é um registro separado do pedido (status, valor, forma e resposta do gateway). O mock aprova por padrão e permite simular recusa e falha por um parâmetro de teste |
| RN22 | Ao cancelar um pedido já pago, o pagamento passa a ESTORNADO (simulado) |

## 5. Fidelização (projetada, sem implementação)

| ID | Regra |
|---|---|
| RN15 | Pontos só para cliente identificado com consentimento, creditados após pagamento aprovado: 1 ponto a cada R$ 1,00 pago |
| RN16 | Resgate: cada ponto valeria R$ 0,05 de desconto, exigiria saldo e consentimento e não poderia passar o valor do pedido; os pontos sairiam ao criar o pedido e voltariam se ele fosse cancelado |
| RN17 | Cada pedido aceitaria no máximo um desconto (resgate de pontos ou promoção, ambos projetados). A promoção é descrita como regra documentada |

## 6. LGPD e auditoria

| ID | Regra |
|---|---|
| RN18 | O consentimento é gravado no cadastro com data e finalidade; a compra funciona normalmente sem ele, e o uso de pontos e resgate (projetado) exigiria o consentimento |
| RN19 | Auditoria obrigatória em: criação de pedido, cancelamento, mudança de status e entrada de estoque, registrando usuário, data e hora, ação e entidade; descontos e acesso a dados pessoais de outro usuário entram quando houver desconto e consulta a outros usuários (projetados) |

## 7. Cardápio e acesso

| ID | Regra |
|---|---|
| RN20 | Um produto aparece no cardápio se estiver ativo no catálogo e ativado na unidade; a disponibilidade sazonal e o horário de funcionamento são projetados |
| RN21 | Só o ADMIN cria ou altera produtos do catálogo, que no MVP vem do seed; a unidade define preço e disponibilidade. Funcionário e gerente só acessam dados da unidade a que estão vinculados |

## Decisões adotadas nas regras
- **D05 (pagamento recusado):** a recusa cancela o pedido e devolve o estoque. Uma nova tentativa é um novo pedido, o que evita controlar várias tentativas de pagamento.
- **D06 (cancelamento):** permitido até EM_PREPARO. Pedido já pago e cancelado tem o pagamento estornado de forma simulada (RN22).
- **D07 (pontos):** no programa projetado, 1 ponto por R$ 1,00 pago e cada ponto valeria R$ 0,05.
- **D08 (descontos):** um desconto por pedido, para evitar combinações complexas (RN17).
- **D09 (status por perfil):** a cozinha prepara, o atendente entrega e o sistema muda o status após o pagamento (RN08).
- **D10 (contrato do pedido):** o roteiro traz dois exemplos de criação de pedido: o da seção 5.5 não tem `unidadeId`, e o do anexo não tem `canalPedido`. O contrato adotado reúne os dois: `unidadeId`, `canalPedido`, `clienteId` (opcional), `itens` e `formaPagamento`.
- **D11 (autenticação no totem):** o totem não é um usuário do estudo de caso. Para manter a autorização por perfil em todos os endpoints, ele usa credenciais de um usuário de serviço da unidade com perfil ATENDENTE (RN06).
- **D13 (auditoria de ações do sistema):** a mudança de status feita pelo sistema após o pagamento (aprovação ou recusa) é registrada na auditoria em nome do usuário que solicitou o pagamento (RN19).
