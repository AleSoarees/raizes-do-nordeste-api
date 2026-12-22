package br.com.raizesdonordeste.service;

import java.time.Instant;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import br.com.raizesdonordeste.controller.dto.LoginRequest;
import br.com.raizesdonordeste.controller.dto.LoginResponse;
import br.com.raizesdonordeste.exception.CredenciaisInvalidasException;
import br.com.raizesdonordeste.model.Usuario;
import br.com.raizesdonordeste.repository.UsuarioRepository;

@Service
public class AuthService {

    private static final long VALIDADE_SEGUNDOS = 3600;

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarios.findByEmail(request.email())
                .filter(u -> passwordEncoder.matches(request.senha(), u.getSenhaHash()))
                .orElseThrow(CredenciaisInvalidasException::new);

        Instant agora = Instant.now();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .subject(usuario.getId().toString())
                .claim("perfil", usuario.getPerfil().name())
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(VALIDADE_SEGUNDOS));
        if (usuario.getUnidadeId() != null) {
            claims.claim("unidadeId", usuario.getUnidadeId());
        }

        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(cabecalho, claims.build())).getTokenValue();

        return new LoginResponse(token, "Bearer", VALIDADE_SEGUNDOS,
                new LoginResponse.Usuario(usuario.getId(), usuario.getNome(), usuario.getPerfil().name()));
    }
}