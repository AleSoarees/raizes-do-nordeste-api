package br.com.raizesdonordeste.controller.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EntradaEstoqueRequest(
        @NotNull(message = "O campo unidadeId é obrigatório.") Long unidadeId,
        @NotNull(message = "O campo produtoId é obrigatório.") Long produtoId,
        @NotNull(message = "O campo quantidade é obrigatório.")
        @Positive(message = "A quantidade deve ser maior que zero.") Integer quantidade) {
}