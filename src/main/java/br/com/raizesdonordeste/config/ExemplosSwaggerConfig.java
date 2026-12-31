package br.com.raizesdonordeste.config;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem.HttpMethod;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import tools.jackson.databind.json.JsonMapper;

/**
 * Exemplos e códigos de status do Swagger, conforme o contrato em docs/08-endpoints.md.
 * Deixei tudo aqui para não misturar documentação com o código dos controllers.
 */
@Configuration
public class ExemplosSwaggerConfig {

    private static final String JSON = "application/json";
    private static final String CAMPOS_INVALIDOS = "Um ou mais campos possuem valores inválidos.";

    private final JsonMapper leitor = JsonMapper.builder().build();

    @Bean
    OpenApiCustomizer exemplosDaApi() {
        return api -> {
            autenticacaoEUsuarios(api);
            unidades(api);
            pedidos(api);
            pagamentos(api);
            estoque(api);
        };
    }

    private void autenticacaoEUsuarios(OpenAPI api) {
        new Doc(api, "/auth/login", HttpMethod.POST, "Fazer login e receber o token")
                .publico()
                .requisicao("Cliente", """
                        {"email":"cliente@raizes.com","senha":"Senha@123"}""")
                .sucesso("200", "Login realizado", "Token", """
                        {"accessToken":"eyJhbGciOiJIUzI1NiJ9...","tokenType":"Bearer","expiresIn":3600,
                         "user":{"id":2,"nome":"Maria Souza","perfil":"CLIENTE"}}""")
                .corpoInvalido()
                .erro("401", "CREDENCIAIS_INVALIDAS", "E-mail ou senha inválidos.")
                .erro("422", "VALIDACAO", CAMPOS_INVALIDOS, "senha", "A senha é obrigatória.");

        new Doc(api, "/usuarios", HttpMethod.POST, "Cadastrar cliente com consentimento LGPD")
                .publico()
                .requisicao("Novo cliente", """
                        {"nome":"Maria Souza","email":"maria@exemplo.com","senha":"Senha@123",
                         "consentimentoFidelidade":true}""")
                .sucesso("201", "Cliente cadastrado", "Cliente", """
                        {"id":10,"nome":"Maria Souza","email":"maria@exemplo.com","perfil":"CLIENTE",
                         "consentimentos":[{"finalidade":"FIDELIDADE","concedido":true,
                         "dataHora":"2026-12-11T12:00:00Z"}]}""")
                .corpoInvalido()
                .erro("409", "EMAIL_JA_CADASTRADO", "Já existe usuário com esse e-mail.")
                .erro("422", "VALIDACAO", CAMPOS_INVALIDOS, "email", "E-mail em formato inválido.");
    }

    private void unidades(OpenAPI api) {
        new Doc(api, "/unidades", HttpMethod.GET, "Listar as unidades da rede")
                .paginacao()
                .sucesso("200", "Unidades", "Lista", """
                        {"page":1,"limit":10,"totalItens":2,"totalPaginas":1,"dados":[
                         {"id":1,"nome":"Raízes do Nordeste - Recife","regiao":"Nordeste","tipoCozinha":"COMPLETA"},
                         {"id":2,"nome":"Raízes do Nordeste - Fortaleza","regiao":"Nordeste","tipoCozinha":"REDUZIDA"}]}""")
                .naoAutenticado();

        new Doc(api, "/unidades/{id}/cardapio", HttpMethod.GET, "Consultar o cardápio de uma unidade")
                .paginacao()
                .sucesso("200", "Cardápio", "Recife", """
                        {"page":1,"limit":10,"totalItens":2,"totalPaginas":1,"dados":[
                         {"produtoId":1,"nome":"Tapioca de queijo","preco":13.00},
                         {"produtoId":4,"nome":"Suco de caju","preco":9.00}]}""")
                .naoAutenticado()
                .erro("404", "NAO_ENCONTRADO", "Unidade não encontrada.");
    }

