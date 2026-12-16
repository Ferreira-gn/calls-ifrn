package com.ifrn.calls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ifrn.calls.api.request.TecnicoAtualizacaoRequest;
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
        TecnicoAtualizacaoRequest request = new TecnicoAtualizacaoRequest("Carlos", "carlos@ifrn.edu.br",
                "2026001", 10L);
        UsuarioResponse response = new UsuarioResponse(1L, "Carlos", "carlos@ifrn.edu.br",
                "2026001", TipoUsuario.TECNICO, 10L);
        when(service.atualizarTecnico(1L, request)).thenReturn(response);

        var result = controller.atualizarTecnico(1L, request);

        assertThat(result).isEqualTo(response);
        verify(service).atualizarTecnico(1L, request);
    }
}
