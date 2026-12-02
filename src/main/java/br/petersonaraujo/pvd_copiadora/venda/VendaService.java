package br.petersonaraujo.pvd_copiadora.venda;

import br.petersonaraujo.pvd_copiadora.config.exceptions.venda.VendaJaCanceladaException;
import br.petersonaraujo.pvd_copiadora.config.exceptions.venda.VendaNaoEncontradaException;
import br.petersonaraujo.pvd_copiadora.config.exceptions.venda.VendaSemItensException;
import br.petersonaraujo.pvd_copiadora.produto.ProdutoEntity;
import br.petersonaraujo.pvd_copiadora.produto.ProdutoService;
import br.petersonaraujo.pvd_copiadora.venda.enums.StatusVenda;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class VendaService {

    private final VendaRepository vendaRepository;
    private final ProdutoService produtoService;

    /**
     * Recebe a venda já convertida pelo mapper: itens com produto (só o id), quantidade e
     * forma de pagamento. Todo o resto é definido aqui. Transação única: se qualquer item
     * falhar, nada é gravado.
     */
    @Transactional
    public VendaEntity registrar(VendaEntity venda) {
        if (venda.getItens() == null || venda.getItens().isEmpty()) {
            throw new VendaSemItensException();
        }

        BigDecimal total = BigDecimal.ZERO;

        for (ItemVendaEntity item : venda.getItens()) {
            ProdutoEntity produto = produtoService.buscarAtivoPorId(item.getProduto().getId());
            produtoService.baixarEstoque(produto, item.getQuantidade());

            // O preço vem do banco, nunca do cliente, e fica congelado no item
            BigDecimal subtotal = produto.getPreco().multiply(BigDecimal.valueOf(item.getQuantidade()));

            item.setVenda(venda);
            item.setProduto(produto);
            item.setPrecoUnitario(produto.getPreco());
            item.setSubtotal(subtotal);

            total = total.add(subtotal);
        }

        venda.setDataHora(Instant.now());
        venda.setStatus(StatusVenda.CONCLUIDA);
        venda.setValorTotal(total);

        return vendaRepository.save(venda);
    }

    @Transactional
    public VendaEntity cancelar(Long id) {
        VendaEntity venda = buscarPorId(id);

        if (venda.getStatus() == StatusVenda.CANCELADA) {
            throw new VendaJaCanceladaException(id);
        }

        for (ItemVendaEntity item : venda.getItens()) {
            produtoService.devolverEstoque(item.getProduto(), item.getQuantidade());
        }

        venda.setStatus(StatusVenda.CANCELADA);
        return venda;
    }

    @Transactional(readOnly = true)
    public VendaEntity buscarPorId(Long id) {
        return vendaRepository.findById(id)
                .orElseThrow(() -> new VendaNaoEncontradaException(id));
    }
}
