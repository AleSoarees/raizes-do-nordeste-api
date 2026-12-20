package br.com.raizesdonordeste.exception;

public record DetalheErro(
        String field,
        String issue
) {
}