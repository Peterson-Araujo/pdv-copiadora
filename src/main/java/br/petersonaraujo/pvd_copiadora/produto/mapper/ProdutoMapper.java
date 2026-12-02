package br.petersonaraujo.pvd_copiadora.produto.mapper;

import br.petersonaraujo.pvd_copiadora.produto.ProdutoEntity;
import br.petersonaraujo.pvd_copiadora.produto.dto.ProdutoRequest;
import br.petersonaraujo.pvd_copiadora.produto.dto.ProdutoResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProdutoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ativo", ignore = true)
    ProdutoEntity toEntity(ProdutoRequest request);

    ProdutoResponse toResponse(ProdutoEntity produto);

    List<ProdutoResponse> toResponseList(List<ProdutoEntity> produtos);
}
