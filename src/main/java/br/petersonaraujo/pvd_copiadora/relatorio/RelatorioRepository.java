package br.petersonaraujo.pvd_copiadora.relatorio;

import br.petersonaraujo.pvd_copiadora.relatorio.dto.ProdutoMaisVendido;
import br.petersonaraujo.pvd_copiadora.relatorio.dto.TotalPorFormaPagamento;
import br.petersonaraujo.pvd_copiadora.relatorio.dto.TotalVendas;
import br.petersonaraujo.pvd_copiadora.venda.VendaEntity;
import br.petersonaraujo.pvd_copiadora.venda.enums.StatusVenda;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

/**
 * Só consultas de leitura (agregações). Estende Repository (e não JpaRepository)
 * de propósito: o módulo de relatório não salva nem apaga nada.
 * <p>
 * Todas as consultas usam o intervalo [inicio, fim): inclui o início e exclui o fim.
 */
public interface RelatorioRepository extends Repository<VendaEntity, Long> {

    /** Vendas válidas (tudo que não está cancelado). */
    @Query("""
            select new br.petersonaraujo.pvd_copiadora.relatorio.dto.TotalVendas(
                count(v), sum(v.valorTotal))
            from VendaEntity v
            where v.dataHora >= :inicio and v.dataHora < :fim
              and v.status <> :cancelada
            """)
    TotalVendas totalVendido(@Param("inicio") Instant inicio,
                             @Param("fim") Instant fim,
                             @Param("cancelada") StatusVenda cancelada);

    /**
     * Cancelamentos feitos no período, à parte do total vendido.
     * Conta pelo dia em que a venda foi CANCELADA (canceladaEm), não pelo dia em que foi feita.
     * O CHECK do banco garante que canceladaEm só existe em venda cancelada.
     */
    @Query("""
            select new br.petersonaraujo.pvd_copiadora.relatorio.dto.TotalVendas(
                count(v), sum(v.valorTotal))
            from VendaEntity v
            where v.canceladaEm >= :inicio and v.canceladaEm < :fim
            """)
    TotalVendas totalCancelado(@Param("inicio") Instant inicio,
                               @Param("fim") Instant fim);

    @Query("""
            select new br.petersonaraujo.pvd_copiadora.relatorio.dto.TotalPorFormaPagamento(
                v.formaPagamento, count(v), sum(v.valorTotal))
            from VendaEntity v
            where v.dataHora >= :inicio and v.dataHora < :fim
              and v.status <> :cancelada
            group by v.formaPagamento
            """)
    List<TotalPorFormaPagamento> totalPorFormaPagamento(@Param("inicio") Instant inicio,
                                                        @Param("fim") Instant fim,
                                                        @Param("cancelada") StatusVenda cancelada);

    /** O Pageable limita a quantidade de linhas (top N); a ordenação vem do order by. */
    @Query("""
            select new br.petersonaraujo.pvd_copiadora.relatorio.dto.ProdutoMaisVendido(
                p.id, p.nome, sum(i.quantidade), sum(i.subtotal))
            from ItemVendaEntity i
            join i.venda v
            join i.produto p
            where v.dataHora >= :inicio and v.dataHora < :fim
              and v.status <> :cancelada
            group by p.id, p.nome
            order by sum(i.quantidade) desc, p.nome asc
            """)
    List<ProdutoMaisVendido> produtosMaisVendidos(@Param("inicio") Instant inicio,
                                                  @Param("fim") Instant fim,
                                                  @Param("cancelada") StatusVenda cancelada,
                                                  Pageable pageable);
}