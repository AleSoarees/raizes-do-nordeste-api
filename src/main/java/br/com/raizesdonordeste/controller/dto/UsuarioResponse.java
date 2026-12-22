package br.com.raizesdonordeste.controller.dto;

import java.util.List;

public record UsuarioResponse(Long id, String nome, String email, String perfil,
        List<ConsentimentoResponse> consentimentos) {
}