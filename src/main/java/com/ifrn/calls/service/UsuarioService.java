package com.ifrn.calls.service;

import com.ifrn.calls.api.request.UsuarioRequest;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    private final SetorRepository setorRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    public UsuarioService(SetorRepository setorRepository, UsuarioRepository usuarioRepository,
                          UsuarioMapper usuarioMapper) {
        this.setorRepository = setorRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioMapper = usuarioMapper;
    }

    @Transactional
    public UsuarioResponse saveUsuario(UsuarioRequest request, Long id) {
        Usuario usuario = id == null ? usuarioMapper.toEntity(request) : buscarUsuario(id);
        validarCadastro(request, id);
        if (id != null) {
            usuarioMapper.update(request, usuario);
        }
        usuario.setSetor(buscarSetor(request.setorId()));
        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public Page<UsuarioResponse> findUsuarios(String nome, TipoUsuario tipo, Long setorId,
                                               Pageable pageable) {
        return usuarioRepository.findByFilters(nome, tipo, setorId, pageable)
                .map(usuarioMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse findUsuario(Long id) {
        return usuarioMapper.toResponse(buscarUsuario(id));
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
    }

    private Setor buscarSetor(Long setorId) {
        if (setorId == null) {
            return null;
        }
        return setorRepository.findById(setorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Setor não encontrado"));
    }

    private void validarCadastro(UsuarioRequest request, Long id) {
        if (request.tipo() == TipoUsuario.TECNICO && request.setorId() == null) {
            throw new RegraNegocioException("Técnico deve pertencer a um setor");
        }
        boolean emailDuplicado = id == null
                ? usuarioRepository.existsByEmailIgnoreCase(request.email())
                : usuarioRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id);
        if (emailDuplicado) {
            throw new RegraNegocioException("Email já cadastrado");
        }
    }
}
