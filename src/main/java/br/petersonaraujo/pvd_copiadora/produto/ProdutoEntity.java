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

    /**
     * Indica se o produto tem quantidade física contada e limitada.
     * <ul>
     *   <li><b>true</b>: produto físico (mouse, teclado, carregador). A venda valida e baixa o
     *       {@code quantidadeEstoque}, e o cancelamento devolve.</li>
     *   <li><b>false</b>: serviço (xerox, impressão). Não há estoque; a venda ignora a quantidade
     *       em estoque e o {@code quantidadeEstoque} fica sempre 0.</li>
     * </ul>
     * A regra é aplicada em {@code ProdutoService} (cadastrar, baixarEstoque e devolverEstoque).
     */
    @Column(name = "controla_estoque", nullable = false)
    private boolean controlaEstoque;

    @Column(name = "quantidade_estoque", nullable = false)
    private int quantidadeEstoque;
}
