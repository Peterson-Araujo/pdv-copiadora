package br.petersonaraujo.pvd_copiadora.venda.dto;

import br.petersonaraujo.pvd_copiadora.venda.enums.FormaPagamento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record VendaRequest(
        @NotNull(message = "O campo formaPagamento é inválido ou não pode ser vazio. Valores aceitos: DINHEIRO, PIX, CARTAO_DEBITO, CARTAO_CREDITO")
        FormaPagamento formaPagamento,
        @NotEmpty @Valid List<ItemVendaRequest> itens
) {
}
