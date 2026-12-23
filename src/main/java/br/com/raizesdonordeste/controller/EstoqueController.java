package br.com.raizesdonordeste.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.raizesdonordeste.controller.dto.EntradaEstoqueRequest;
import br.com.raizesdonordeste.controller.dto.EntradaEstoqueResponse;
import br.com.raizesdonordeste.controller.dto.EstoqueItemResponse;
import br.com.raizesdonordeste.controller.dto.PaginaResponse;
import br.com.raizesdonordeste.service.EstoqueService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/estoque")
public class EstoqueController {

    private final EstoqueService estoqueService;

    public EstoqueController(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @GetMapping
    public PaginaResponse<EstoqueItemResponse> consultar(
            @RequestParam(name = "unidadeId") Long unidadeId,
            @RequestParam(name = "page", required = false) String page,
            @RequestParam(name = "limit", required = false) String limit,
            @AuthenticationPrincipal Jwt jwt) {
        return estoqueService.consultar(unidadeId, unidadeDoToken(jwt), page, limit);
    }

    @PostMapping("/entradas")
    @ResponseStatus(HttpStatus.CREATED)
    public EntradaEstoqueResponse registrarEntrada(
            @Valid @RequestBody EntradaEstoqueRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        Long usuarioId = Long.valueOf(jwt.getSubject());
        return estoqueService.registrarEntrada(request, usuarioId, unidadeDoToken(jwt));
    }

    private Long unidadeDoToken(Jwt jwt) {
        return Long.valueOf(jwt.getClaimAsString("unidadeId"));
    }
}