package com.ifrn.calls.controller;

import java.time.LocalDateTime;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ifrn.calls.api.request.AcaoRequest;
import com.ifrn.calls.api.request.ChamadoRequest;
import com.ifrn.calls.api.response.ChamadoResponse;
import com.ifrn.calls.api.request.InteracaoRequest;
import com.ifrn.calls.api.response.InteracaoResponse;
import com.ifrn.calls.api.response.PageResponse;
import com.ifrn.calls.model.Prioridade;
import com.ifrn.calls.model.StatusChamado;
import com.ifrn.calls.service.CrudService;

@RestController
@RequestMapping("/chamados")
public class ChamadosController {
    private final CrudService service;

    public ChamadosController(CrudService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ChamadoResponse> abrir(@Valid @RequestBody ChamadoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.openChamado(request));
    }

    @GetMapping
    public PageResponse<ChamadoResponse> listar(
            @RequestParam(required = false) StatusChamado status,
            @RequestParam(required = false) Prioridade prioridade,
            @RequestParam(required = false) Long setorId,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long solicitanteId,
            @RequestParam(required = false) Long tecnicoId,
            @RequestParam(required = false) LocalDateTime dataInicio,
            @RequestParam(required = false) LocalDateTime dataFim,
            Pageable pageable) {
        return service.findChamados(status, prioridade, setorId, categoriaId, solicitanteId,
                tecnicoId, dataInicio, dataFim, pageable);
    }

    @GetMapping("/{id}")
    public ChamadoResponse buscar(@PathVariable Long id) {
        return service.findChamado(id);
    }

    @PatchMapping("/{id}/assumir")
    public ChamadoResponse assumir(@PathVariable Long id, @Valid @RequestBody AcaoRequest request) {
        return service.assignChamado(id, request.usuarioId());
    }

    @PatchMapping("/{id}/resolver")
    public ChamadoResponse resolver(@PathVariable Long id, @Valid @RequestBody AcaoRequest request) {
        return service.resolveChamado(id, request);
    }

    @PatchMapping("/{id}/cancelar")
    public ChamadoResponse cancelar(@PathVariable Long id, @Valid @RequestBody AcaoRequest request) {
        return service.cancelChamado(id, request.usuarioId());
    }

    @PostMapping("/{id}/interacoes")
    public ResponseEntity<InteracaoResponse> interagir(@PathVariable Long id,
                                                       @Valid @RequestBody InteracaoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.addInteracao(id, request));
    }
}
