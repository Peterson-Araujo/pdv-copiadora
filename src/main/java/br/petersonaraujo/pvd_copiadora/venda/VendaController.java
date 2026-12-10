package br.petersonaraujo.pvd_copiadora.venda;

import br.petersonaraujo.pvd_copiadora.venda.dto.VendaRequest;
import br.petersonaraujo.pvd_copiadora.venda.dto.VendaResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import br.petersonaraujo.pvd_copiadora.venda.mapper.VendaMapper;

import java.net.URI;

@RestController
@RequestMapping("/vendas")
@RequiredArgsConstructor
public class VendaController {

    private final VendaService vendaService;
    private final VendaMapper vendaMapper;

    @PostMapping
    public ResponseEntity<VendaResponse> registrar(@Valid @RequestBody VendaRequest request) {
        VendaEntity venda = vendaService.registrar(vendaMapper.toEntity(request));

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(venda.getId())
                .toUri();

        return ResponseEntity.created(location).body(vendaMapper.toResponse(venda));
    }

    @GetMapping("/{id}")
    public VendaResponse buscarPorId(@PathVariable Long id) {
        return vendaMapper.toResponse(vendaService.buscarPorId(id));
    }

    @PatchMapping("/{id}/cancelar")
    public VendaResponse cancelar(@PathVariable Long id) {
        return vendaMapper.toResponse(vendaService.cancelar(id));
    }
}