package br.petersonaraujo.pvd_copiadora.produto.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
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

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static CategoriaProduto fromJson(String valor) {
        // Vazio ou só espaços vira null, e o @NotNull do DTO reporta o erro
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valueOf(valor.trim().toUpperCase());
    }
}
 