    private void pedidos(OpenAPI api) {
        String itens = """
                "itens":[{"produtoId":1,"quantidade":2,"precoUnitario":13.00},
                         {"produtoId":4,"quantidade":1,"precoUnitario":9.00}]""";

        new Doc(api, "/pedidos", HttpMethod.POST, "Criar pedido (CLIENTE ou ATENDENTE)")
                .requisicao("Cliente pelo aplicativo", """
                        {"unidadeId":1,"canalPedido":"APP","formaPagamento":"MOCK",
                         "itens":[{"produtoId":1,"quantidade":2},{"produtoId":4,"quantidade":1}]}""")
                .requisicao("Totem sem cliente identificado", """
                        {"unidadeId":1,"canalPedido":"TOTEM","identificacao":"Senha 42","formaPagamento":"MOCK",
                         "itens":[{"produtoId":2,"quantidade":1}]}""")
                .sucesso("201", "Pedido criado", "Pedido", """
                        {"id":9001,"canalPedido":"APP","status":"AGUARDANDO_PAGAMENTO","unidadeId":1,
                         "clienteId":2,"identificacao":null,"formaPagamento":"MOCK","total":35.00,
                         """ + itens + """
                        ,"criadoEm":"2026-12-11T12:00:00Z"}""")
                .corpoInvalido()
                .naoAutenticado()
                .proibido("O perfil informado não pode executar esta operação.")
                .erro("404", "NAO_ENCONTRADO", "Produto não encontrado.")
                .erro("409", "ESTOQUE_INSUFICIENTE", "Não há quantidade suficiente para um ou mais itens.",
                        "itens[0].quantidade", "Disponível: 1")
                .erro("409", "PRODUTO_FORA_DO_CARDAPIO", "O produto não está no cardápio da unidade.")
                .erro("422", "VALIDACAO", CAMPOS_INVALIDOS, "canalPedido",
                        "Valor inválido. Use APP, TOTEM, BALCAO, PICKUP ou WEB.");

        new Doc(api, "/pedidos", HttpMethod.GET, "Listar pedidos com filtros, em ordem de chegada")
                .paginacao()
                .parametro("canalPedido", "APP, TOTEM, BALCAO, PICKUP ou WEB")
                .parametro("status", "AGUARDANDO_PAGAMENTO, EM_PREPARO, PRONTO, ENTREGUE ou CANCELADO")
                .parametro("unidadeId", "Filtro usado pelo ADMIN")
                .sucesso("200", "Pedidos visíveis ao perfil", "Lista", """
                        {"page":1,"limit":10,"totalItens":1,"totalPaginas":1,"dados":[
                         {"id":9001,"canalPedido":"APP","status":"EM_PREPARO","unidadeId":1,
                          "identificacao":null,"total":35.00,"criadoEm":"2026-12-11T12:00:00Z"}]}""")
                .naoAutenticado()
                .proibido("Você só pode listar os pedidos da sua unidade.")
                .erro("422", "VALIDACAO", CAMPOS_INVALIDOS, "canalPedido", "Valor inválido.");

        new Doc(api, "/pedidos/{id}", HttpMethod.GET, "Consultar um pedido")
                .sucesso("200", "Pedido", "Pedido", """
                        {"id":9001,"canalPedido":"APP","status":"EM_PREPARO","unidadeId":1,"clienteId":2,
                         "identificacao":null,"formaPagamento":"MOCK","total":35.00,"motivoCancelamento":null,
                         """ + itens + """
                        ,"criadoEm":"2026-12-11T12:00:00Z"}""")
                .naoAutenticado()
                .proibido("Você não tem acesso a este pedido.")
                .erro("404", "NAO_ENCONTRADO", "Pedido não encontrado.", "id", "Nenhum pedido com o id 9999.");

        new Doc(api, "/pedidos/{id}/status", HttpMethod.PATCH, "Mudar o status ou cancelar o pedido")
                .requisicao("Marcar como pronto (COZINHA)", """
                        {"status":"PRONTO"}""")
                .requisicao("Marcar como entregue (ATENDENTE)", """
                        {"status":"ENTREGUE"}""")
                .requisicao("Cancelar", """
                        {"status":"CANCELADO","motivo":"Cliente desistiu do pedido"}""")
                .sucesso("200", "Status atualizado", "Cancelado", """
                        {"id":9001,"status":"CANCELADO","motivoCancelamento":"Cliente desistiu do pedido"}""")
                .corpoInvalido()
                .naoAutenticado()
                .proibido("O perfil informado não pode fazer esta mudança de status.")
                .erro("404", "NAO_ENCONTRADO", "Pedido não encontrado.")
                .erro("409", "TRANSICAO_INVALIDA", "Não é possível mudar o pedido de ENTREGUE para PRONTO.")
                .erro("422", "VALIDACAO", "O motivo é obrigatório no cancelamento.", "motivo",
                        "O motivo é obrigatório no cancelamento.");
    }

