package br.com.raizesdonordeste.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "pagamento")
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pedido_id", nullable = false)
    private Long pedidoId;

    @Column(name = "chave_idempotencia", nullable = false, length = 100)
    private String chaveIdempotencia;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false, length = 30)
    private String forma;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusPagamento status;

    @Column(name = "resposta_gateway", columnDefinition = "text")
    private String respostaGateway;

    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected Pagamento() {
    }

    /** O pagamento nasce PENDENTE e só muda quando o gateway responde. */
    public Pagamento(Long pedidoId, String chaveIdempotencia, BigDecimal valor, String forma) {
        this.pedidoId = pedidoId;
        this.chaveIdempotencia = chaveIdempotencia;
        this.valor = valor;
        this.forma = forma;
        this.status = StatusPagamento.PENDENTE;
        this.criadoEm = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public void aprovar() {
        this.status = StatusPagamento.APROVADO;
        this.respostaGateway = StatusPagamento.APROVADO.name();
    }

    public void recusar() {
        this.status = StatusPagamento.RECUSADO;
        this.respostaGateway = StatusPagamento.RECUSADO.name();
    }

    /** Estorno simulado (RN22). A resposta original do gateway é mantida. */
    public void estornar() {
        this.status = StatusPagamento.ESTORNADO;
    }

    public Long getId() {
        return id;
    }

    public Long getPedidoId() {
        return pedidoId;
    }

    public String getChaveIdempotencia() {
        return chaveIdempotencia;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getForma() {
        return forma;
    }

    public StatusPagamento getStatus() {
        return status;
    }

    public String getRespostaGateway() {
        return respostaGateway;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}