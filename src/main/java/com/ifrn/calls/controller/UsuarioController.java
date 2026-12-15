package com.ifrn.calls.controller;

import com.ifrn.calls.api.request.UsuarioRequest;
import com.ifrn.calls.api.response.UsuarioResponse;
import com.ifrn.calls.model.TipoUsuario;
import com.ifrn.calls.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody UsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveUsuario(request, null));
    }

    @GetMapping
    public Page<UsuarioResponse> listar(@RequestParam(required = false) String nome,
                                         @RequestParam(required = false) TipoUsuario tipo,
                                         @RequestParam(required = false) Long setorId,
                                         Pageable pageable) {
        return service.findUsuarios(nome, tipo, setorId, pageable);
    }

    @GetMapping("/{id}")
    public UsuarioResponse buscar(@PathVariable Long id) {
        return service.findUsuario(id);
    }

    @PutMapping("/{id}")
    public UsuarioResponse atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest request) {
        return service.saveUsuario(request, id);
    }
}
