package br.petersonaraujo.pvd_copiadora.produto.dto;

import br.petersonaraujo.pvd_copiadora.produto.enums.CategoriaProduto;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProdutoRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotNull(message = "A categoria é obrigatória") CategoriaProduto categoria,
        @NotNull @Positive(message = "O preço deve ser maior que zero") BigDecimal preco,
        @NotNull(message = "O campo controlaEstoque é obrigatório") Boolean controlaEstoque,
        @PositiveOrZero Integer quantidadeEstoque
) {
}

