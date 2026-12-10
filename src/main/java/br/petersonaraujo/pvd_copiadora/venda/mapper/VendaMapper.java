package br.petersonaraujo.pvd_copiadora.venda.mapper;

import br.petersonaraujo.pvd_copiadora.venda.ItemVendaEntity;
import br.petersonaraujo.pvd_copiadora.venda.VendaEntity;
import br.petersonaraujo.pvd_copiadora.venda.dto.ItemVendaRequest;
import br.petersonaraujo.pvd_copiadora.venda.dto.ItemVendaResponse;
import br.petersonaraujo.pvd_copiadora.venda.dto.VendaRequest;
import br.petersonaraujo.pvd_copiadora.venda.dto.VendaResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VendaMapper {

    // Tudo que o servidor calcula fica de fora: o cliente não envia nem influencia esses campos
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataHora", ignore = true)
    @Mapping(target = "valorTotal", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "canceladaEm", ignore = true)
    VendaEntity toEntity(VendaRequest request);

    // O produto sai só com o id preenchido; o VendaService troca pelo produto real do banco
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "venda", ignore = true)
    @Mapping(target = "produto.id", source = "produtoId")
    @Mapping(target = "precoUnitario", ignore = true)
    @Mapping(target = "subtotal", ignore = true)
    ItemVendaEntity toEntity(ItemVendaRequest request);

    VendaResponse toResponse(VendaEntity venda);

    @Mapping(target = "produtoId", source = "produto.id")
    @Mapping(target = "produtoNome", source = "produto.nome")
    ItemVendaResponse toResponse(ItemVendaEntity item);
}