    private void pagamentos(OpenAPI api) {
        new Doc(api, "/pagamentos", HttpMethod.POST, "Solicitar pagamento ao gateway (mock)")
                .requisicao("Aprovado (padrão)", """
                        {"pedidoId":9001,"chaveIdempotencia":"2f6c1f5e-0d7e-4b8e-9d3a-1a2b3c4d5e6f"}""")
                .requisicao("Simular recusa", """
                        {"pedidoId":9001,"chaveIdempotencia":"7b1d9a40-3c52-4f0e-8a6b-5d4c3b2a1f00",
                         "simulacao":"RECUSADO"}""")
                .requisicao("Simular falha do gateway", """
                        {"pedidoId":9001,"chaveIdempotencia":"c3a8e2b1-6f4d-4a9c-b7e5-0d1f2a3b4c5d",
                         "simulacao":"FALHA"}""")
                .sucesso("200", "Chave repetida: devolve o resultado anterior", "Repetição",
                        pagamento("APROVADO", "Pagamento aprovado.", gateway("APROVADO", "aprovado"), "EM_PREPARO"))
                .sucesso("201", "Pagamento registrado, aprovado ou recusado", "Aprovado",
                        pagamento("APROVADO", "Pagamento aprovado.", gateway("APROVADO", "aprovado"), "EM_PREPARO"),
                        "Recusado",
                        pagamento("RECUSADO", "Pagamento recusado pelo gateway.",
                                gateway("RECUSADO", "recusado"), "CANCELADO"))
                .sucesso("202", "Gateway não respondeu: pagamento pendente", "Falha",
                        pagamento("PENDENTE", "O gateway não respondeu. O pedido continua aguardando pagamento; "
                                + "solicite o pagamento novamente com outra chave de idempotência.",
                                "null", "AGUARDANDO_PAGAMENTO"))
                .corpoInvalido()
                .naoAutenticado()
                .proibido("Você não tem acesso a este pedido.")
                .erro("404", "NAO_ENCONTRADO", "Pedido não encontrado.")
                .erro("409", "PEDIDO_NAO_AGUARDA_PAGAMENTO", "O pedido não está aguardando pagamento.")
                .erro("422", "VALIDACAO", CAMPOS_INVALIDOS, "chaveIdempotencia",
                        "A chaveIdempotencia deve ser um UUID.");
    }

    private void estoque(OpenAPI api) {
        new Doc(api, "/estoque", HttpMethod.GET, "Consultar o estoque da própria unidade (GERENTE)")
                .paginacao()
                .sucesso("200", "Saldo por produto", "Saldo", """
                        {"page":1,"limit":10,"totalItens":2,"totalPaginas":1,"dados":[
                         {"produtoId":1,"produto":"Tapioca de queijo","quantidade":40},
                         {"produtoId":4,"produto":"Suco de caju","quantidade":25}]}""")
                .naoAutenticado()
                .proibido("Você só pode acessar o estoque da sua unidade.")
                .erro("404", "NAO_ENCONTRADO", "Unidade não encontrada.")
                .erro("422", "VALIDACAO", CAMPOS_INVALIDOS, "unidadeId", "Parâmetro obrigatório ausente.");

        new Doc(api, "/estoque/entradas", HttpMethod.POST, "Registrar entrada de estoque (GERENTE)")
                .requisicao("Entrada", """
                        {"unidadeId":1,"produtoId":1,"quantidade":50}""")
                .sucesso("201", "Entrada registrada", "Saldo", """
                        {"unidadeId":1,"produtoId":1,"saldo":90}""")
                .corpoInvalido()
                .naoAutenticado()
                .proibido("Você só pode acessar o estoque da sua unidade.")
                .erro("404", "NAO_ENCONTRADO", "Produto não encontrado.")
                .erro("422", "VALIDACAO", CAMPOS_INVALIDOS, "quantidade", "A quantidade deve ser maior que zero.");
    }

    private String gateway(String retorno, String verbo) {
        return "{\"retorno\":\"" + retorno + "\",\"mensagem\":\"Pagamento " + verbo + " pelo gateway (mock).\"}";
    }

