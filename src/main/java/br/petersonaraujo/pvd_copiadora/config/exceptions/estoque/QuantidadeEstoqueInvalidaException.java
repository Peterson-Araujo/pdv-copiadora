package br.petersonaraujo.pvd_copiadora.config.exceptions.estoque;

public class QuantidadeEstoqueInvalidaException extends RuntimeException {

    public QuantidadeEstoqueInvalidaException() {
        super("deve ser maior que zero para produtos que controlam estoque");
    }
}