package br.petersonaraujo.pvd_copiadora.config.exceptions.produto;

public class ProdutoInativoException extends RuntimeException {

    public ProdutoInativoException(String nome) {
        super("Produto inativo: " + nome);
    }
}