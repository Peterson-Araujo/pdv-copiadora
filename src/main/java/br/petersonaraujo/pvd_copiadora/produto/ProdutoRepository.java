package br.petersonaraujo.pvd_copiadora.produto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProdutoRepository extends JpaRepository<ProdutoEntity, Long> {

    @Query("""
        select p from ProdutoEntity p
        where lower(p.nome) like :nome
          and (:categoria = '' or cast(p.categoria as string) = :categoria)
          and (:somenteAtivos = false or p.ativo = true)
        order by p.nome
        """)
    List<ProdutoEntity> buscar(@Param("nome") String nome,
                               @Param("categoria") String categoria,
                               @Param("somenteAtivos") boolean somenteAtivos);
}
