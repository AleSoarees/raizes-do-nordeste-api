package br.com.raizesdonordeste.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.raizesdonordeste.controller.dto.PagamentoRequest;
import br.com.raizesdonordeste.controller.dto.PagamentoResponse;
import br.com.raizesdonordeste.exception.AcessoNegadoException;
import br.com.raizesdonordeste.exception.ConflitoException;
import br.com.raizesdonordeste.exception.DetalheErro;
import br.com.raizesdonordeste.exception.NaoEncontradoException;
import br.com.raizesdonordeste.integration.GatewayPagamento;
import br.com.raizesdonordeste.model.AcaoAuditoria;
import br.com.raizesdonordeste.model.EntidadeAuditoria;
import br.com.raizesdonordeste.model.Pagamento;
import br.com.raizesdonordeste.model.Pedido;
import br.com.raizesdonordeste.model.Perfil;
import br.com.raizesdonordeste.model.StatusPedido;
import br.com.raizesdonordeste.repository.PagamentoRepository;
import br.com.raizesdonordeste.repository.PedidoRepository;

@Service
public class PagamentoService {

    /** repetido indica que a chave já tinha sido usada neste pedido. */
    public record Resultado(PagamentoResponse pagamento, boolean repetido) {
    }

    private final PagamentoRepository pagamentoRepository;
    private final PedidoRepository pedidoRepository;
    private final PedidoService pedidoService;
    private final GatewayPagamento gateway;
    private final AuditoriaService auditoriaService;

    public PagamentoService(PagamentoRepository pagamentoRepository, PedidoRepository pedidoRepository,
            PedidoService pedidoService, GatewayPagamento gateway, AuditoriaService auditoriaService) {
        this.pagamentoRepository = pagamentoRepository;
        this.pedidoRepository = pedidoRepository;
        this.pedidoService = pedidoService;
        this.gateway = gateway;
        this.auditoriaService = auditoriaService;
    }

    @Transactional
    public Resultado solicitar(PagamentoRequest request, Long usuarioId, Perfil perfil, Long unidadeDoUsuario) {
        Long pedidoId = request.pedidoId();
        Pedido pedido = pedidoRepository.findComBloqueioById(pedidoId)
                .orElseThrow(() -> new NaoEncontradoException("Pedido não encontrado.",
                        List.of(new DetalheErro("pedidoId", "Nenhum pedido com o id " + pedidoId + "."))));

        boolean temAcesso = perfil == Perfil.CLIENTE
                ? usuarioId.equals(pedido.getClienteId())
                : pedido.getUnidadeId().equals(unidadeDoUsuario);
        if (!temAcesso) {
            throw new AcessoNegadoException("Você não tem acesso a este pedido.");
        }

        String chave = request.chaveIdempotencia().toLowerCase(Locale.ROOT);
        var anterior = pagamentoRepository.findByPedidoIdAndChaveIdempotencia(pedidoId, chave);
        if (anterior.isPresent()) {
            return new Resultado(PagamentoResponse.de(anterior.get(), pedido), true);
        }

        if (pedido.getStatus() != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new ConflitoException("PEDIDO_NAO_AGUARDA_PAGAMENTO",
                    "O pedido não está aguardando pagamento.",
                    List.of(new DetalheErro("pedidoId", "Status atual: " + pedido.getStatus() + ".")));
        }

        Pagamento pagamento = new Pagamento(pedidoId, chave, pedido.getTotal(), pedido.getFormaPagamento());
        try {
            switch (gateway.cobrar(pagamento.getValor(), request.simulacao())) {
                case APROVADO -> aprovar(pagamento, pedido, usuarioId);
                case RECUSADO -> recusar(pagamento, pedido, usuarioId);
            }
        } catch (GatewayPagamento.FalhaException e) {
            // O pagamento fica PENDENTE e o pedido continua aguardando (RN13)
        }
        pagamentoRepository.save(pagamento);

        return new Resultado(PagamentoResponse.de(pagamento, pedido), false);
    }

    private void aprovar(Pagamento pagamento, Pedido pedido, Long usuarioId) {
        StatusPedido anterior = pedido.getStatus();
        pagamento.aprovar();
        pedido.alterarStatus(StatusPedido.EM_PREPARO);
        auditar(usuarioId, AcaoAuditoria.MUDANCA_STATUS, pedido, anterior);
    }

    private void recusar(Pagamento pagamento, Pedido pedido, Long usuarioId) {
        StatusPedido anterior = pedido.getStatus();
        pagamento.recusar();
        pedido.cancelar("pagamento recusado");
        pedidoService.devolverEstoque(pedido);
        auditar(usuarioId, AcaoAuditoria.CANCELAMENTO, pedido, anterior);
    }

    private void auditar(Long usuarioId, AcaoAuditoria acao, Pedido pedido, StatusPedido anterior) {
        auditoriaService.registrar(usuarioId, acao, EntidadeAuditoria.PEDIDO, pedido.getId(),
                "statusAnterior=" + anterior + ", statusNovo=" + pedido.getStatus());
    }
}