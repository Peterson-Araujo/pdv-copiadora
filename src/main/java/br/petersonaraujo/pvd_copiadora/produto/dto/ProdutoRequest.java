package br.petersonaraujo.pvd_copiadora.produto.dto;

import br.petersonaraujo.pvd_copiadora.produto.enums.CategoriaProduto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProdutoRequest(
        @NotBlank @Size(max = 120) String nome,
        @Size(max = 60) CategoriaProduto categoria,
        @NotNull @PositiveOrZero BigDecimal preco,
        boolean controlaEstoque,
        @PositiveOrZero int quantidadeEstoque
) {}

