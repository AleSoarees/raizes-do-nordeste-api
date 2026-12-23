package br.com.raizesdonordeste.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.raizesdonordeste.controller.dto.CardapioItemResponse;
import br.com.raizesdonordeste.controller.dto.PaginaResponse;
import br.com.raizesdonordeste.controller.dto.UnidadeResponse;
import br.com.raizesdonordeste.exception.NaoEncontradoException;
import br.com.raizesdonordeste.repository.ProdutoUnidadeRepository;
import br.com.raizesdonordeste.repository.UnidadeRepository;

@Service
@Transactional(readOnly = true)
public class UnidadeService {

    private final UnidadeRepository unidadeRepository;
    private final ProdutoUnidadeRepository produtoUnidadeRepository;

    public UnidadeService(UnidadeRepository unidadeRepository,
            ProdutoUnidadeRepository produtoUnidadeRepository) {
        this.unidadeRepository = unidadeRepository;
        this.produtoUnidadeRepository = produtoUnidadeRepository;
    }

    public PaginaResponse<UnidadeResponse> listar(String page, String limit) {
        var pagina = unidadeRepository.findAll(Paginacao.criar(page, limit, "id"));
        return PaginaResponse.de(pagina.map(UnidadeResponse::de));
    }

    public PaginaResponse<CardapioItemResponse> cardapio(Long unidadeId, String page, String limit) {
        if (!unidadeRepository.existsById(unidadeId)) {
            throw new NaoEncontradoException("Unidade não encontrada.");
        }
        var pagina = produtoUnidadeRepository.findByUnidadeIdAndAtivoTrueAndProdutoAtivoTrue(
                unidadeId, Paginacao.criar(page, limit, "produto.id"));
        return PaginaResponse.de(pagina.map(CardapioItemResponse::de));
    }
}