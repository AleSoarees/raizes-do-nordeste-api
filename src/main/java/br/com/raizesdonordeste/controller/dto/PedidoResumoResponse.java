package br.com.raizesdonordeste.controller.dto;

import java.math.BigDecimal;
import java.time.Instant;

import br.com.raizesdonordeste.model.Pedido;

public record PedidoResumoResponse(Long id, String canalPedido, String status, Long unidadeId,
        String identificacao, BigDecimal total, Instant criadoEm) {

    public static PedidoResumoResponse de(Pedido pedido) {
        return new PedidoResumoResponse(pedido.getId(), pedido.getCanalPedido().name(),
                pedido.getStatus().name(), pedido.getUnidadeId(), pedido.getIdentificacao(),
                pedido.getTotal(), pedido.getCriadoEm());
    }
}