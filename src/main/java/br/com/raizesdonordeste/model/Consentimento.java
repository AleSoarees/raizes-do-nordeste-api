package br.com.raizesdonordeste.model;

import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "consentimento")
public class Consentimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 30)
    private String finalidade;

    @Column(nullable = false)
    private boolean concedido;

    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    @Column(name = "data_hora", nullable = false)
    private Instant dataHora;

    protected Consentimento() {
    }

    public Consentimento(Usuario usuario, String finalidade, boolean concedido, Instant dataHora) {
        this.usuario = usuario;
        this.finalidade = finalidade;
        this.concedido = concedido;
        this.dataHora = dataHora;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getFinalidade() {
        return finalidade;
    }

    public boolean isConcedido() {
        return concedido;
    }

    public Instant getDataHora() {
        return dataHora;
    }
}