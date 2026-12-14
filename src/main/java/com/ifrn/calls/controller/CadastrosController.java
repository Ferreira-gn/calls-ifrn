package com.ifrn.calls.controller;

import jakarta.validation.Valid;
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

import com.ifrn.calls.api.request.CategoriaRequest;
import com.ifrn.calls.api.response.CategoriaResponse;
import com.ifrn.calls.api.response.PageResponse;
import com.ifrn.calls.api.request.SetorRequest;
import com.ifrn.calls.api.response.SetorResponse;
import com.ifrn.calls.api.request.UsuarioRequest;
import com.ifrn.calls.api.response.UsuarioResponse;
import com.ifrn.calls.model.TipoUsuario;
import com.ifrn.calls.service.CrudService;
import com.ifrn.calls.service.CategoriaService;
import com.ifrn.calls.service.SetorService;

@RestController
@RequestMapping
public class CadastrosController {
    private final CrudService service;
    private final CategoriaService categoriaService;
    private final SetorService setorService;

    public CadastrosController(CrudService service, SetorService setorService, CategoriaService categoriaService) {
        this.service = service;
        this.setorService = setorService;
        this.categoriaService = categoriaService;
    }

    @PostMapping("/setores")
    public ResponseEntity<SetorResponse> criarSetor(@Valid @RequestBody SetorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(setorService.saveSetor(request, null));
    }

    @GetMapping("/setores")
    public PageResponse<SetorResponse> listarSetores(@RequestParam(required = false) String nome,
                                                     Pageable pageable) {
        return setorService.findSetores(nome, pageable);
    }

    @GetMapping("/setores/{id}")
    public SetorResponse buscarSetor(@PathVariable Long id) {
        return setorService.findSetor(id);
    }

    @PutMapping("/setores/{id}")
    public SetorResponse atualizarSetor(@PathVariable Long id,
                                        @Valid @RequestBody SetorRequest request) {
        return setorService.saveSetor(request, id);
    }

    @DeleteMapping("/setores/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirSetor(@PathVariable Long id) {
        setorService.deleteSetor(id);
    }

    @PostMapping("/categorias")
    public ResponseEntity<CategoriaResponse> criarCategoria(
            @Valid @RequestBody CategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoriaService.saveCategoria(request, null));
    }

    @GetMapping("/categorias")
    public PageResponse<CategoriaResponse> listarCategorias(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) Long setorId,
            Pageable pageable) {
        return categoriaService.findCategorias(nome, setorId, pageable);
    }

    @GetMapping("/categorias/{id}")
    public CategoriaResponse buscarCategoria(@PathVariable Long id) {
        return categoriaService.findCategoria(id);
    }

    @PutMapping("/categorias/{id}")
    public CategoriaResponse atualizarCategoria(@PathVariable Long id,
                                                @Valid @RequestBody CategoriaRequest request) {
        return categoriaService.saveCategoria(request, id);
    }

    @DeleteMapping("/categorias/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirCategoria(@PathVariable Long id) {
        categoriaService.deleteCategoria(id);
    }

    @GetMapping("/setores/{id}/categorias")
    public PageResponse<CategoriaResponse> listarCategoriasDoSetor(@PathVariable Long id,
                                                                    Pageable pageable) {
        return categoriaService.findCategorias(null, id, pageable);
    }

    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioResponse> criarUsuario(@Valid @RequestBody UsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.saveUsuario(request, null));
    }

    @GetMapping("/usuarios")
    public PageResponse<UsuarioResponse> listarUsuarios(@RequestParam(required = false) String nome,
                                                        @RequestParam(required = false) TipoUsuario tipo,
                                                        @RequestParam(required = false) Long setorId,
                                                        Pageable pageable) {
        return service.findUsuarios(nome, tipo, setorId, pageable);
    }

    @GetMapping("/usuarios/{id}")
    public UsuarioResponse buscarUsuario(@PathVariable Long id) {
        return service.findUsuario(id);
    }

    @PutMapping("/usuarios/{id}")
    public UsuarioResponse atualizarUsuario(@PathVariable Long id,
                                            @Valid @RequestBody UsuarioRequest request) {
        return service.saveUsuario(request, id);
    }
}
