package br.com.raizesdonordeste.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.raizesdonordeste.controller.dto.CadastroUsuarioRequest;
import br.com.raizesdonordeste.controller.dto.ConsentimentoResponse;
import br.com.raizesdonordeste.controller.dto.UsuarioResponse;
import br.com.raizesdonordeste.exception.ConflitoException;
import br.com.raizesdonordeste.model.Consentimento;
import br.com.raizesdonordeste.model.Perfil;
import br.com.raizesdonordeste.model.Usuario;
import br.com.raizesdonordeste.repository.ConsentimentoRepository;
import br.com.raizesdonordeste.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final ConsentimentoRepository consentimentos;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarios, ConsentimentoRepository consentimentos,
            PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.consentimentos = consentimentos;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponse cadastrar(CadastroUsuarioRequest request) {
        if (usuarios.findByEmail(request.email()).isPresent()) {
            throw new ConflitoException("EMAIL_JA_CADASTRADO", "Já existe usuário com esse e-mail.");
        }

        Usuario usuario = usuarios.save(new Usuario(request.nome(), request.email(),
                passwordEncoder.encode(request.senha()), Perfil.CLIENTE, null));

        Consentimento consentimento = consentimentos.save(new Consentimento(usuario, "FIDELIDADE",
                Boolean.TRUE.equals(request.consentimentoFidelidade()),
                Instant.now().truncatedTo(ChronoUnit.SECONDS)));

        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getPerfil().name(),
                List.of(new ConsentimentoResponse(consentimento.getFinalidade(),
                        consentimento.isConcedido(), consentimento.getDataHora())));
    }
}