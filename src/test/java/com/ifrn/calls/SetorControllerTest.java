package com.ifrn.calls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ifrn.calls.api.request.SetorRequest;
import com.ifrn.calls.api.response.SetorResponse;
import com.ifrn.calls.controller.SetorController;
import com.ifrn.calls.service.SetorService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class SetorControllerTest {
    @Test
    void deveCriarSetorComStatus201() {
        SetorService service = mock(SetorService.class);
        SetorController controller = new SetorController(service);
        SetorRequest request = new SetorRequest("Tecnologia", "COTIC");
        SetorResponse response = new SetorResponse(1L, "Tecnologia", "COTIC");
        when(service.saveSetor(request, null)).thenReturn(response);

        var result = controller.criar(request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getBody()).isEqualTo(response);
        verify(service).saveSetor(request, null);
    }
}
