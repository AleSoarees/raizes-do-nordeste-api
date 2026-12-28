package br.com.raizesdonordeste.controller.dto;

import java.math.BigDecimal;
import java.time.Instant;

import br.com.raizesdonordeste.integration.GatewayPagamento;
import br.com.raizesdonordeste.model.Pagamento;
import br.com.raizesdonordeste.model.Pedido;

public record PagamentoResponse(Long id, Long pedidoId, String status, BigDecimal valor, String forma,
        String mensagem, Gateway gateway, PedidoSituacao pedido, Instant criadoEm) {

    public record Gateway(String retorno, String mensagem) {
    }

    public record PedidoSituacao(Long id, String status) {
    }

    public static PagamentoResponse de(Pagamento pagamento, Pedido pedido) {
        String mensagem = switch (pagamento.getStatus()) {
            case APROVADO -> "Pagamento aprovado.";
            case RECUSADO -> "Pagamento recusado pelo gateway.";
            case PENDENTE -> "O gateway não respondeu. O pedido continua aguardando pagamento; "
                    + "solicite o pagamento novamente com outra chave de idempotência.";
            case ESTORNADO -> "Pagamento estornado.";
        };

        Gateway gateway = null;
        if (pagamento.getRespostaGateway() != null) {
            var retorno = GatewayPagamento.Retorno.valueOf(pagamento.getRespostaGateway());
            gateway = new Gateway(retorno.name(), retorno.getMensagem());
        }

        return new PagamentoResponse(pagamento.getId(), pagamento.getPedidoId(), pagamento.getStatus().name(),
                pagamento.getValor(), pagamento.getForma(), mensagem, gateway,
                new PedidoSituacao(pedido.getId(), pedido.getStatus().name()), pagamento.getCriadoEm());
    }
}