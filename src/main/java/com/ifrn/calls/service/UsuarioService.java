package com.ifrn.calls.service;

import com.ifrn.calls.api.request.TecnicoAtualizacaoRequest;
import com.ifrn.calls.api.request.TecnicoCadastroRequest;
import com.ifrn.calls.api.response.UsuarioResponse;
import com.ifrn.calls.exception.RecursoNaoEncontradoException;
import com.ifrn.calls.exception.RegraNegocioException;
import com.ifrn.calls.mapper.UsuarioMapper;
import com.ifrn.calls.model.Setor;
import com.ifrn.calls.model.TipoUsuario;
import com.ifrn.calls.model.Usuario;
import com.ifrn.calls.repository.SetorRepository;
import com.ifrn.calls.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    private final SetorRepository setorRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(SetorRepository setorRepository, UsuarioRepository usuarioRepository,
                          UsuarioMapper usuarioMapper, PasswordEncoder passwordEncoder) {
        this.setorRepository = setorRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioMapper = usuarioMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponse criarTecnico(TecnicoCadastroRequest request) {
        validarEmail(request.email(), null);
        Setor setor = buscarSetor(request.setorId());
        Usuario usuario = usuarioMapper.toEntity(request);
        usuario.setTipo(TipoUsuario.TECNICO);
        usuario.setSetor(setor);
        usuario.setAtivo(true);
        usuario.setSenha(passwordEncoder.encode(request.senha()));
        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse atualizarTecnico(Long id, TecnicoAtualizacaoRequest request) {
        Usuario usuario = buscarTecnico(id);
        validarEmail(request.email(), id);
        Setor setor = buscarSetor(request.setorId());
        usuarioMapper.update(request, usuario);
        usuario.setSetor(setor);
        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void desativarTecnico(Long id) {
        Usuario usuario = buscarTecnico(id);
        usuario.setAtivo(false);
        usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public Page<UsuarioResponse> findUsuarios(String nome, TipoUsuario tipo, Long setorId,
                                               Pageable pageable) {
        return usuarioRepository.findByFilters(nome, tipo, setorId, pageable)
                .map(usuarioMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse findUsuario(Long id) {
        return usuarioMapper.toResponse(usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado")));
    }

    private Usuario buscarTecnico(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Técnico não encontrado"));
        if (usuario.getTipo() != TipoUsuario.TECNICO) {
            throw new RegraNegocioException("Usuário não é técnico");
        }
        return usuario;
    }

    private Setor buscarSetor(Long id) {
        return setorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Setor não encontrado"));
    }

    private void validarEmail(String email, Long id) {
        boolean duplicado = id == null
                ? usuarioRepository.existsByEmailIgnoreCase(email)
                : usuarioRepository.existsByEmailIgnoreCaseAndIdNot(email, id);
        if (duplicado) {
            throw new RegraNegocioException("Email já cadastrado");
        }
    }
}
