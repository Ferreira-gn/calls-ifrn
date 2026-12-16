package com.ifrn.calls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.ifrn.calls.api.request.AcaoRequest;
import com.ifrn.calls.api.request.ChamadoRequest;
import com.ifrn.calls.api.request.ChamadoFiltro;
import com.ifrn.calls.api.response.ChamadoResponse;
import com.ifrn.calls.api.request.InteracaoRequest;
import com.ifrn.calls.api.response.InteracaoResponse;
import com.ifrn.calls.controller.ChamadosController;
import com.ifrn.calls.model.Prioridade;
import com.ifrn.calls.model.StatusChamado;
import com.ifrn.calls.service.ChamadoService;

class ChamadosControllerTest {
    private ChamadoService service;

    private ChamadosController controller;
    private ChamadoResponse chamado;

    @BeforeEach
    void setUp() {
        service = Mockito.mock(ChamadoService.class);
        controller = new ChamadosController(service);
        chamado = new ChamadoResponse(1L, "Wi-Fi", "Sem conexão", "Lab 1",
                Prioridade.MEDIA, StatusChamado.ABERTO, LocalDateTime.now(), null,
                null, 10L, 20L, 30L, null, List.of());
    }

    @Test
    void deveAbrirChamadoComStatus201() {
        ChamadoRequest request = new ChamadoRequest(
                "Wi-Fi", "Sem conexão", "Lab 1", null, 20L, 10L);
        when(service.openChamado(request)).thenReturn(chamado);

        ResponseEntity<ChamadoResponse> result = controller.abrir(request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getBody()).isEqualTo(chamado);
        verify(service).openChamado(request);
    }

    @Test
    void deveDelegarAtribuicaoDoChamado() {
        when(service.assignChamado(1L, 2L)).thenReturn(chamado);

        ChamadoResponse result = controller.assumir(1L, new AcaoRequest(2L, null));

        assertThat(result).isEqualTo(chamado);
        verify(service).assignChamado(1L, 2L);
    }

    @Test
    void deveDelegarResolucaoDoChamado() {
        AcaoRequest request = new AcaoRequest(2L, "Roteador reiniciado");
        when(service.resolveChamado(1L, request)).thenReturn(chamado);

        ChamadoResponse result = controller.resolver(1L, request);

        assertThat(result).isEqualTo(chamado);
        verify(service).resolveChamado(1L, request);
    }

    @Test
    void deveRegistrarInteracaoComStatus201() {
        InteracaoRequest request = new InteracaoRequest("Iniciando análise", 2L);
        InteracaoResponse response = new InteracaoResponse(
                5L, "Iniciando análise", LocalDateTime.now(), 2L, "Técnico");
        when(service.addInteracao(1L, request)).thenReturn(response);

        ResponseEntity<InteracaoResponse> result = controller.interagir(1L, request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getBody()).isEqualTo(response);
        verify(service).addInteracao(1L, request);
    }

    @Test
    void deveListarChamadosComFiltrosEPaginacao() {
        PageRequest pageable = PageRequest.of(0, 10);
        ChamadoFiltro filtro = new ChamadoFiltro(StatusChamado.ABERTO, Prioridade.MEDIA,
                30L, 20L, 10L, 2L, null, null);
        Page<ChamadoResponse> response = new PageImpl<>(List.of(chamado), pageable, 1);
        when(service.findChamados(filtro, pageable)).thenReturn(response);

        Page<ChamadoResponse> result = controller.listar(filtro, pageable);

        assertThat(result).isEqualTo(response);
        verify(service).findChamados(filtro, pageable);
    }

    @Test
    void deveVincularFiltrosDaUrlAoObjetoDeConsulta() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();

        mvc.perform(get("/chamados").param("status", "ABERTO")
                .param("setorId", "30").param("page", "0").param("size", "10"))
                .andExpect(status().isOk());

        verify(service).findChamados(eq(new ChamadoFiltro(StatusChamado.ABERTO, null,
                30L, null, null, null, null, null)), any(PageRequest.class));
    }
}
