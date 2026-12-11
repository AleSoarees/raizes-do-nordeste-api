# Requisitos Não Funcionais (RNF)

## 1. Segurança e privacidade

| ID | Requisito |
|---|---|
| RNF01 | Armazenar a senha com hash seguro (BCrypt), sem nunca devolvê-la nas respostas |
| RNF02 | Autenticar por token (JWT) com tempo de expiração |
| RNF03 | Autorizar por perfil em cada endpoint (401 sem token, 403 sem permissão), com equipe e gerente restritos à sua unidade |
| RNF04 | Cumprir o mínimo da LGPD: coletar só o necessário, registrar data e finalidade do consentimento, não expor dados pessoais desnecessários e documentar a política de retenção e anonimização |
| RNF05 | Registrar em log de auditoria as ações sensíveis (quem, quando e o quê), apenas com inclusão de registros |

## 2. Desempenho, disponibilidade e tolerância a falhas

| ID | Requisito |
|---|---|
| RNF06 | Suportar o horário de pico com listagens paginadas e API sem estado; descrever escalabilidade e alta disponibilidade (réplicas, balanceador, cache) como proposta de evolução |
| RNF07 | Tolerar falhas no pagamento com timeout e idempotência, sem derrubar a API nem perder o pedido |
| RNF08 | Criar o pedido e dar baixa no estoque na mesma transação |

## 3. Qualidade, documentação e entrega

| ID | Requisito |
|---|---|
| RNF09 | Organizar o código em camadas no padrão MVC (controller, service, model e repository), com o gateway de pagamento e a configuração em pacotes próprios |
| RNF10 | Padronizar o contrato da API: URLs no plural, IDs no path, status codes coerentes e erro em JSON único (`error`, `message`, `details`, `timestamp`, `path`) |
| RNF11 | Documentar a API com OpenAPI/Swagger, refletindo os endpoints reais |
| RNF12 | Versionar o banco com migrations e carga inicial (seed), consistentes com o DER |
| RNF13 | Permitir execução reproduzível: README passo a passo, `.env.example` (segredos fora do código) e docker-compose para o banco |
| RNF14 | Validar com coleção Postman de no mínimo 10 cenários (6 positivos e 4 negativos); testes automatizados são desejáveis, não obrigatórios |
