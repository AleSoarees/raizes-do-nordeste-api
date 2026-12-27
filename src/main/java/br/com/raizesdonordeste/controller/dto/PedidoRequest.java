package br.com.raizesdonordeste.controller.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PedidoRequest(
        @NotNull(message = "O campo unidadeId é obrigatório.") Long unidadeId,

        @NotBlank(message = "O campo canalPedido é obrigatório.")
        @Pattern(regexp = "APP|TOTEM|BALCAO|PICKUP|WEB",
                message = "Valor inválido. Use APP, TOTEM, BALCAO, PICKUP ou WEB.")
        String canalPedido,

        Long clienteId,

        @Size(max = 60, message = "A identificação deve ter no máximo 60 caracteres.")
        String identificacao,

        @NotEmpty(message = "O pedido precisa de ao menos um item.")
        @SemProdutoRepetido
        List<@NotNull(message = "O item não pode ser nulo.") @Valid ItemPedidoRequest> itens,

        @NotBlank(message = "O campo formaPagamento é obrigatório.")
        @Pattern(regexp = "MOCK", message = "Valor inválido. Use MOCK.")
        String formaPagamento) {
}