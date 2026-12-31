package br.com.raizesdonordeste.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.raizesdonordeste.controller.dto.ItemPedidoRequest;
import br.com.raizesdonordeste.controller.dto.PaginaResponse;
import br.com.raizesdonordeste.controller.dto.PedidoDetalheResponse;
import br.com.raizesdonordeste.controller.dto.PedidoRequest;
import br.com.raizesdonordeste.controller.dto.PedidoResponse;
import br.com.raizesdonordeste.controller.dto.PedidoResumoResponse;
import br.com.raizesdonordeste.controller.dto.StatusPedidoRequest;
import br.com.raizesdonordeste.controller.dto.StatusPedidoResponse;
import br.com.raizesdonordeste.exception.AcessoNegadoException;
import br.com.raizesdonordeste.exception.ConflitoException;
import br.com.raizesdonordeste.exception.DetalheErro;
import br.com.raizesdonordeste.exception.NaoEncontradoException;
import br.com.raizesdonordeste.exception.ValidacaoException;
import br.com.raizesdonordeste.model.AcaoAuditoria;
import br.com.raizesdonordeste.model.CanalPedido;
import br.com.raizesdonordeste.model.EntidadeAuditoria;
import br.com.raizesdonordeste.model.Estoque;
import br.com.raizesdonordeste.model.ItemPedido;
import br.com.raizesdonordeste.model.Pedido;
import br.com.raizesdonordeste.model.Perfil;
import br.com.raizesdonordeste.model.Produto;
import br.com.raizesdonordeste.model.StatusPedido;
import br.com.raizesdonordeste.model.Pagamento;
import br.com.raizesdonordeste.model.StatusPagamento;
import br.com.raizesdonordeste.repository.PagamentoRepository;
import br.com.raizesdonordeste.repository.EstoqueRepository;
import br.com.raizesdonordeste.repository.PedidoRepository;
import br.com.raizesdonordeste.repository.ProdutoRepository;
import br.com.raizesdonordeste.repository.ProdutoUnidadeRepository;
import br.com.raizesdonordeste.repository.UnidadeRepository;
import br.com.raizesdonordeste.repository.UsuarioRepository;
import jakarta.persistence.criteria.Predicate;

