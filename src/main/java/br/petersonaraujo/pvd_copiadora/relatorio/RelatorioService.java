package br.petersonaraujo.pvd_copiadora.relatorio;

import br.petersonaraujo.pvd_copiadora.relatorio.dto.ProdutoMaisVendido;
import br.petersonaraujo.pvd_copiadora.relatorio.dto.RelatorioDiarioResponse;
import br.petersonaraujo.pvd_copiadora.relatorio.dto.TotalPorFormaPagamento;
import br.petersonaraujo.pvd_copiadora.relatorio.dto.TotalVendas;
import br.petersonaraujo.pvd_copiadora.venda.enums.FormaPagamento;
import br.petersonaraujo.pvd_copiadora.venda.enums.StatusVenda;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RelatorioService {

    /** Fuso da copiadora: define onde um "dia" começa e termina. */
    public static final ZoneId FUSO = ZoneId.of("America/Bahia");

    private static final int LIMITE_MAIS_VENDIDOS = 10;

    private final RelatorioRepository repository;

    /**
     * Gera o relatório do dia. Se {@code data} vier nula, usa o dia de hoje no fuso da copiadora.
     * Diferente dos outros módulos, aqui não existe entidade para devolver:
     * o resultado é um conjunto de agregações, então o service já devolve o DTO de resposta.
     */
    @Transactional(readOnly = true)
    public RelatorioDiarioResponse gerarDiario(LocalDate data) {
        LocalDate dia = (data != null) ? data : LocalDate.now(FUSO);

        // [00:00 do dia, 00:00 do dia seguinte) no fuso local, convertido para UTC
        Instant inicio = dia.atStartOfDay(FUSO).toInstant();
        Instant fim = dia.plusDays(1).atStartOfDay(FUSO).toInstant();
        StatusVenda cancelada = StatusVenda.CANCELADA;

        TotalVendas vendas = repository.totalVendido(inicio, fim, cancelada);
        TotalVendas cancelamentos = repository.totalCancelado(inicio, fim);

        List<TotalPorFormaPagamento> porFormaPagamento =
                completarFormasDePagamento(repository.totalPorFormaPagamento(inicio, fim, cancelada));

        List<ProdutoMaisVendido> maisVendidos = repository.produtosMaisVendidos(
                inicio, fim, cancelada, PageRequest.of(0, LIMITE_MAIS_VENDIDOS));

        return new RelatorioDiarioResponse(
                dia,
                vendas.quantidade(),
                vendas.total(),
                calcularTicketMedio(vendas),
                porFormaPagamento,
                maisVendidos,
                cancelamentos
        );
    }

    /** Ticket médio = total / quantidade de vendas, com 2 casas. Sem vendas, zero. */
    private BigDecimal calcularTicketMedio(TotalVendas vendas) {
        if (vendas.quantidade() == 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return vendas.total().divide(BigDecimal.valueOf(vendas.quantidade()), 2, RoundingMode.HALF_UP);
    }

    /**
     * O banco só devolve as formas de pagamento que tiveram venda.
     * Aqui garantimos que todas aparecem (com zero), para o front não precisar adivinhar.
     */
    private List<TotalPorFormaPagamento> completarFormasDePagamento(List<TotalPorFormaPagamento> encontradas) {
        Map<FormaPagamento, TotalPorFormaPagamento> porForma = encontradas.stream()
                .collect(Collectors.toMap(TotalPorFormaPagamento::formaPagamento, Function.identity()));

        return Arrays.stream(FormaPagamento.values())
                .map(forma -> porForma.getOrDefault(
                        forma, new TotalPorFormaPagamento(forma, 0L, BigDecimal.ZERO)))
                .toList();
    }
}