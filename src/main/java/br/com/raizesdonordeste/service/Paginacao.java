package br.com.raizesdonordeste.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

final class Paginacao {

    private static final int PAGINA_PADRAO = 1;
    private static final int LIMITE_PADRAO = 10;
    private static final int LIMITE_MAXIMO = 100;

    private Paginacao() {
    }

    static Pageable criar(String page, String limit, String ordenarPor) {
        int pagina = lerPositivo(page, PAGINA_PADRAO);
        int limite = Math.min(lerPositivo(limit, LIMITE_PADRAO), LIMITE_MAXIMO);
        return PageRequest.of(pagina - 1, limite, Sort.by(ordenarPor));
    }

    private static int lerPositivo(String valor, int padrao) {
        if (valor == null) {
            return padrao;
        }
        try {
            int numero = Integer.parseInt(valor);
            return numero > 0 ? numero : padrao;
        } catch (NumberFormatException e) {
            return padrao;
        }
    }
}