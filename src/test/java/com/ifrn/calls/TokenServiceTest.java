package com.ifrn.calls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ifrn.calls.config.JwtProperties;
import com.ifrn.calls.config.SecurityConfig;
import com.ifrn.calls.model.TipoUsuario;
import com.ifrn.calls.model.Usuario;
import com.ifrn.calls.service.TokenService;
import com.ifrn.calls.service.RevokedTokenService;
import java.nio.charset.StandardCharsets;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.security.oauth2.jwt.JwtException;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TokenServiceTest {
    @Test
    void tokenAssinadoContemEmailPerfilEExpiracao() {
        var key = new SecretKeySpec("chave-de-teste-com-mais-de-trinta-e-dois-bytes".getBytes(StandardCharsets.UTF_8),
                "HmacSHA256");
        var config = new SecurityConfig();
        var service = new TokenService(config.jwtEncoder(key), new JwtProperties("", 3600));
        var revokedTokens = mock(RevokedTokenService.class);
        Usuario usuario = new Usuario();
        usuario.setEmail("admin@ifrn.edu.br");
        usuario.setTipo(TipoUsuario.ADMIN);

        var firstToken = service.issue(usuario);
        var secondToken = service.issue(usuario);
        var jwt = config.jwtDecoder(key, revokedTokens).decode(firstToken);

        assertThat(firstToken).isNotEqualTo(secondToken);
        assertThat(jwt.getId()).isNotBlank();
        assertThat(jwt.getSubject()).isEqualTo("admin@ifrn.edu.br");
        assertThat(jwt.getClaimAsString("role")).isEqualTo("ADMIN");
        assertThat(jwt.getExpiresAt()).isAfter(jwt.getIssuedAt());
        assertThat(jwt.getAudience()).contains("calls-ifrn-api");
        var outraChave = new SecretKeySpec(
                "outra-chave-de-teste-com-mais-de-trinta-e-dois-bytes".getBytes(StandardCharsets.UTF_8),
                "HmacSHA256");
        assertThatThrownBy(() -> config.jwtDecoder(outraChave, revokedTokens).decode(firstToken))
                .isInstanceOf(JwtException.class);

        when(revokedTokens.isRevoked(firstToken)).thenReturn(true);
        assertThatThrownBy(() -> config.jwtDecoder(key, revokedTokens).decode(firstToken))
                .isInstanceOf(JwtException.class);
        config.jwtDecoder(key, revokedTokens).decode(secondToken);
    }
}
