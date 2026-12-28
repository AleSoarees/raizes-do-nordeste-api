package br.com.raizesdonordeste.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.raizesdonordeste.controller.dto.PagamentoRequest;
import br.com.raizesdonordeste.controller.dto.PagamentoResponse;
import br.com.raizesdonordeste.model.Perfil;
import br.com.raizesdonordeste.model.StatusPagamento;
import br.com.raizesdonordeste.service.PagamentoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/pagamentos")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @PostMapping
    public ResponseEntity<PagamentoResponse> solicitar(@Valid @RequestBody PagamentoRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        String unidadeId = jwt.getClaimAsString("unidadeId");
        var resultado = pagamentoService.solicitar(request, Long.valueOf(jwt.getSubject()),
                Perfil.valueOf(jwt.getClaimAsString("perfil")),
                unidadeId == null ? null : Long.valueOf(unidadeId));

        HttpStatus status = HttpStatus.CREATED;
        if (resultado.repetido()) {
            status = HttpStatus.OK;
        } else if (StatusPagamento.PENDENTE.name().equals(resultado.pagamento().status())) {
            status = HttpStatus.ACCEPTED;
        }
        return ResponseEntity.status(status).body(resultado.pagamento());
    }
}