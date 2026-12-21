package br.com.raizesdonordeste.exception;

import java.util.List;

/** Recurso inexistente (404 NAO_ENCONTRADO). */
public class NaoEncontradoException extends RuntimeException {

    private final List<DetalheErro> detalhes;

    public NaoEncontradoException(String message) {
        this(message, List.of());
    }

    public NaoEncontradoException(String message, List<DetalheErro> detalhes) {
        super(message);
        this.detalhes = detalhes;
    }

    public List<DetalheErro> getDetalhes() {
        return detalhes;
    }
}
