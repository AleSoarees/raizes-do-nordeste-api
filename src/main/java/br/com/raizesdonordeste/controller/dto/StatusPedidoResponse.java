package br.com.raizesdonordeste.controller.dto;

import br.com.raizesdonordeste.model.Pedido;

public record StatusPedidoResponse(Long id, String status, String motivoCancelamento) {

    public static StatusPedidoResponse de(Pedido pedido) {
        return new StatusPedidoResponse(pedido.getId(), pedido.getStatus().name(),
                pedido.getMotivoCancelamento());
    }
}