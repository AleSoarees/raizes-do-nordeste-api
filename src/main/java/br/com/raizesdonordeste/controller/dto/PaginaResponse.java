package br.com.raizesdonordeste.controller.dto;

import java.util.List;

import org.springframework.data.domain.Page;

public record PaginaResponse<T>(int page, int limit, long totalItens, int totalPaginas, List<T> dados) {

    public static <T> PaginaResponse<T> de(Page<T> pagina) {
        return new PaginaResponse<>(pagina.getNumber() + 1, pagina.getSize(),
                pagina.getTotalElements(), pagina.getTotalPages(), pagina.getContent());
    }
}