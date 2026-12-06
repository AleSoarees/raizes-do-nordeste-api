# Requisitos Funcionais (RF)

## 1. Acesso e usuários

| ID | Requisito |
|---|---|
| RF01 | Cadastrar usuário (nome, e-mail e senha), registrando o consentimento LGPD |
| RF02 | Fazer login com retorno de token de acesso, com renovação do token e logout |
| RF03 | Restringir as funcionalidades por perfil (CLIENTE, ATENDENTE, COZINHA, GERENTE, ADMIN) |
| RF04 | Permitir que o administrador cadastre usuários da equipe, atribua perfil e vincule o funcionário a uma unidade |
| RF05 | Permitir que o usuário consulte e atualize o próprio perfil |
| RF06 | Permitir que o cliente conceda ou revogue o consentimento LGPD por finalidade (programa de fidelidade e campanhas) a qualquer momento |
| RF07 | Permitir que o cliente solicite a exclusão ou anonimização dos seus dados pessoais |

## 2. Unidades e cardápio

| ID | Requisito |
|---|---|
| RF08 | Gerenciar unidades da rede (nome, região, tipo de cozinha: completa ou reduzida, horário de funcionamento e situação ativa ou inativa) |
| RF40 | Consultar a lista de unidades da rede, para que o cliente escolha onde pedir |
| RF09 | Gerenciar o catálogo padrão de produtos da rede, mantido pela matriz (cadastro, consulta, alteração e inativação) |
| RF10 | Definir quais produtos do catálogo cada unidade vende, com preço e disponibilidade; a unidade não cria produtos fora do catálogo padrão |
| RF11 | Marcar produtos como sazonais, com período de disponibilidade (ex.: período junino) |
| RF12 | Registrar variações regionais de receita ou descrição por unidade, sem alterar o produto padrão da franquia |
| RF13 | Consultar o cardápio de uma unidade, exibindo apenas itens disponíveis |

## 3. Pedidos

| ID | Requisito |
|---|---|
| RF14 | Criar pedido, pelo próprio cliente ou pela equipe em seu nome, com itens, unidade ativa e `canalPedido` obrigatório (APP, TOTEM, BALCAO, PICKUP, WEB); o sistema calcula o total e registra o preço de cada item no momento da compra, junto com a forma de pagamento escolhida; o cliente pode ser identificado ou não (totem e balcão) |
| RF15 | Permitir que o pedido tenha um campo opcional `identificacao` (número da mesa ou senha de retirada) |
| RF16 | Permitir que o cliente consulte o status do seu pedido |
| RF17 | Listar para a cozinha os pedidos da unidade em ordem de chegada |
| RF18 | Atualizar o status do pedido (AGUARDANDO_PAGAMENTO → EM_PREPARO → PRONTO → ENTREGUE), aceitando apenas transições válidas |
| RF19 | Cancelar pedido informando o motivo, devolvendo o estoque |
| RF20 | Listar pedidos com filtros (`canalPedido`, `status`) e paginação; o cliente vê só os seus, a equipe vê os da sua unidade e a matriz vê todos |
| RF21 | Cancelar automaticamente pedidos que permaneçam em AGUARDANDO_PAGAMENTO além de um tempo limite |

## 4. Estoque

| ID | Requisito |
|---|---|
| RF22 | Controlar o estoque por unidade, com entrada, saída e ajuste (o ajuste exige motivo) |
| RF23 | Consultar o saldo de estoque por unidade |
| RF24 | Bloquear a venda de item sem estoque suficiente |
| RF25 | Dar baixa no estoque ao criar o pedido e devolver ao cancelar, ao recusar o pagamento ou ao expirar o pedido |

## 5. Pagamento (mock)

| ID | Requisito |
|---|---|
| RF26 | Solicitar pagamento ao serviço externo (mock), registrar o resultado em registro próprio, desacoplado do pedido, e devolver ao cliente o status e os dados retornados |
| RF27 | Atualizar o pedido quando o pagamento for aprovado; quando for recusado, manter o pedido com status e mensagem coerentes |
| RF28 | Tratar falha ou lentidão do gateway sem perder o pedido e evitar cobrança duplicada (idempotência) |
| RF29 | Consultar o pagamento de um pedido |

## 6. Fidelização e promoções

| ID | Requisito |
|---|---|
| RF30 | Acumular pontos após pagamento aprovado, somente para clientes com consentimento |
| RF31 | Consultar saldo e histórico de pontos |
| RF32 | Resgatar pontos como desconto no pedido, somente com consentimento |
| RF33 | Manter promoções e campanhas com regras documentadas, com ao menos uma campanha simples aplicável ao pedido |

## 7. Gestão da matriz e auditoria

| ID | Requisito |
|---|---|
| RF34 | Permitir que o gerente consulte o faturamento da sua unidade por período |
| RF35 | Permitir que a matriz consulte o relatório financeiro consolidado e por unidade ou região (faturamento, descontos concedidos e cancelamentos) |
| RF36 | Emitir relatório de produtos mais vendidos |
| RF37 | Emitir relatório de pedidos e vendas por canal |
| RF38 | Registrar em auditoria as operações sensíveis (cancelamentos, descontos e ajustes de estoque) |
| RF39 | Registrar os acessos a dados pessoais |
| RF41 | Permitir que o administrador consulte os registros de auditoria e de acesso a dados pessoais, com filtros por período, usuário e tipo de operação; o gerente consulta apenas a auditoria da sua unidade |

## Decisões de projeto

- **D01 (mesa):** o estudo de caso não cita mesas. Adotei o campo opcional `identificacao` no pedido (RF15), por ser comum em lanchonetes.
- **D02 (estoque):** a baixa ocorre na criação do pedido, para impedir venda acima do saldo. A devolução acontece em cancelamento, pagamento recusado ou expiração (RF25).
- **D03 (cliente anônimo):** no totem e no balcão o cliente pode não ter cadastro. O pedido aceita cliente não identificado, e a fidelização só vale para cliente identificado com consentimento (RF14 e RF30).
- **D04 (padronização da franquia):** o catálogo de produtos é central, mantido pela matriz. As unidades escolhem o que vendem e ajustam preço, disponibilidade e variações regionais, sem quebrar o padrão (RF09, RF10 e RF12).
- **D12 (escopo do MVP):** Pedido → Pagamento mock → Status, autenticação com perfis, estoque por unidade, `canalPedido` e auditoria básica.

## Nível de entrega previsto

| Nível | Itens |
|---|---|
| Implementado | RF01 a RF03, RF13 a RF20, RF22 a RF28, RF38, RF40 |
| Projetado (modelado e documentado, sem código) | RF04 a RF12, RF21, RF29 a RF37, RF39, RF41; descontos progressivos e campanhas segmentadas por idade e perfil (estudo de caso, seção 4) |
| Proposto (apenas descrito) | Metas e indicadores de desempenho por unidade (seção 3); agendamento de retirada para pedidos antecipados do aplicativo (seção 2); notificação ao cliente quando o pedido ficar pronto; alta disponibilidade e escalabilidade em produção (seção 6) |

**Observações:**

- O RF17 é atendido como filtro de status e ordenação da listagem do RF20, sem endpoint próprio.
- No MVP, o RF02 cobre apenas o login (renovação do token e logout são projetados), e o RF22 cobre apenas a entrada de estoque, com a saída feita pelas vendas (RF25).
- Usuários da equipe, unidades, produtos e cardápio entram por carga inicial (seed).
