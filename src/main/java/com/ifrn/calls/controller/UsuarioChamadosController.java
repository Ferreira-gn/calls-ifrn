package com.ifrn.calls.controller;

import com.ifrn.calls.api.response.ChamadoResponse;
import com.ifrn.calls.model.StatusChamado;
import com.ifrn.calls.service.ChamadoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuarios/{id}/chamados")
@Tag(name = "Chamados de usuário", description = "Consulta administrativa: ADMIN")
public class UsuarioChamadosController {

  private final ChamadoService service;

  public UsuarioChamadosController(ChamadoService service) {
    this.service = service;
  }

  @GetMapping
  public Page<ChamadoResponse> listar(
    @PathVariable Long id,
    @RequestParam(required = false) StatusChamado status,
    Pageable pageable
  ) {
    return service.findChamadosDoUsuario(id, status, pageable);
  }
}
