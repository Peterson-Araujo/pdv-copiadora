package br.petersonaraujo.pvd_copiadora.produto;

import br.petersonaraujo.pvd_copiadora.produto.dto.ProdutoRequest;
import br.petersonaraujo.pvd_copiadora.produto.dto.ProdutoResponse;
import br.petersonaraujo.pvd_copiadora.produto.mapper.ProdutoMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/produtos")
@RequiredArgsConstructor
public class ProdutoController {

    private final ProdutoService produtoService;
    private final ProdutoMapper produtoMapper;

    @PostMapping
    public ResponseEntity<ProdutoResponse> cadastrar(@Valid @RequestBody ProdutoRequest request) {
        ProdutoEntity produto = produtoService.cadastrar(produtoMapper.toEntity(request));

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(produto.getId())
                .toUri();

        return ResponseEntity.created(location).body(produtoMapper.toResponse(produto));
    }

    @GetMapping
    public List<ProdutoResponse> listar(@RequestParam(required = false) String nome,
                                        @RequestParam(required = false) String categoria,
                                        @RequestParam(defaultValue = "true") boolean somenteAtivos) {
        return produtoMapper.toResponseList(produtoService.listar(nome, categoria, somenteAtivos));
    }

    @GetMapping("/{id}")
    public ProdutoResponse buscarPorId(@PathVariable Long id) {
        return produtoMapper.toResponse(produtoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ProdutoResponse atualizar(@PathVariable Long id, @Valid @RequestBody ProdutoRequest request) {
        ProdutoEntity produto = produtoService.atualizar(id, produtoMapper.toEntity(request));
        return produtoMapper.toResponse(produto);
    }

    @PatchMapping("/{id}/desativar")
    public ProdutoResponse desativar(@PathVariable Long id) {
        return produtoMapper.toResponse(produtoService.desativar(id));
    }
}