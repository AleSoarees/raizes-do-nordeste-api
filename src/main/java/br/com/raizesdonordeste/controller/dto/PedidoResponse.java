package br.com.raizesdonordeste.controller.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import br.com.raizesdonordeste.model.ItemPedido;
import br.com.raizesdonordeste.model.Pedido;

public record PedidoResponse(Long id, String canalPedido, String status, Long unidadeId, Long clienteId,
        String identificacao, String formaPagamento, BigDecimal total, List<Item> itens, Instant criadoEm) {

    public record Item(Long produtoId, int quantidade, BigDecimal precoUnitario) {

        public static Item de(ItemPedido item) {
            return new Item(item.getProdutoId(), item.getQuantidade(), item.getPrecoUnitario());
        }
    }

    public static PedidoResponse de(Pedido pedido) {
        return new PedidoResponse(pedido.getId(), pedido.getCanalPedido().name(), pedido.getStatus().name(),
                pedido.getUnidadeId(), pedido.getClienteId(), pedido.getIdentificacao(),
                pedido.getFormaPagamento(), pedido.getTotal(),
                pedido.getItens().stream().map(Item::de).toList(), pedido.getCriadoEm());
    }
}