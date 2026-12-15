package com.ifrn.calls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ifrn.calls.api.request.CategoriaRequest;
import com.ifrn.calls.api.response.CategoriaResponse;
import com.ifrn.calls.api.request.SetorRequest;
import com.ifrn.calls.api.response.SetorResponse;
import com.ifrn.calls.api.request.UsuarioRequest;
import com.ifrn.calls.api.response.UsuarioResponse;
import com.ifrn.calls.controller.CadastrosController;
import com.ifrn.calls.model.TipoUsuario;
import com.ifrn.calls.service.CategoriaService;
import com.ifrn.calls.service.SetorService;
import com.ifrn.calls.service.UsuarioService;

class CadastrosControllerTest {
    private SetorService setorService;
    private CategoriaService categoriaService;
    private UsuarioService usuarioService;

    private CadastrosController controller;

    @BeforeEach
    void setUp() {
        setorService = org.mockito.Mockito.mock(SetorService.class);
        categoriaService = org.mockito.Mockito.mock(CategoriaService.class);
        usuarioService = org.mockito.Mockito.mock(UsuarioService.class);
        controller = new CadastrosController(setorService, categoriaService, usuarioService);
    }

    @Test
    void deveCriarSetorComStatus201() {
        SetorRequest request = new SetorRequest("Tecnologia", "COTIC");
        SetorResponse response = new SetorResponse(1L, "Tecnologia", "COTIC");
        when(setorService.saveSetor(request, null)).thenReturn(response);

        ResponseEntity<SetorResponse> result = controller.criarSetor(request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getBody()).isEqualTo(response);
        verify(setorService).saveSetor(request, null);
    }

    @Test
    void deveListarCategoriasDoSetor() {
        Page<CategoriaResponse> response = new PageImpl<>(
                java.util.List.of(new CategoriaResponse(1L, "Rede", "Wi-Fi", 2L)),
                PageRequest.of(0, 10), 1);
        when(categoriaService.findCategorias(null, 2L, PageRequest.of(0, 10))).thenReturn(response);

        Page<CategoriaResponse> result = controller.listarCategoriasDoSetor(
                2L, PageRequest.of(0, 10));

        assertThat(result).isEqualTo(response);
        verify(categoriaService).findCategorias(null, 2L, PageRequest.of(0, 10));
    }

    @Test
    void deveAtualizarUsuario() {
        UsuarioRequest request = new UsuarioRequest(
                "Ana", "ana@ifrn.edu.br", "2026001", TipoUsuario.SOLICITANTE, null);
        UsuarioResponse response = new UsuarioResponse(
                1L, "Ana", "ana@ifrn.edu.br", "2026001", TipoUsuario.SOLICITANTE, null);
        when(usuarioService.saveUsuario(request, 1L)).thenReturn(response);

        UsuarioResponse result = controller.atualizarUsuario(1L, request);

        assertThat(result).isEqualTo(response);
        verify(usuarioService).saveUsuario(request, 1L);
    }
}
