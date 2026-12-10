package br.petersonaraujo.pvd_copiadora.config.exceptions.venda;

public class VendaSemItensException extends RuntimeException {

    public VendaSemItensException() {
        super("A venda deve ter ao menos um item");
    }
}
