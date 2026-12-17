package com.ifrn.calls.config;

import com.ifrn.calls.model.Usuario;
import com.ifrn.calls.service.UsuarioDetailsService;
import com.ifrn.calls.service.RevokedTokenService;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.DispatcherType;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

  @Bean
  SecurityFilterChain securityFilterChain(
    HttpSecurity http,
    UsuarioDetailsService users
  ) throws Exception {
    return http
      .csrf(csrf -> csrf.disable())
      .sessionManagement(session ->
        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
      )
      .authorizeHttpRequests(authorize ->
        authorize
          .dispatcherTypeMatchers(DispatcherType.ERROR)
          .permitAll()
          .requestMatchers(HttpMethod.POST, "/auth/registrar", "/auth/login")
          .permitAll()
          .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**")
          .permitAll()
          .requestMatchers("/setores/**", "/categorias/**", "/usuarios/**")
          .hasRole("ADMIN")
          .requestMatchers(HttpMethod.GET, "/chamados/meus")
          .hasRole("SOLICITANTE")
          .requestMatchers(HttpMethod.GET, "/chamados/setor")
          .hasRole("TECNICO")
          .requestMatchers(HttpMethod.POST, "/chamados")
          .hasRole("SOLICITANTE")
          .requestMatchers(HttpMethod.GET, "/chamados")
          .hasRole("ADMIN")
          .requestMatchers(
            HttpMethod.PATCH,
            "/chamados/*/assumir",
            "/chamados/*/resolver"
          )
          .hasRole("TECNICO")
          .requestMatchers(HttpMethod.PATCH, "/chamados/*/cancelar")
          .hasRole("SOLICITANTE")
          .requestMatchers(HttpMethod.POST, "/chamados/*/interacoes")
          .hasAnyRole("SOLICITANTE", "TECNICO")
          .anyRequest()
          .authenticated()
      )
      .oauth2ResourceServer(oauth ->
        oauth.jwt(jwt ->
          jwt.jwtAuthenticationConverter(token -> {
            Usuario usuario;
            try {
              usuario = (Usuario) users.loadUserByUsername(token.getSubject());
            } catch (
              org.springframework.security.core.userdetails.UsernameNotFoundException ex
            ) {
              throw new OAuth2AuthenticationException(
                new OAuth2Error("invalid_token")
              );
            }
            if (
              !usuario.isAtivo() ||
              !usuario.getTipo().name().equals(token.getClaimAsString("role"))
            ) {
              throw new OAuth2AuthenticationException(
                new OAuth2Error("invalid_token")
              );
            }
            return new JwtAuthenticationToken(
              token,
              usuario.getAuthorities(),
              usuario.getUsername()
            );
          })
        )
      )
      .exceptionHandling(ex ->
        ex
          .authenticationEntryPoint((request, response, error) ->
            writeError(request, response, 401)
          )
          .accessDeniedHandler((request, response, error) ->
            writeError(request, response, 403)
          )
      )
      .build();
  }

  private static void writeError(
    jakarta.servlet.http.HttpServletRequest request,
    jakarta.servlet.http.HttpServletResponse response,
    int status
  ) throws java.io.IOException {
    response.setStatus(status);
    response.setContentType("application/json;charset=UTF-8");
    String message =
      status == 401
        ? "Autenticação obrigatória ou token inválido"
        : "Acesso negado";
    response
      .getWriter()
      .write(
        "{\"timestamp\":\"" +
          LocalDateTime.now() +
          "\",\"status\":" +
          status +
          ",\"mensagem\":\"" +
          message +
          "\",\"caminho\":\"" + escapeJson(request.getRequestURI()) + "\"}"
      );
  }

  private static String escapeJson(String text) {
    StringBuilder escaped = new StringBuilder();
    for (int index = 0; index < text.length(); index++) {
      char character = text.charAt(index);
      if (character == '"' || character == '\\') {
        escaped.append('\\');
      }
      if (character < 0x20) {
        escaped.append(String.format("\\u%04x", (int) character));
      } else {
        escaped.append(character);
      }
    }
    return escaped.toString();
  }

  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  AuthenticationManager authenticationManager(
    UserDetailsService users,
    PasswordEncoder encoder
  ) {
    DaoAuthenticationProvider provider = new DaoAuthenticationProvider(users);
    provider.setPasswordEncoder(encoder);
    return new ProviderManager(provider);
  }

  @Bean
  SecretKey jwtKey(JwtProperties properties) {
    byte[] bytes;
    if (properties.secret() == null || properties.secret().isBlank()) {
      bytes = new byte[32];
      new SecureRandom().nextBytes(bytes);
    } else {
      bytes = properties.secret().getBytes(StandardCharsets.UTF_8);
      if (bytes.length < 32) {
        throw new IllegalArgumentException(
          "JWT_SECRET deve conter pelo menos 32 bytes UTF-8"
        );
      }
    }
    return new SecretKeySpec(bytes, "HmacSHA256");
  }

  @Bean
  public JwtEncoder jwtEncoder(SecretKey key) {
    return new NimbusJwtEncoder(new ImmutableSecret<>(key));
  }

  @Bean
  public JwtDecoder jwtDecoder(SecretKey key, RevokedTokenService revokedTokens) {
    NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key)
      .macAlgorithm(MacAlgorithm.HS256)
      .build();
    OAuth2TokenValidator<Jwt> defaults = JwtValidators.createDefaultWithIssuer(
      "calls-ifrn"
    );
    decoder.setJwtValidator(jwt -> {
      OAuth2TokenValidatorResult result = defaults.validate(jwt);
      if (result.hasErrors()) {
        return result;
      }
      return jwt.getAudience().contains("calls-ifrn-api") &&
        jwt.getClaimAsString("role") != null &&
        !revokedTokens.isRevoked(jwt.getTokenValue())
        ? OAuth2TokenValidatorResult.success()
        : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
    });
    return decoder;
  }
}
