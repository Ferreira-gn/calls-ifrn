package com.ifrn.calls.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ifrn.calls.api.response.ChamadoResponse;
import com.ifrn.calls.api.response.PageResponse;
import com.ifrn.calls.model.StatusChamado;
import com.ifrn.calls.service.CrudService;

@RestController
@RequestMapping("/usuarios/{id}/chamados")
public class UsuarioChamadosController {
    private final CrudService service;

    public UsuarioChamadosController(CrudService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<ChamadoResponse> listar(@PathVariable Long id,
                                                @RequestParam(required = false) StatusChamado status,
                                                Pageable pageable) {
        return service.findChamadosDoUsuario(id, status, pageable);
    }
}
