package br.petersonaraujo.pvd_copiadora.relatorio.dto;

import java.math.BigDecimal;

/**
 * Quantidade de vendas e soma dos valores. Usado no relatório (vendas válidas e cancelamentos)
 * e também como resultado direto da query agregada.
 * <p>
 * Quando não há nenhuma venda no período, o banco devolve SUM = null; o construtor
 * compacto normaliza para zero, então o resto do código nunca lida com null.
 */
public record TotalVendas(Long quantidade, BigDecimal total) {

    public TotalVendas {
        if (quantidade == null) {
            quantidade = 0L;
        }
        if (total == null) {
            total = BigDecimal.ZERO;
        }
    }
}