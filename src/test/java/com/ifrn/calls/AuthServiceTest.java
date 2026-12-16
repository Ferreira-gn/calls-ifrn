package com.ifrn.calls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ifrn.calls.api.request.LoginRequest;
import com.ifrn.calls.api.request.RegistroRequest;
import com.ifrn.calls.mapper.UsuarioMapperImpl;
import com.ifrn.calls.model.TipoUsuario;
import com.ifrn.calls.model.Usuario;
import com.ifrn.calls.repository.UsuarioRepository;
import com.ifrn.calls.service.AuthService;
import com.ifrn.calls.service.TokenService;
import com.ifrn.calls.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock UsuarioRepository usuarios;
    @Mock PasswordEncoder encoder;
    @Mock AuthenticationManager manager;
    @Mock TokenService tokens;

    @Test
    void registroPublicoCriaSolicitanteComSenhaCodificadaSemExporHash() {
        AuthService service = new AuthService(usuarios, new UsuarioMapperImpl(), encoder, manager, tokens);
        when(encoder.encode("Senha@123")).thenReturn("hash-bcrypt");
        when(usuarios.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.registrar(new RegistroRequest("Ana", "ana@ifrn.edu.br", "1", "Senha@123"));

        assertThat(response.tipo()).isEqualTo(TipoUsuario.SOLICITANTE);
        assertThat(response.toString()).doesNotContain("Senha@123", "hash-bcrypt");
        var captor = org.mockito.ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(captor.capture());
        assertThat(captor.getValue().getSenha()).isEqualTo("hash-bcrypt");
        assertThat(captor.getValue().isAtivo()).isTrue();
    }

    @Test
    void loginRecusaSenhaInvalida() {
        AuthService service = new AuthService(usuarios, new UsuarioMapperImpl(), encoder, manager, tokens);
        var request = new LoginRequest("ana@ifrn.edu.br", "errada");
        when(manager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> service.login(request)).isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void registroRecusaEmailDuplicado() {
        AuthService service = new AuthService(usuarios, new UsuarioMapperImpl(), encoder, manager, tokens);
        when(usuarios.existsByEmailIgnoreCase("ana@ifrn.edu.br")).thenReturn(true);

        assertThatThrownBy(() -> service.registrar(
                new RegistroRequest("Ana", "ana@ifrn.edu.br", "1", "Senha@123")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Email já cadastrado");
    }
}
