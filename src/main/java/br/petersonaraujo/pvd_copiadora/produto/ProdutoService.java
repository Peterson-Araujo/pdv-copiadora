package br.petersonaraujo.pvd_copiadora.produto;

import br.petersonaraujo.pvd_copiadora.config.exceptions.estoque.EstoqueInsuficienteException;
import br.petersonaraujo.pvd_copiadora.config.exceptions.estoque.QuantidadeEstoqueInvalidaException;
import br.petersonaraujo.pvd_copiadora.config.exceptions.produto.ProdutoInativoException;
import br.petersonaraujo.pvd_copiadora.config.exceptions.produto.ProdutoNaoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    @Transactional
    public ProdutoEntity cadastrar(ProdutoEntity produto) {
        if (produto.isControlaEstoque()) {
            // Regra: produto físico precisa entrar com estoque inicial
            if (produto.getQuantidadeEstoque() <= 0) {
                throw new QuantidadeEstoqueInvalidaException();
            }
        } else {
            // Regra: serviço não tem estoque, ignora qualquer quantidade enviada
            produto.setQuantidadeEstoque(0);
        }
        return produtoRepository.save(produto);
    }

    @Transactional(readOnly = true)
    public List<ProdutoEntity> listar(String nome, String categoria, boolean somenteAtivos) {
        // Normaliza os filtros: ausente vira "qualquer valor" (sem usar null na query)
        String padraoNome = "%" + (nome == null ? "" : nome.trim().toLowerCase()) + "%";
        String categoriaNormalizada = categoria == null ? "" : categoria.trim().toUpperCase();
        return produtoRepository.buscar(padraoNome, categoriaNormalizada, somenteAtivos);
    }

    @Transactional
    public ProdutoEntity atualizar(Long id, ProdutoEntity dados) {
        ProdutoEntity produto = buscarPorId(id);
        // Só dados cadastrais: o estoque muda por venda, cancelamento ou entrada de mercadoria
        produto.setNome(dados.getNome());
        produto.setCategoria(dados.getCategoria());
        produto.setPreco(dados.getPreco());
        return produto;
    }

    @Transactional(readOnly = true)
    public ProdutoEntity buscarPorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(id));
    }

    @Transactional(readOnly = true)
    public ProdutoEntity buscarAtivoPorId(Long id) {
        ProdutoEntity produto = buscarPorId(id);
        // Regra: produto desativado não pode ser vendido
        if (!produto.isAtivo()) {
            throw new ProdutoInativoException(produto.getNome());
        }
        return produto;
    }

    @Transactional
    public void baixarEstoque(ProdutoEntity produto, int quantidade) {
        // Regra: só produtos que controlam estoque são validados e baixados
        if (!produto.isControlaEstoque()) {
            return;
        }
        if (quantidade > produto.getQuantidadeEstoque()) {
            throw new EstoqueInsuficienteException(
                    produto.getNome(), produto.getQuantidadeEstoque(), quantidade);
        }
        produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() - quantidade);
    }

    @Transactional
    public void devolverEstoque(ProdutoEntity produto, int quantidade) {
        if (!produto.isControlaEstoque()) {
            return;
        }
        produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() + quantidade);
    }

    @Transactional
    public ProdutoEntity desativar(Long id) {
        ProdutoEntity produto = buscarPorId(id);
        produto.setAtivo(false);
        return produto;
    }
}
