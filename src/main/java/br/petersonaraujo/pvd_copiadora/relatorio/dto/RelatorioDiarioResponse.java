package br.petersonaraujo.pvd_copiadora.relatorio.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RelatorioDiarioResponse(
        LocalDate data,
        Long quantidadeVendas,
        BigDecimal totalVendido,
        BigDecimal ticketMedio,
        List<TotalPorFormaPagamento> porFormaPagamento,
        List<ProdutoMaisVendido> produtosMaisVendidos,
        TotalVendas cancelamentos
) {
}