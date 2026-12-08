package br.petersonaraujo.pvd_copiadora.produto.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CategoriaProduto {

    PERIFERICOS("Periféricos"),      // mouse, teclado
    ACESSORIOS("Acessórios"),        // fone de ouvido, carregador, cabos
    PAPELARIA("Papelaria"),          // papel, caneta, pasta
    IMPRESSAO("Impressão"),          // serviço
    XEROX("Xerox"),                  // serviço
    ENCADERNACAO("Encadernação"),    // encadernação e plastificação
    OUTROS("Outros");

    private final String descricao;
}
 