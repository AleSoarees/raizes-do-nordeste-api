package br.com.raizesdonordeste.controller.dto;

import br.com.raizesdonordeste.model.Unidade;

public record UnidadeResponse(Long id, String nome, String regiao, String tipoCozinha) {

    public static UnidadeResponse de(Unidade unidade) {
        return new UnidadeResponse(unidade.getId(), unidade.getNome(), unidade.getRegiao(),
                unidade.getTipoCozinha().name());
    }
}