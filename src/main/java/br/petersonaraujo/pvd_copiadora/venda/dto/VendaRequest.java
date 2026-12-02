package br.petersonaraujo.pvd_copiadora.venda.dto;

import br.petersonaraujo.pvd_copiadora.venda.enums.FormaPagamento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record VendaRequest(
        @NotNull FormaPagamento formaPagamento,
        @NotEmpty @Valid List<ItemVendaRequest> itens
) {
}
