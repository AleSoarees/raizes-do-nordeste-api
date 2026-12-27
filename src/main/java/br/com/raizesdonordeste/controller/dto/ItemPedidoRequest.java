package br.com.raizesdonordeste.controller.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemPedidoRequest(
        @NotNull(message = "O campo produtoId é obrigatório.") Long produtoId,
        @NotNull(message = "O campo quantidade é obrigatório.")
        @Positive(message = "A quantidade deve ser maior que zero.")
        @Digits(integer = 9, fraction = 0, message = "A quantidade deve ser um número inteiro de até 9 dígitos.")
        BigDecimal quantidade) {
}