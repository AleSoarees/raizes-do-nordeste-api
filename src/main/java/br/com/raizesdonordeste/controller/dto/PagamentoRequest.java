package br.com.raizesdonordeste.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record PagamentoRequest(
        @NotNull(message = "O campo pedidoId é obrigatório.")
        Long pedidoId,

        @NotBlank(message = "O campo chaveIdempotencia é obrigatório.")
        @Pattern(regexp = "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}",
                message = "A chaveIdempotencia deve ser um UUID.")
        String chaveIdempotencia,

        @Pattern(regexp = "APROVADO|RECUSADO|FALHA",
                message = "Valor inválido. Use APROVADO, RECUSADO ou FALHA.")
        String simulacao) {
}