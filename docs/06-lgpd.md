# LGPD, Privacidade e Segurança

## 1. Dados pessoais coletados

| Dado | Titular | Finalidade | Base legal |
|---|---|---|---|
| Nome e e-mail | Cliente | Identificar o cliente, permitir o login e vincular os pedidos | Execução de contrato (art. 7º, V) |
| Senha | Cliente e funcionário | Autenticar; guardada apenas como hash (BCrypt) | Execução de contrato (art. 7º, V) |
| Pedidos e pagamentos (valor, forma e status; sem dados de cartão) | Cliente | Prestar o serviço, acompanhar o pedido e manter o registro financeiro | Execução de contrato e cumprimento de obrigação legal (art. 7º, V e II) |
| Pontos e histórico de fidelidade (projetado) | Cliente | Programa de fidelidade | Consentimento (art. 7º, I) |
| Consentimento (finalidade, situação, data e hora) | Cliente | Comprovar o consentimento | Art. 8º, §2º |
| Nome, e-mail, perfil e unidade | Funcionário | Dar acesso ao sistema | Execução de contrato (relação de trabalho) |
| Registros de auditoria (usuário, data e hora, ação) | Cliente e funcionário | Segurança e rastreabilidade | Legítimo interesse (art. 7º, IX) |

**Dados não coletados**: dados pessoais sensíveis, CPF, endereço, data de nascimento e dados de cartão. O pagamento é feito por serviço externo, e o sistema guarda apenas valor, forma, status e o retorno do gateway. As campanhas segmentadas por idade e perfil, que são projetadas, exigiriam novo consentimento e novos dados.

## 2. Consentimento

- É gravado no cadastro, com finalidade (fidelidade), situação e data e hora.
- É opcional: sem consentimento a compra funciona normalmente, mas não haveria pontos (programa projetado, RN18).
- A revogação a qualquer momento (RF06, projetada) valeria imediatamente.

## 3. Direitos do titular

| Direito | Como o sistema atende | Nível |
|---|---|---|
| Acesso e correção dos dados | Consulta e atualização do próprio perfil (RF05) | Projetado |
| Revogação do consentimento | RF06 | Projetado |
| Anonimização ou eliminação | RF07 | Projetado |

## 4. Controles técnicos

| Controle | Requisito |
|---|---|
| Hash de senha, sem devolver a senha nas respostas | RNF01 |
| Autenticação por token com expiração | RNF02 |
| Autorização por perfil, com equipe restrita à sua unidade | RNF03 |
| Minimização e respostas sem dados pessoais desnecessários | RNF04 |
| Auditoria das ações sensíveis (o registro de acesso a dados pessoais de outros usuários, RF39, é projetado) | RN19 |
| Registro, no log da aplicação, da consulta feita pela equipe ao pedido de um cliente identificado (só ids e perfil). A gravação desse acesso no banco (RF39) é projetada | RNF04 |

## 5. Retenção e anonimização

- **Conta ativa:** os dados ficam enquanto a conta existir.
- **Pedido de exclusão:** nome e e-mail são trocados por valores genéricos, e pontos e consentimentos são removidos. Os pedidos permanecem, sem vínculo com a pessoa, para o registro financeiro.
- **Auditoria:** guardada por 12 meses, apenas com o identificador do usuário. Defini a exclusão automática após esse prazo como projetada: hoje nenhum registro é apagado.
