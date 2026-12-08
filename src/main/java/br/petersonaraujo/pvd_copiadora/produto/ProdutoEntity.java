package br.petersonaraujo.pvd_copiadora.produto;

import br.petersonaraujo.pvd_copiadora.produto.enums.CategoriaProduto;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "tb_produto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProdutoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 60)
    private CategoriaProduto categoria;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal preco;

    @Builder.Default
    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "controla_estoque", nullable = false)
    private boolean controlaEstoque;

    @Column(name = "quantidade_estoque", nullable = false)
    private int quantidadeEstoque;
}
