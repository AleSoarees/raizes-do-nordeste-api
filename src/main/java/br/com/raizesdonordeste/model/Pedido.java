package br.com.raizesdonordeste.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import br.com.raizesdonordeste.exception.ConflitoException;
import br.com.raizesdonordeste.exception.DetalheErro;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "canal_pedido", nullable = false, length = 10)
    private CanalPedido canalPedido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private StatusPedido status;

    @Column(name = "unidade_id", nullable = false)
    private Long unidadeId;

    @Column(name = "cliente_id")
    private Long clienteId;

    @Column(length = 60)
    private String identificacao;

    @Column(name = "forma_pagamento", nullable = false, length = 30)
    private String formaPagamento;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "motivo_cancelamento", length = 255)
    private String motivoCancelamento;

    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "pedido_id", nullable = false, updatable = false)
    @OrderBy("id")
    private List<ItemPedido> itens = new ArrayList<>();

    protected Pedido() {
    }

    public Pedido(CanalPedido canalPedido, Long unidadeId, Long clienteId, String identificacao,
            String formaPagamento, List<ItemPedido> itens) {
        this.canalPedido = canalPedido;
        this.unidadeId = unidadeId;
        this.clienteId = clienteId;
        this.identificacao = identificacao;
        this.formaPagamento = formaPagamento;
        this.itens.addAll(itens);
        this.status = StatusPedido.AGUARDANDO_PAGAMENTO;
        this.total = calcularTotal();
        this.criadoEm = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public BigDecimal calcularTotal() {
        return itens.stream()
                .map(ItemPedido::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void alterarStatus(StatusPedido novo) {
        boolean permitida = switch (status) {
            case AGUARDANDO_PAGAMENTO -> novo == StatusPedido.EM_PREPARO || novo == StatusPedido.CANCELADO;
            case EM_PREPARO -> novo == StatusPedido.PRONTO || novo == StatusPedido.CANCELADO;
            case PRONTO -> novo == StatusPedido.ENTREGUE;
            case ENTREGUE, CANCELADO -> false;
        };
        if (!permitida) {
            throw new ConflitoException("TRANSICAO_INVALIDA",
                    "Não é possível mudar o pedido de " + status + " para " + novo + ".",
                    List.of(new DetalheErro("status",
                            "Transição de " + status + " para " + novo + " não permitida.")));
        }
        this.status = novo;
    }

    public void cancelar(String motivo) {
        alterarStatus(StatusPedido.CANCELADO);
        this.motivoCancelamento = motivo;
    }

    public Long getId() {
        return id;
    }

    public CanalPedido getCanalPedido() {
        return canalPedido;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public Long getUnidadeId() {
        return unidadeId;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public String getIdentificacao() {
        return identificacao;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getMotivoCancelamento() {
        return motivoCancelamento;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }
}