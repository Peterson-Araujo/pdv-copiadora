package br.petersonaraujo.pvd_copiadora.produto.dto;

import br.petersonaraujo.pvd_copiadora.produto.enums.CategoriaProduto;

import java.math.BigDecimal;

public record ProdutoResponse(
        Long id,
        String nome,
        CategoriaProduto categoria,
        BigDecimal preco,
        boolean ativo,
        boolean controlaEstoque,
        int quantidadeEstoque
) {}
