package com.ifrn.calls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ifrn.calls.api.request.UsuarioRequest;
import com.ifrn.calls.api.response.UsuarioResponse;
import com.ifrn.calls.controller.UsuarioController;
import com.ifrn.calls.model.TipoUsuario;
import com.ifrn.calls.service.UsuarioService;
import org.junit.jupiter.api.Test;

class UsuarioControllerTest {
    @Test
    void deveAtualizarUsuario() {
        UsuarioService service = mock(UsuarioService.class);
        UsuarioController controller = new UsuarioController(service);
        UsuarioRequest request = new UsuarioRequest("Ana", "ana@ifrn.edu.br",
                "2026001", TipoUsuario.SOLICITANTE, null);
        UsuarioResponse response = new UsuarioResponse(1L, "Ana", "ana@ifrn.edu.br",
                "2026001", TipoUsuario.SOLICITANTE, null);
        when(service.saveUsuario(request, 1L)).thenReturn(response);

        var result = controller.atualizar(1L, request);

        assertThat(result).isEqualTo(response);
        verify(service).saveUsuario(request, 1L);
    }
}
