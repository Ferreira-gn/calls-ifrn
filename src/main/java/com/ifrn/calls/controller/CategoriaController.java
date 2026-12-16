package com.ifrn.calls.controller;

import com.ifrn.calls.api.request.CategoriaRequest;
import com.ifrn.calls.api.response.CategoriaResponse;
import com.ifrn.calls.service.CategoriaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
@Tag(name = "Categorias", description = "Acesso exclusivo do ADMIN")
public class CategoriaController {
    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @PostMapping("/categorias")
    public ResponseEntity<CategoriaResponse> criar(@Valid @RequestBody CategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveCategoria(request, null));
    }

    @GetMapping("/categorias")
    public Page<CategoriaResponse> listar(@RequestParam(required = false) String nome,
                                           @RequestParam(required = false) Long setorId,
                                           Pageable pageable) {
        return service.findCategorias(nome, setorId, pageable);
    }

    @GetMapping("/categorias/{id}")
    public CategoriaResponse buscar(@PathVariable Long id) {
        return service.findCategoria(id);
    }

    @PutMapping("/categorias/{id}")
    public CategoriaResponse atualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest request) {
        return service.saveCategoria(request, id);
    }

    @DeleteMapping("/categorias/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.deleteCategoria(id);
    }

    @GetMapping("/setores/{id}/categorias")
    public Page<CategoriaResponse> listarDoSetor(@PathVariable Long id, Pageable pageable) {
        return service.findCategorias(null, id, pageable);
    }
}
