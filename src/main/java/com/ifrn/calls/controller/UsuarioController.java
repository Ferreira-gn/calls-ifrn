package com.ifrn.calls.controller;

import com.ifrn.calls.api.request.TecnicoAtualizacaoRequest;
import com.ifrn.calls.api.request.TecnicoCadastroRequest;
import com.ifrn.calls.api.response.UsuarioResponse;
import com.ifrn.calls.model.TipoUsuario;
import com.ifrn.calls.service.UsuarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuarios")
@Tag(name = "Usuários", description = "Cadastro e consulta exclusivos do ADMIN")
public class UsuarioController {
    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping("/tecnicos")
    public ResponseEntity<UsuarioResponse> criarTecnico(@Valid @RequestBody TecnicoCadastroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarTecnico(request));
    }

    @PutMapping("/tecnicos/{id}")
    public UsuarioResponse atualizarTecnico(@PathVariable Long id,
                                             @Valid @RequestBody TecnicoAtualizacaoRequest request) {
        return service.atualizarTecnico(id, request);
    }

    @PatchMapping("/tecnicos/{id}/desativar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativarTecnico(@PathVariable Long id) {
        service.desativarTecnico(id);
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
}
