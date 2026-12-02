package br.petersonaraujo.pvd_copiadora.venda.dto;

import br.petersonaraujo.pvd_copiadora.venda.enums.FormaPagamento;
import br.petersonaraujo.pvd_copiadora.venda.enums.StatusVenda;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record VendaResponse(
        Long id,
        Instant dataHora,
        FormaPagamento formaPagamento,
        BigDecimal valorTotal,
        StatusVenda status,
        List<ItemVendaResponse> itens
) {
}
