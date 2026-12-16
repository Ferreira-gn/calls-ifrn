package com.ifrn.calls.service;

import com.ifrn.calls.api.request.LoginRequest;
import com.ifrn.calls.api.request.RegistroRequest;
import com.ifrn.calls.api.response.TokenResponse;
import com.ifrn.calls.api.response.UsuarioResponse;
import com.ifrn.calls.exception.RegraNegocioException;
import com.ifrn.calls.mapper.UsuarioMapper;
import com.ifrn.calls.model.TipoUsuario;
import com.ifrn.calls.model.Usuario;
import com.ifrn.calls.repository.UsuarioRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AuthService(UsuarioRepository usuarioRepository, UsuarioMapper usuarioMapper,
                       PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
                       TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioMapper = usuarioMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @Transactional
    public UsuarioResponse registrar(RegistroRequest request) {
        if (usuarioRepository.existsByEmailIgnoreCase(request.email())) {
            throw new RegraNegocioException("Email já cadastrado");
        }
        Usuario usuario = usuarioMapper.toEntity(request);
        usuario.setTipo(TipoUsuario.SOLICITANTE);
        usuario.setAtivo(true);
        usuario.setSenha(passwordEncoder.encode(request.senha()));
        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    public TokenResponse login(LoginRequest request) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.senha()));
        Usuario usuario = (Usuario) authentication.getPrincipal();
        return new TokenResponse(tokenService.issue(usuario), "Bearer");
    }
}
