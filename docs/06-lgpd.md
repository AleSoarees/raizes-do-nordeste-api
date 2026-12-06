# LGPD, Privacidade e Segurança

## 1. Dados pessoais coletados

| Dado | Titular | Finalidade |
|---|---|---|
| Nome e e-mail | Cliente | Identificar o cliente, permitir o login e vincular os pedidos |
| Senha | Cliente e funcionário | Autenticar; guardada apenas como hash (BCrypt) |
| Pedidos e pagamentos (valor, forma e status; sem dados de cartão) | Cliente | Prestar o serviço, acompanhar o pedido e manter o registro financeiro |
| Pontos e histórico de fidelidade | Cliente | Programa de fidelidade |
| Consentimento (finalidade, situação, data e hora) | Cliente | Comprovar o consentimento |
| Nome, e-mail, perfil e unidade | Funcionário | Dar acesso ao sistema |
| Registros de auditoria (usuário, data e hora, ação) | Cliente e funcionário | Segurança e rastreabilidade |

**Dados não coletados:** dados pessoais sensíveis, CPF, endereço, data de nascimento e dados de cartão. O pagamento é feito por serviço externo, e o sistema guarda apenas valor, forma, status e o retorno do gateway. As campanhas segmentadas por idade e perfil, que são projetadas, exigiriam novo consentimento e novos dados.

## 2. Consentimento

- É gravado no cadastro, com finalidade (fidelidade), situação e data e hora.
- É opcional: sem consentimento a compra funciona normalmente, mas não há pontos (RN18).
- A revogação a qualquer momento (RF06, projetada) valeria imediatamente.

## 3. Direitos do titular

| Direito | Como o sistema atende | Nível |
|---|---|---|
| Acesso e correção dos dados | Consulta e atualização do próprio perfil (RF05) | Implementado |
| Revogação do consentimento | RF06 | Projetado |
| Anonimização ou eliminação | RF07 | Projetado |

## 4. Controles técnicos

| Controle | Requisito |
|---|---|
| Hash de senha, sem devolver a senha nas respostas | RNF01 |
| Autenticação por token com expiração | RNF02 |
| Autorização por perfil, com equipe restrita à sua unidade | RNF03 |
| Minimização e respostas sem dados pessoais desnecessários | RNF04 |
| Auditoria das ações sensíveis e registro de acesso a dados pessoais | RN19, RF39 |

## 5. Retenção e anonimização

- **Conta ativa:** os dados ficam enquanto a conta existir.
- **Pedido de exclusão:** nome e e-mail são trocados por valores genéricos, e pontos e consentimentos são removidos. Os pedidos permanecem, sem vínculo com a pessoa, para o registro financeiro.
- **Auditoria:** guardada por 12 meses, apenas com o identificador do usuário.
