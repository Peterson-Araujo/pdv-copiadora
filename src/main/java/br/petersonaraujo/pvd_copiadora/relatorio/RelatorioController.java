package br.petersonaraujo.pvd_copiadora.relatorio;

import br.petersonaraujo.pvd_copiadora.relatorio.dto.RelatorioDiarioResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/relatorios")
@RequiredArgsConstructor
@Tag(name = "Relatórios")
public class RelatorioController {

    private final RelatorioService service;

    @GetMapping("/diario")
    @Operation(
            summary = "Relatório diário de vendas",
            description = "Resumo do dia no fuso America/Bahia. Sem o parâmetro 'data', usa o dia de hoje. "
                    + "Vendas canceladas não entram nos totais e aparecem em 'cancelamentos'.")
    public RelatorioDiarioResponse diario(
            @RequestParam(name = "data", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return service.gerarDiario(data);
    }
}