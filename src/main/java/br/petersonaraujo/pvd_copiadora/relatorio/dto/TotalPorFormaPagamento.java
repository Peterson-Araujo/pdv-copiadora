package br.petersonaraujo.pvd_copiadora.relatorio.dto;

import br.petersonaraujo.pvd_copiadora.venda.enums.FormaPagamento;

import java.math.BigDecimal;

public record TotalPorFormaPagamento(
        FormaPagamento formaPagamento,
        Long quantidade,
        BigDecimal total
) {
}