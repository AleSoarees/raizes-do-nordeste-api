package br.com.raizesdonordeste.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StatusPedidoRequest(
        @NotBlank(message = "O campo status é obrigatório.")
        @Pattern(regexp = "AGUARDANDO_PAGAMENTO|EM_PREPARO|PRONTO|ENTREGUE|CANCELADO",
                message = "Valor inválido para o status.")
        String status,

        @Size(max = 255, message = "O motivo deve ter no máximo 255 caracteres.")
        String motivo) {
}