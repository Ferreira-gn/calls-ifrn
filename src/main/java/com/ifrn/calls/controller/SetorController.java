package com.ifrn.calls.controller;

import com.ifrn.calls.api.request.SetorRequest;
import com.ifrn.calls.api.request.SetorPatchRequest;
import com.ifrn.calls.api.response.SetorResponse;
import com.ifrn.calls.service.SetorService;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/setores")
@Tag(name = "Setores", description = "Acesso exclusivo do ADMIN")
public class SetorController {
    private final SetorService service;

    public SetorController(SetorService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<SetorResponse> criar(@Valid @RequestBody SetorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveSetor(request, null));
    }

    @GetMapping
    public Page<SetorResponse> listar(@RequestParam(required = false) String nome, Pageable pageable) {
        return service.findSetores(nome, pageable);
    }

    @GetMapping("/{id}")
    public SetorResponse buscar(@PathVariable Long id) {
        return service.findSetor(id);
    }

    @PutMapping("/{id}")
    public SetorResponse atualizar(@PathVariable Long id, @Valid @RequestBody SetorRequest request) {
        return service.saveSetor(request, id);
    }

    @PatchMapping("/{id}")
    public SetorResponse atualizarParcialmente(@PathVariable Long id,
                                                @Valid @RequestBody SetorPatchRequest request) {
        return service.patchSetor(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.deleteSetor(id);
    }
}
