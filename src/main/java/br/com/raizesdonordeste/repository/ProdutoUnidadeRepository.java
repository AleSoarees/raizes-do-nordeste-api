package br.com.raizesdonordeste.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.raizesdonordeste.model.ProdutoUnidade;

public interface ProdutoUnidadeRepository extends JpaRepository<ProdutoUnidade, Long> {

    @EntityGraph(attributePaths = "produto")
    Page<ProdutoUnidade> findByUnidadeIdAndAtivoTrueAndProdutoAtivoTrue(Long unidadeId, Pageable pageable);
}