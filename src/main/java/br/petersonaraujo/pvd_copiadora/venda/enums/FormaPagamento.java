package br.petersonaraujo.pvd_copiadora.venda.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum FormaPagamento {
    DINHEIRO,
    PIX,
    CARTAO_DEBITO,
    CARTAO_CREDITO;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static FormaPagamento fromJson(String valor) {
        // Vazio, só espaços ou valor inexistente viram null; o @NotNull do DTO reporta o erro
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}