package br.com.raizesdonordeste.integration;

import java.math.BigDecimal;

/** Porta de saída para o gateway de pagamento. */
public interface GatewayPagamento {

    /** O parâmetro simulacao é o campo de teste do mock (RN14); nulo significa aprovar. */
    Retorno cobrar(BigDecimal valor, String simulacao);

    enum Retorno {
        APROVADO("Pagamento aprovado pelo gateway (mock)."),
        RECUSADO("Pagamento recusado pelo gateway (mock).");

        private final String mensagem;

        Retorno(String mensagem) {
            this.mensagem = mensagem;
        }

        public String getMensagem() {
            return mensagem;
        }
    }

    /** Falha ou timeout: o gateway não respondeu. */
    class FalhaException extends RuntimeException {
        public FalhaException(String mensagem) {
            super(mensagem);
        }
    }
}