@Service
public class PedidoService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PedidoService.class);

    private final PedidoRepository pedidoRepository;
    private final UnidadeRepository unidadeRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProdutoRepository produtoRepository;
    private final ProdutoUnidadeRepository produtoUnidadeRepository;
    private final EstoqueRepository estoqueRepository;
    private final AuditoriaService auditoriaService;
    private final PagamentoRepository pagamentoRepository;

    public PedidoService(PedidoRepository pedidoRepository, UnidadeRepository unidadeRepository,
            UsuarioRepository usuarioRepository, ProdutoRepository produtoRepository,
            ProdutoUnidadeRepository produtoUnidadeRepository, EstoqueRepository estoqueRepository,
            AuditoriaService auditoriaService, PagamentoRepository pagamentoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.unidadeRepository = unidadeRepository;
        this.usuarioRepository = usuarioRepository;
        this.produtoRepository = produtoRepository;
        this.produtoUnidadeRepository = produtoUnidadeRepository;
        this.estoqueRepository = estoqueRepository;
        this.auditoriaService = auditoriaService;
        this.pagamentoRepository = pagamentoRepository;
    }

    @Transactional
    public PedidoResponse criar(PedidoRequest request, Long usuarioId, Perfil perfil, Long unidadeDoUsuario) {
        Long unidadeId = request.unidadeId();
        if (!unidadeRepository.existsById(unidadeId)) {
            throw new NaoEncontradoException("Unidade não encontrada.");
        }
        if (perfil == Perfil.ATENDENTE && !unidadeId.equals(unidadeDoUsuario)) {
            throw new AcessoNegadoException("Você só pode criar pedidos na sua unidade.");
        }

        CanalPedido canal = CanalPedido.valueOf(request.canalPedido());
        Long clienteId = definirCliente(request.clienteId(), usuarioId, perfil);
        if (clienteId == null && (canal == CanalPedido.APP || canal == CanalPedido.WEB)) {
            throw new ValidacaoException("clienteId", "Pedidos pelo APP ou WEB exigem cliente identificado.");
        }

        List<ItemPedido> itens = montarItens(unidadeId, request.itens());
        baixarEstoque(unidadeId, itens);

        Pedido pedido = pedidoRepository.save(new Pedido(canal, unidadeId, clienteId,
                request.identificacao(), request.formaPagamento(), itens));

        String detalhes = "unidadeId=" + unidadeId + ", canalPedido=" + canal + ", total=" + pedido.getTotal();
        auditoriaService.registrar(usuarioId, AcaoAuditoria.CRIACAO_PEDIDO,
                EntidadeAuditoria.PEDIDO, pedido.getId(), detalhes);

        return PedidoResponse.de(pedido);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<PedidoResumoResponse> listar(String canalPedido, String status, Long unidadeId,
            String page, String limit, Long usuarioId, Perfil perfil, Long unidadeDoUsuario) {
        CanalPedido canal = lerFiltro(CanalPedido.class, canalPedido, "canalPedido");
        StatusPedido situacao = lerFiltro(StatusPedido.class, status, "status");

        boolean funcionario = perfil != Perfil.CLIENTE && perfil != Perfil.ADMIN;
        if (funcionario && unidadeId != null && !unidadeId.equals(unidadeDoUsuario)) {
            throw new AcessoNegadoException("Você só pode listar os pedidos da sua unidade.");
        }
        Long unidadeFiltrada = funcionario ? unidadeDoUsuario : (perfil == Perfil.ADMIN ? unidadeId : null);

        Specification<Pedido> filtro = (root, query, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            if (perfil == Perfil.CLIENTE) {
                condicoes.add(cb.equal(root.get("clienteId"), usuarioId));
            }
            if (unidadeFiltrada != null) {
                condicoes.add(cb.equal(root.get("unidadeId"), unidadeFiltrada));
            }
            if (canal != null) {
                condicoes.add(cb.equal(root.get("canalPedido"), canal));
            }
            if (situacao != null) {
                condicoes.add(cb.equal(root.get("status"), situacao));
            }
            return cb.and(condicoes.toArray(new Predicate[0]));
        };

        var pagina = pedidoRepository.findAll(filtro, Paginacao.criar(page, limit, "id"));
        return PaginaResponse.de(pagina.map(PedidoResumoResponse::de));
    }

    @Transactional(readOnly = true)
    public PedidoDetalheResponse consultar(Long id, Long usuarioId, Perfil perfil, Long unidadeDoUsuario) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Pedido não encontrado.",
                        List.of(new DetalheErro("id", "Nenhum pedido com o id " + id + "."))));

        boolean permitido = switch (perfil) {
            case ADMIN -> true;
            case CLIENTE -> usuarioId.equals(pedido.getClienteId());
            case ATENDENTE, COZINHA, GERENTE -> pedido.getUnidadeId().equals(unidadeDoUsuario);
        };
        if (!permitido) {
            throw new AcessoNegadoException("Você não tem acesso a este pedido.");
        }
        if (perfil != Perfil.CLIENTE && pedido.getClienteId() != null) {
            log.info("Acesso a dados pessoais: usuarioId={} perfil={} clienteId={} pedidoId={}",
                    usuarioId, perfil, pedido.getClienteId(), pedido.getId());
        }
        return PedidoDetalheResponse.de(pedido);
    }

    @Transactional
    public StatusPedidoResponse alterarStatus(Long id, StatusPedidoRequest request, Long usuarioId,
            Perfil perfil, Long unidadeDoUsuario) {
        Pedido pedido = pedidoRepository.findComBloqueioById(id)
                .orElseThrow(() -> new NaoEncontradoException("Pedido não encontrado.",
                        List.of(new DetalheErro("id", "Nenhum pedido com o id " + id + "."))));

        boolean temAcesso = perfil == Perfil.CLIENTE
                ? usuarioId.equals(pedido.getClienteId())
                : pedido.getUnidadeId().equals(unidadeDoUsuario);
        if (!temAcesso) {
            throw new AcessoNegadoException("Você não tem acesso a este pedido.");
        }

        StatusPedido novo = StatusPedido.valueOf(request.status());
        boolean cancelamento = novo == StatusPedido.CANCELADO;
        if (cancelamento && (request.motivo() == null || request.motivo().isBlank())) {
            throw new ValidacaoException("motivo", "O motivo é obrigatório no cancelamento.");
        }

        // Primeiro a transição (409) e depois o perfil (403). O erro desfaz a transação
        StatusPedido anterior = pedido.getStatus();
        if (cancelamento) {
            pedido.cancelar(request.motivo());
        } else {
            pedido.alterarStatus(novo);
        }

        boolean permitido = switch (novo) {
            case PRONTO -> perfil == Perfil.COZINHA;
            case ENTREGUE -> perfil == Perfil.ATENDENTE;
            case CANCELADO -> perfil == Perfil.ATENDENTE || perfil == Perfil.GERENTE
                    || (perfil == Perfil.CLIENTE && anterior == StatusPedido.AGUARDANDO_PAGAMENTO);
            case AGUARDANDO_PAGAMENTO, EM_PREPARO -> false;
        };
        if (!permitido) {
            throw new AcessoNegadoException("O perfil informado não pode fazer esta mudança de status.");
        }

        if (cancelamento) {
            devolverEstoque(pedido);
            pagamentoRepository.findByPedidoIdAndStatus(pedido.getId(), StatusPagamento.APROVADO)
                    .ifPresent(Pagamento::estornar);
        }

        auditoriaService.registrar(usuarioId,
                cancelamento ? AcaoAuditoria.CANCELAMENTO : AcaoAuditoria.MUDANCA_STATUS,
                EntidadeAuditoria.PEDIDO, pedido.getId(),
                "statusAnterior=" + anterior + ", statusNovo=" + novo);

        return StatusPedidoResponse.de(pedido);
    }

    public void devolverEstoque(Pedido pedido) {
        // Mesma ordem de bloqueio usada na baixa
        pedido.getItens().stream()
                .sorted(Comparator.comparing(ItemPedido::getProdutoId))
                .forEach(item -> estoqueRepository
                        .findByUnidadeIdAndProdutoId(pedido.getUnidadeId(), item.getProdutoId())
                        .orElseThrow(() -> new IllegalStateException("Estoque do item não encontrado."))
                        .adicionar(item.getQuantidade()));
    }

    private <E extends Enum<E>> E lerFiltro(Class<E> tipo, String valor, String campo) {
        if (valor == null) {
            return null;
        }
        try {
            return Enum.valueOf(tipo, valor);
        } catch (IllegalArgumentException e) {
            throw new ValidacaoException(campo, "Valor inválido.");
        }
    }

    private Long definirCliente(Long clienteInformado, Long usuarioId, Perfil perfil) {
        if (perfil == Perfil.CLIENTE) {
            return usuarioId;
        }
        if (clienteInformado != null && usuarioRepository.findById(clienteInformado)
                .filter(usuario -> usuario.getPerfil() == Perfil.CLIENTE)
                .isEmpty()) {
            throw new NaoEncontradoException("Cliente não encontrado.");
        }
        return clienteInformado;
    }

    private List<ItemPedido> montarItens(Long unidadeId, List<ItemPedidoRequest> pedidos) {
        List<Produto> produtos = pedidos.stream()
                .map(item -> produtoRepository.findById(item.produtoId())
                        .orElseThrow(() -> new NaoEncontradoException("Produto não encontrado.",
                                List.of(new DetalheErro("produtoId",
                                        "Nenhum produto com o id " + item.produtoId() + ".")))))
                .toList();

        List<ItemPedido> itens = new ArrayList<>();
        for (int i = 0; i < pedidos.size(); i++) {
            Produto produto = produtos.get(i);
            var cardapio = produtoUnidadeRepository.findByUnidadeIdAndProdutoId(unidadeId, produto.getId())
                    .filter(item -> item.isAtivo() && produto.isAtivo());
            if (cardapio.isEmpty()) {
                throw new ConflitoException("PRODUTO_FORA_DO_CARDAPIO",
                        "O produto não está no cardápio da unidade.",
                        List.of(new DetalheErro("itens[" + i + "].produtoId",
                                "Produto " + produto.getId() + " fora do cardápio.")));
            }
            itens.add(new ItemPedido(produto.getId(), pedidos.get(i).quantidade().intValueExact(),
                    cardapio.get().getPreco()));
        }
        return itens;
    }

    private void baixarEstoque(Long unidadeId, List<ItemPedido> itens) {
        Estoque[] estoques = new Estoque[itens.size()];
        DetalheErro[] faltas = new DetalheErro[itens.size()];

        // Bloqueia sempre na ordem do produtoId, para dois pedidos não travarem um ao outro
        List<Integer> ordem = IntStream.range(0, itens.size()).boxed()
                .sorted(Comparator.comparing((Integer i) -> itens.get(i).getProdutoId()))
                .toList();
        for (int i : ordem) {
            ItemPedido item = itens.get(i);
            estoques[i] = estoqueRepository.findByUnidadeIdAndProdutoId(unidadeId, item.getProdutoId())
                    .orElse(null);
            int disponivel = estoques[i] == null ? 0 : estoques[i].getQuantidade();
            if (item.getQuantidade() > disponivel) {
                faltas[i] = new DetalheErro("itens[" + i + "].quantidade", "Disponível: " + disponivel);
            }
        }

        List<DetalheErro> detalhes = Arrays.stream(faltas).filter(Objects::nonNull).toList();
        if (!detalhes.isEmpty()) {
            throw new ConflitoException("ESTOQUE_INSUFICIENTE",
                    "Não há quantidade suficiente para um ou mais itens.", detalhes);
        }
        for (int i = 0; i < itens.size(); i++) {
            estoques[i].baixar(itens.get(i).getQuantidade());
        }
    }
}