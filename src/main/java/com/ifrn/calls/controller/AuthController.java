package com.ifrn.calls.controller;

import com.ifrn.calls.api.request.LoginRequest;
import com.ifrn.calls.api.request.RegistroRequest;
import com.ifrn.calls.api.response.TokenResponse;
import com.ifrn.calls.api.response.UsuarioResponse;
import com.ifrn.calls.service.AuthService;
import com.ifrn.calls.service.RevokedTokenService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@SecurityRequirements
@Tag(name = "Autenticação", description = "Registro e login públicos")
public class AuthController {
    private final AuthService service;
    private final RevokedTokenService revokedTokens;

    public AuthController(AuthService service, RevokedTokenService revokedTokens) {
        this.service = service;
        this.revokedTokens = revokedTokens;
    }

    @PostMapping("/registrar")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(request));
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

    @PostMapping("/logout")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal Jwt jwt) {
        revokedTokens.revoke(jwt);
    }
}
