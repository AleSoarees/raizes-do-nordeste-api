package br.com.raizesdonordeste.exception;

import java.time.Instant;
import java.util.List;

public record ErroResponse(
        String error,
        String message,
        List<DetalheErro> details,
        Instant timestamp,
        String path
) {
}