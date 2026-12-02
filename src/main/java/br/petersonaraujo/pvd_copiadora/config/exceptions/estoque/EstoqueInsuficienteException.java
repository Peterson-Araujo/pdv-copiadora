package br.petersonaraujo.pvd_copiadora.config.exceptions.estoque;

public class EstoqueInsuficienteException extends RuntimeException {

    public EstoqueInsuficienteException(String produto, int disponivel, int solicitado) {
        super("Estoque insuficiente para '%s': disponível %d, solicitado %d"
                .formatted(produto, disponivel, solicitado));
    }
}