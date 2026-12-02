package br.petersonaraujo.pvd_copiadora.config.exceptions.venda;

public class VendaJaCanceladaException extends RuntimeException {

    public VendaJaCanceladaException(Long id) {
        super("A venda " + id + " já está cancelada");
    }
}
