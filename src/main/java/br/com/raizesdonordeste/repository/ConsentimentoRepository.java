package br.com.raizesdonordeste.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.raizesdonordeste.model.Consentimento;

public interface ConsentimentoRepository extends JpaRepository<Consentimento, Long> {
}