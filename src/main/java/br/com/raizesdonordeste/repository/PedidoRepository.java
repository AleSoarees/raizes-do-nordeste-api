package br.com.raizesdonordeste.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;

import br.com.raizesdonordeste.model.Pedido;
import jakarta.persistence.LockModeType;

public interface PedidoRepository extends JpaRepository<Pedido, Long>, JpaSpecificationExecutor<Pedido> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Pedido> findComBloqueioById(Long id);
}