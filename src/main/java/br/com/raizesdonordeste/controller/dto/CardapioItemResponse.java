package br.com.raizesdonordeste.controller.dto;

import java.math.BigDecimal;

import br.com.raizesdonordeste.model.ProdutoUnidade;

public record CardapioItemResponse(Long produtoId, String nome, BigDecimal preco) {

    public static CardapioItemResponse de(ProdutoUnidade item) {
        return new CardapioItemResponse(item.getProduto().getId(), item.getProduto().getNome(),
                item.getPreco());
    }
}