package br.com.raizesdonordeste.exception;

import java.util.List;

/** Conflito ou regra de negócio violada (409). O campo "error" é o código do erro, por exemplo ESTOQUE_INSUFICIENTE. */
public class ConflitoException extends RuntimeException {

    private final String error;
    private final List<DetalheErro> detalhes;

    public ConflitoException(String error, String message) {
        this(error, message, List.of());
    }

    public ConflitoException(String error, String message, List<DetalheErro> detalhes) {
        super(message);
        this.error = error;
        this.detalhes = detalhes;
    }

    public String getError() {
        return error;
    }

    public List<DetalheErro> getDetalhes() {
        return detalhes;
    }
}
