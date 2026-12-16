package com.ifrn.calls;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ifrn.calls.api.request.SetorRequest;
import com.ifrn.calls.exception.RecursoNaoEncontradoException;
import com.ifrn.calls.mapper.SetorMapperImpl;
import com.ifrn.calls.repository.CategoriaRepository;
import com.ifrn.calls.repository.SetorRepository;
import com.ifrn.calls.repository.UsuarioRepository;
import com.ifrn.calls.service.SetorService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SetorServiceTest {
    @Test
    void deveInformarRecursoInexistenteAntesDeValidarSigla() {
        SetorRepository setorRepository = mock(SetorRepository.class);
        SetorService service = new SetorService(setorRepository, mock(CategoriaRepository.class),
                mock(UsuarioRepository.class),
                new SetorMapperImpl());
        when(setorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.saveSetor(new SetorRequest("Tecnologia", "COTIC"), 99L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessage("Setor não encontrado");
        verify(setorRepository).findById(99L);
    }
}
