package br.com.raizesdonordeste.controller.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import br.com.raizesdonordeste.model.Pedido;

public record PedidoDetalheResponse(Long id, String canalPedido, String status, Long unidadeId, Long clienteId,
        String identificacao, String formaPagamento, BigDecimal total, String motivoCancelamento,
        List<PedidoResponse.Item> itens, Instant criadoEm) {

    public static PedidoDetalheResponse de(Pedido pedido) {
        return new PedidoDetalheResponse(pedido.getId(), pedido.getCanalPedido().name(),
                pedido.getStatus().name(), pedido.getUnidadeId(), pedido.getClienteId(),
                pedido.getIdentificacao(), pedido.getFormaPagamento(), pedido.getTotal(),
                pedido.getMotivoCancelamento(),
                pedido.getItens().stream().map(PedidoResponse.Item::de).toList(), pedido.getCriadoEm());
    }
}