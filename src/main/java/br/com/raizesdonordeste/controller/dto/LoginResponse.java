package br.com.raizesdonordeste.controller.dto;

public record LoginResponse(String accessToken, String tokenType, long expiresIn, Usuario user) {

    public record Usuario(Long id, String nome, String perfil) {
    }
}