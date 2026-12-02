package br.petersonaraujo.pvd_copiadora.produto.dto;

import java.math.BigDecimal;

public record ProdutoResponse(
        Long id,
        String nome,
        String categoria,
        BigDecimal preco,
        boolean ativo,
        boolean controlaEstoque,
        int quantidadeEstoque
) {}
