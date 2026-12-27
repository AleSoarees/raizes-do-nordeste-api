package br.com.raizesdonordeste.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.raizesdonordeste.controller.dto.PaginaResponse;
import br.com.raizesdonordeste.controller.dto.PedidoDetalheResponse;
import br.com.raizesdonordeste.controller.dto.PedidoRequest;
import br.com.raizesdonordeste.controller.dto.PedidoResponse;
import br.com.raizesdonordeste.controller.dto.PedidoResumoResponse;
import br.com.raizesdonordeste.controller.dto.StatusPedidoRequest;
import br.com.raizesdonordeste.controller.dto.StatusPedidoResponse;
import br.com.raizesdonordeste.model.Perfil;
import br.com.raizesdonordeste.service.PedidoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse criar(@Valid @RequestBody PedidoRequest request, @AuthenticationPrincipal Jwt jwt) {
        return pedidoService.criar(request, usuarioDoToken(jwt), perfilDoToken(jwt), unidadeDoToken(jwt));
    }

    @GetMapping
    public PaginaResponse<PedidoResumoResponse> listar(
            @RequestParam(name = "canalPedido", required = false) String canalPedido,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "unidadeId", required = false) Long unidadeId,
            @RequestParam(name = "page", required = false) String page,
            @RequestParam(name = "limit", required = false) String limit,
            @AuthenticationPrincipal Jwt jwt) {
        return pedidoService.listar(canalPedido, status, unidadeId, page, limit,
                usuarioDoToken(jwt), perfilDoToken(jwt), unidadeDoToken(jwt));
    }

    @GetMapping("/{id}")
    public PedidoDetalheResponse consultar(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        return pedidoService.consultar(id, usuarioDoToken(jwt), perfilDoToken(jwt), unidadeDoToken(jwt));
    }

    @PatchMapping("/{id}/status")
    public StatusPedidoResponse alterarStatus(@PathVariable("id") Long id,
            @Valid @RequestBody StatusPedidoRequest request, @AuthenticationPrincipal Jwt jwt) {
        return pedidoService.alterarStatus(id, request, usuarioDoToken(jwt), perfilDoToken(jwt),
                unidadeDoToken(jwt));
    }

    private Long usuarioDoToken(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }

    private Perfil perfilDoToken(Jwt jwt) {
        return Perfil.valueOf(jwt.getClaimAsString("perfil"));
    }

    private Long unidadeDoToken(Jwt jwt) {
        String unidadeId = jwt.getClaimAsString("unidadeId");
        return unidadeId == null ? null : Long.valueOf(unidadeId);
    }
}