package br.com.raizesdonordeste.controller.dto;

import br.com.raizesdonordeste.model.Estoque;

public record EstoqueItemResponse(Long produtoId, String produto, int quantidade) {

    public static EstoqueItemResponse de(Estoque estoque) {
        return new EstoqueItemResponse(estoque.getProduto().getId(), estoque.getProduto().getNome(),
                estoque.getQuantidade());
    }
}