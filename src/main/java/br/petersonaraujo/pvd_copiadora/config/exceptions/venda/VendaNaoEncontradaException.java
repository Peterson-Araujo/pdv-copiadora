package br.petersonaraujo.pvd_copiadora.config.exceptions.venda;

public class VendaNaoEncontradaException extends RuntimeException {

    public VendaNaoEncontradaException(Long id) {
        super("Venda não encontrada: " + id);
    }
}
