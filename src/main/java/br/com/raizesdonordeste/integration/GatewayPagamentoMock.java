package br.com.raizesdonordeste.integration;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

/** Gateway simulado: aprova por padrão e permite simular recusa e falha. */
@Component
public class GatewayPagamentoMock implements GatewayPagamento {

    @Override
    public Retorno cobrar(BigDecimal valor, String simulacao) {
        if ("FALHA".equals(simulacao)) {
            throw new FalhaException("O gateway não respondeu (simulação).");
        }
        return "RECUSADO".equals(simulacao) ? Retorno.RECUSADO : Retorno.APROVADO;
    }
}