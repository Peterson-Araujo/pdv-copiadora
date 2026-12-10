package br.petersonaraujo.pvd_copiadora.relatorio.dto;

import java.math.BigDecimal;

public record ProdutoMaisVendido(
        Long produtoId,
        String nome,
        Long quantidadeVendida,
        BigDecimal totalArrecadado
) {
}