package com.ifrn.calls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ifrn.calls.api.response.CategoriaResponse;
import com.ifrn.calls.controller.CategoriaController;
import com.ifrn.calls.service.CategoriaService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

class CategoriaControllerTest {
    @Test
    void deveListarCategoriasDoSetor() {
        CategoriaService service = mock(CategoriaService.class);
        CategoriaController controller = new CategoriaController(service);
        PageRequest pageable = PageRequest.of(0, 10);
        var response = new PageImpl<>(List.of(new CategoriaResponse(1L, "Rede", "Wi-Fi", 2L)),
                pageable, 1);
        when(service.findCategorias(null, 2L, pageable)).thenReturn(response);

        var result = controller.listarDoSetor(2L, pageable);

        assertThat(result).isEqualTo(response);
        verify(service).findCategorias(null, 2L, pageable);
    }
}
