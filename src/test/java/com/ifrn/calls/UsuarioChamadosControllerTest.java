package com.ifrn.calls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.ifrn.calls.api.response.ChamadoResponse;
import com.ifrn.calls.controller.UsuarioChamadosController;
import com.ifrn.calls.model.StatusChamado;
import com.ifrn.calls.service.ChamadoService;

class UsuarioChamadosControllerTest {
    private ChamadoService service;
    private UsuarioChamadosController controller;

    @BeforeEach
    void setUp() {
        service = mock(ChamadoService.class);
        controller = new UsuarioChamadosController(service);
    }

    @Test
    void deveListarChamadosDoUsuarioComFiltroDeStatus() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<ChamadoResponse> response = new PageImpl<>(List.of(), pageable, 0);
        when(service.findChamadosDoUsuario(1L, StatusChamado.ABERTO, pageable))
                .thenReturn(response);

        Page<ChamadoResponse> result = controller.listar(
                1L, StatusChamado.ABERTO, pageable);

        assertThat(result).isEqualTo(response);
        verify(service).findChamadosDoUsuario(1L, StatusChamado.ABERTO, pageable);
    }
}
