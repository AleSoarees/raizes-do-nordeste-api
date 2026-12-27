package br.com.raizesdonordeste.exception;

import java.util.List;

/** Regra de validação conferida no service (422 VALIDACAO). */
public class ValidacaoException extends RuntimeException {

    private final List<DetalheErro> detalhes;

    public ValidacaoException(String campo, String problema) {
        super("Um ou mais campos possuem valores inválidos.");
        this.detalhes = List.of(new DetalheErro(campo, problema));
    }

    public List<DetalheErro> getDetalhes() {
        return detalhes;
    }
}