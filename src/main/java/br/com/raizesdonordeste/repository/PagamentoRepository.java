package br.com.raizesdonordeste.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.raizesdonordeste.model.Pagamento;
import br.com.raizesdonordeste.model.StatusPagamento;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    Optional<Pagamento> findByPedidoIdAndChaveIdempotencia(Long pedidoId, String chaveIdempotencia);

    Optional<Pagamento> findByPedidoIdAndStatus(Long pedidoId, StatusPagamento status);
}