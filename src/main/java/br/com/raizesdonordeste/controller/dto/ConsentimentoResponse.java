package br.com.raizesdonordeste.controller.dto;

import java.time.Instant;

public record ConsentimentoResponse(String finalidade, boolean concedido, Instant dataHora) {
}