    private String pagamento(String status, String mensagem, String gateway, String statusDoPedido) {
        return """
                {"id":501,"pedidoId":9001,"status":"%s","valor":35.00,"forma":"MOCK","mensagem":"%s",
                 "gateway":%s,"pedido":{"id":9001,"status":"%s"},"criadoEm":"2026-12-11T12:01:00Z"}"""
                .formatted(status, mensagem, gateway, statusDoPedido);
    }

    /** Monta a documentação de um endpoint, mantendo o schema gerado pelo springdoc. */
    private class Doc {

        private final String rota;
        private final Operation operacao;
        private final Schema<?> schema;
        private final ApiResponses respostas = new ApiResponses();

        Doc(OpenAPI api, String rota, HttpMethod metodo, String resumo) {
            this.rota = rota;
            this.operacao = api.getPaths().get(rota).readOperationsMap().get(metodo);
            this.schema = schemaDeSucesso(operacao);
            operacao.setSummary(resumo);
            operacao.setResponses(respostas);
        }

        private Schema<?> schemaDeSucesso(Operation origem) {
            for (var resposta : origem.getResponses().entrySet()) {
                Content conteudo = resposta.getValue().getContent();
                if (resposta.getKey().startsWith("2") && conteudo != null && !conteudo.isEmpty()) {
                    return conteudo.values().iterator().next().getSchema();
                }
            }
            return null;
        }

        Doc publico() {
            operacao.setSecurity(new ArrayList<>());
            return this;
        }

        Doc requisicao(String nome, String json) {
            MediaType tipo = operacao.getRequestBody().getContent().values().iterator().next();
            tipo.addExamples(nome, exemplo(leitor.readValue(json, Object.class)));
            return this;
        }

        Doc parametro(String nome, String descricao) {
            if (operacao.getParameters() != null) {
                operacao.getParameters().stream()
                        .filter(parametro -> parametro.getName().equals(nome))
                        .forEach(parametro -> parametro.setDescription(descricao));
            }
            return this;
        }

        Doc paginacao() {
            return parametro("page", "Página, começa em 1 (padrão 1)")
                    .parametro("limit", "Itens por página (padrão 10, máximo 100)");
        }

        /** Recebe pares de nome e JSON. */
        Doc sucesso(String codigo, String descricao, String... pares) {
            MediaType tipo = new MediaType().schema(schema);
            for (int i = 0; i < pares.length; i += 2) {
                tipo.addExamples(pares[i], exemplo(leitor.readValue(pares[i + 1], Object.class)));
            }
            respostas.addApiResponse(codigo, new ApiResponse().description(descricao)
                    .content(new Content().addMediaType(JSON, tipo)));
            return this;
        }

        Doc erro(String codigo, String nome, String mensagem) {
            return erro(codigo, nome, mensagem, List.of());
        }

        Doc erro(String codigo, String nome, String mensagem, String campo, String problema) {
            return erro(codigo, nome, mensagem, List.of(Map.of("field", campo, "issue", problema)));
        }

        private Doc erro(String codigo, String nome, String mensagem, List<Map<String, String>> detalhes) {
            ApiResponse resposta = respostas.get(codigo);
            if (resposta == null) {
                resposta = new ApiResponse().description(nome)
                        .content(new Content().addMediaType(JSON, new MediaType()));
                respostas.addApiResponse(codigo, resposta);
            } else {
                resposta.setDescription(resposta.getDescription() + " ou " + nome);
            }
            Map<String, Object> corpo = new LinkedHashMap<>();
            corpo.put("error", nome);
            corpo.put("message", mensagem);
            corpo.put("details", detalhes);
            corpo.put("timestamp", Instant.parse("2026-12-11T12:00:00Z").toString());
            corpo.put("path", rota);
            resposta.getContent().get(JSON).addExamples(nome, exemplo(corpo));
            return this;
        }

        Doc corpoInvalido() {
            return erro("400", "REQUISICAO_INVALIDA", "O corpo da requisição possui um JSON inválido ou malformado.");
        }

        Doc naoAutenticado() {
            return erro("401", "NAO_AUTENTICADO", "Token ausente, inválido ou expirado.");
        }

        Doc proibido(String mensagem) {
            return erro("403", "ACESSO_NEGADO", mensagem);
        }

        private Example exemplo(Object valor) {
            return new Example().value(valor);
        }
    }
}
