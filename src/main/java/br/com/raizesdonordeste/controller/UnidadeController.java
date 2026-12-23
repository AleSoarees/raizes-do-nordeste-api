package br.com.raizesdonordeste.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.raizesdonordeste.controller.dto.CardapioItemResponse;
import br.com.raizesdonordeste.controller.dto.PaginaResponse;
import br.com.raizesdonordeste.controller.dto.UnidadeResponse;
import br.com.raizesdonordeste.service.UnidadeService;

@RestController
@RequestMapping("/unidades")
public class UnidadeController {

    private final UnidadeService unidadeService;

    public UnidadeController(UnidadeService unidadeService) {
        this.unidadeService = unidadeService;
    }

    @GetMapping
    public PaginaResponse<UnidadeResponse> listar(
            @RequestParam(name = "page", required = false) String page,
            @RequestParam(name = "limit", required = false) String limit) {
        return unidadeService.listar(page, limit);
    }

    @GetMapping("/{id}/cardapio")
    public PaginaResponse<CardapioItemResponse> cardapio(
            @PathVariable("id") Long id,
            @RequestParam(name = "page", required = false) String page,
            @RequestParam(name = "limit", required = false) String limit) {
        return unidadeService.cardapio(id, page, limit);
    }
}