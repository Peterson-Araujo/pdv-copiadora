package br.petersonaraujo.pvd_copiadora.venda.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemVendaRequest(
        @NotNull Long produtoId,
        @Positive int quantidade
) {
}
