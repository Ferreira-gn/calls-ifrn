package com.ifrn.calls.controller;

import com.ifrn.calls.api.request.AcaoRequest;
import com.ifrn.calls.api.request.ChamadoRequest;
import com.ifrn.calls.api.request.ChamadoFiltro;
import com.ifrn.calls.api.request.InteracaoRequest;
import com.ifrn.calls.api.response.ChamadoResponse;
import com.ifrn.calls.api.response.InteracaoResponse;
import com.ifrn.calls.service.ChamadoService;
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
import org.springdoc.core.annotations.ParameterObject;

@RestController
@RequestMapping("/chamados")
public class ChamadosController {

  private final ChamadoService service;

  public ChamadosController(ChamadoService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<ChamadoResponse> abrir(
    @Valid @RequestBody ChamadoRequest request
  ) {
    return ResponseEntity.status(HttpStatus.CREATED).body(
      service.openChamado(request)
    );
  }

  @GetMapping
  public Page<ChamadoResponse> listar(
    @ParameterObject @ModelAttribute ChamadoFiltro filtro,
    Pageable pageable
  ) {
    return service.findChamados(filtro, pageable);
  }

  @GetMapping("/{id}")
  public ChamadoResponse buscar(@PathVariable Long id) {
    return service.findChamado(id);
  }

  @PatchMapping("/{id}/assumir")
  public ChamadoResponse assumir(
    @PathVariable Long id,
    @Valid @RequestBody AcaoRequest request
  ) {
    return service.assignChamado(id, request.usuarioId());
  }

  @PatchMapping("/{id}/resolver")
  public ChamadoResponse resolver(
    @PathVariable Long id,
    @Valid @RequestBody AcaoRequest request
  ) {
    return service.resolveChamado(id, request);
  }

  @PatchMapping("/{id}/cancelar")
  public ChamadoResponse cancelar(
    @PathVariable Long id,
    @Valid @RequestBody AcaoRequest request
  ) {
    return service.cancelChamado(id, request.usuarioId());
  }

  @PostMapping("/{id}/interacoes")
  public ResponseEntity<InteracaoResponse> interagir(
    @PathVariable Long id,
    @Valid @RequestBody InteracaoRequest request
  ) {
    return ResponseEntity.status(HttpStatus.CREATED).body(
      service.addInteracao(id, request)
    );
  }
}
