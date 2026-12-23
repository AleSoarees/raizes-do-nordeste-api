package br.com.raizesdonordeste.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.raizesdonordeste.model.Unidade;

public interface UnidadeRepository extends JpaRepository<Unidade, Long> {
}