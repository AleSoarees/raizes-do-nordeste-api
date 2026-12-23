package br.com.raizesdonordeste.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.raizesdonordeste.model.Auditoria;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {
}