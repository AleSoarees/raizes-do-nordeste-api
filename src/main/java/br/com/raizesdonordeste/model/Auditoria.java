package br.com.raizesdonordeste.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "auditoria")
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AcaoAuditoria acao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EntidadeAuditoria entidade;

    @Column(name = "entidade_id", nullable = false)
    private Long entidadeId;

    @Column(columnDefinition = "text")
    private String detalhes;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected Auditoria() {
    }

    public Auditoria(Long usuarioId, AcaoAuditoria acao, EntidadeAuditoria entidade,
            Long entidadeId, String detalhes) {
        this.usuarioId = usuarioId;
        this.acao = acao;
        this.entidade = entidade;
        this.entidadeId = entidadeId;
        this.detalhes = detalhes;
        this.criadoEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public AcaoAuditoria getAcao() {
        return acao;
    }

    public EntidadeAuditoria getEntidade() {
        return entidade;
    }

    public Long getEntidadeId() {
        return entidadeId;
    }

    public String getDetalhes() {
        return detalhes;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}