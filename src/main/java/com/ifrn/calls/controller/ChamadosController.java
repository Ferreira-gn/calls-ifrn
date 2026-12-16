package com.ifrn.calls.controller;

import com.ifrn.calls.api.request.SolucaoRequest;
import com.ifrn.calls.api.request.ChamadoRequest;
import com.ifrn.calls.api.request.ChamadoFiltro;
import com.ifrn.calls.api.request.InteracaoRequest;
import com.ifrn.calls.api.response.ChamadoResponse;
import com.ifrn.calls.api.response.InteracaoResponse;
import com.ifrn.calls.service.ChamadoService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springdoc.core.annotations.ParameterObject;

@RestController
@RequestMapping("/chamados")
public class ChamadosController {

  private final ChamadoService service;

  public ChamadosController(ChamadoService service) {
    this.service = service;
  }

  @PostMapping
  @Operation(summary = "Abrir chamado", description = "SOLICITANTE; solicitante vem do token")
  public ResponseEntity<ChamadoResponse> abrir(
    @Valid @RequestBody ChamadoRequest request
  ) {
    return ResponseEntity.status(HttpStatus.CREATED).body(
      service.openChamado(request)
    );
  }

  @GetMapping
  @Operation(summary = "Listar todos os chamados", description = "ADMIN")
  public Page<ChamadoResponse> listar(
    @ParameterObject @ModelAttribute ChamadoFiltro filtro,
    Pageable pageable
  ) {
    return service.findChamados(filtro, pageable);
  }

  @GetMapping("/{id}")
  @Operation(summary = "Consultar chamado", description = "ADMIN, dono SOLICITANTE ou TECNICO do setor")
  public ChamadoResponse buscar(@PathVariable Long id) {
    return service.findChamado(id);
  }

  @GetMapping("/meus")
  @Operation(summary = "Meus chamados", description = "SOLICITANTE; somente os próprios")
  public Page<ChamadoResponse> meus(@RequestParam(required = false) com.ifrn.calls.model.StatusChamado status,
                                    Pageable pageable) {
    return service.findMeus(status, pageable);
  }

  @GetMapping("/setor")
  @Operation(summary = "Chamados do setor", description = "TECNICO; somente o próprio setor")
  public Page<ChamadoResponse> doSetor(@RequestParam(required = false) com.ifrn.calls.model.StatusChamado status,
                                       Pageable pageable) {
    return service.findDoSetor(status, pageable);
  }

  @PatchMapping("/{id}/assumir")
  @Operation(summary = "Assumir chamado", description = "TECNICO do setor; chamado ABERTO")
  public ChamadoResponse assumir(@PathVariable Long id) {
    return service.assignChamado(id);
  }

  @PatchMapping("/{id}/resolver")
  @Operation(summary = "Resolver chamado", description = "TECNICO atribuído; solução obrigatória")
  public ChamadoResponse resolver(
    @PathVariable Long id,
    @Valid @RequestBody SolucaoRequest request
  ) {
    return service.resolveChamado(id, request);
  }

  @PatchMapping("/{id}/cancelar")
  @Operation(summary = "Cancelar chamado", description = "SOLICITANTE dono; chamado ABERTO")
  public ChamadoResponse cancelar(@PathVariable Long id) {
    return service.cancelChamado(id);
  }

  @PostMapping("/{id}/interacoes")
  @Operation(summary = "Adicionar interação", description = "SOLICITANTE dono ou TECNICO atribuído")
  public ResponseEntity<InteracaoResponse> interagir(
    @PathVariable Long id,
    @Valid @RequestBody InteracaoRequest request
  ) {
    return ResponseEntity.status(HttpStatus.CREATED).body(
      service.addInteracao(id, request)
    );
  }
}
