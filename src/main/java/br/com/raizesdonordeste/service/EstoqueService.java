package br.com.raizesdonordeste.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.raizesdonordeste.controller.dto.EntradaEstoqueRequest;
import br.com.raizesdonordeste.controller.dto.EntradaEstoqueResponse;
import br.com.raizesdonordeste.controller.dto.EstoqueItemResponse;
import br.com.raizesdonordeste.controller.dto.PaginaResponse;
import br.com.raizesdonordeste.exception.AcessoNegadoException;
import br.com.raizesdonordeste.exception.NaoEncontradoException;
import br.com.raizesdonordeste.model.AcaoAuditoria;
import br.com.raizesdonordeste.model.EntidadeAuditoria;
import br.com.raizesdonordeste.model.Estoque;
import br.com.raizesdonordeste.model.Unidade;
import br.com.raizesdonordeste.repository.EstoqueRepository;
import br.com.raizesdonordeste.repository.ProdutoRepository;
import br.com.raizesdonordeste.repository.UnidadeRepository;

@Service
public class EstoqueService {

    private final EstoqueRepository estoqueRepository;
    private final UnidadeRepository unidadeRepository;
    private final ProdutoRepository produtoRepository;
    private final AuditoriaService auditoriaService;

    public EstoqueService(EstoqueRepository estoqueRepository, UnidadeRepository unidadeRepository,
            ProdutoRepository produtoRepository, AuditoriaService auditoriaService) {
        this.estoqueRepository = estoqueRepository;
        this.unidadeRepository = unidadeRepository;
        this.produtoRepository = produtoRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public PaginaResponse<EstoqueItemResponse> consultar(Long unidadeId, Long unidadeDoGerente,
            String page, String limit) {
        buscarUnidadeDoGerente(unidadeId, unidadeDoGerente);
        var pagina = estoqueRepository.findByUnidadeId(
                unidadeId, Paginacao.criar(page, limit, "produto.id"));
        return PaginaResponse.de(pagina.map(EstoqueItemResponse::de));
    }

    @Transactional
    public EntradaEstoqueResponse registrarEntrada(EntradaEstoqueRequest request, Long usuarioId,
            Long unidadeDoGerente) {
        var unidade = buscarUnidadeDoGerente(request.unidadeId(), unidadeDoGerente);
        var produto = produtoRepository.findById(request.produtoId())
                .orElseThrow(() -> new NaoEncontradoException("Produto não encontrado."));

        var estoque = estoqueRepository
                .findByUnidadeIdAndProdutoId(unidade.getId(), produto.getId())
                .orElseGet(() -> new Estoque(unidade, produto));
        estoque.adicionar(request.quantidade());
        estoqueRepository.save(estoque);

        String detalhes = "produtoId=" + produto.getId() + ", unidadeId=" + unidade.getId()
                + ", quantidade=" + request.quantidade() + ", saldo=" + estoque.getQuantidade();
        auditoriaService.registrar(usuarioId, AcaoAuditoria.ENTRADA_ESTOQUE,
                EntidadeAuditoria.ESTOQUE, estoque.getId(), detalhes);

        return new EntradaEstoqueResponse(unidade.getId(), produto.getId(), estoque.getQuantidade());
    }

    private Unidade buscarUnidadeDoGerente(Long unidadeId, Long unidadeDoGerente) {
        var unidade = unidadeRepository.findById(unidadeId)
                .orElseThrow(() -> new NaoEncontradoException("Unidade não encontrada."));
        if (!unidade.getId().equals(unidadeDoGerente)) {
            throw new AcessoNegadoException("Você só pode acessar o estoque da sua unidade.");
        }
        return unidade;
    }
}