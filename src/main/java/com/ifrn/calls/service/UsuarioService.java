package com.ifrn.calls.service;

import static com.ifrn.calls.service.ServiceSupport.page;
import static com.ifrn.calls.service.ServiceSupport.required;

import com.ifrn.calls.api.request.UsuarioRequest;
import com.ifrn.calls.api.response.PageResponse;
import com.ifrn.calls.api.response.UsuarioResponse;
import com.ifrn.calls.exception.RegraNegocioException;
import com.ifrn.calls.model.TipoUsuario;
import com.ifrn.calls.model.Usuario;
import com.ifrn.calls.repository.SetorRepository;
import com.ifrn.calls.repository.UsuarioRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

  private final SetorRepository setorRepository;
  private final UsuarioRepository usuarioRepository;

  public UsuarioService(SetorRepository setorRepository, UsuarioRepository usuarioRepository) {
    this.setorRepository = setorRepository;
    this.usuarioRepository = usuarioRepository;
  }

  @Transactional
  public UsuarioResponse saveUsuario(UsuarioRequest request, Long id) {
    boolean duplicate =
      id == null
        ? usuarioRepository.existsByEmailIgnoreCase(request.email())
        : usuarioRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id);

    if (duplicate) {
      throw new RegraNegocioException("Email já cadastrado");
    }

    if (request.tipo() == TipoUsuario.TECNICO && request.setorId() == null) {
      throw new RegraNegocioException("Técnico deve pertencer a um setor");
    }

    Usuario usuario =
      id == null ? new Usuario() : required(usuarioRepository.findById(id), "Usuário");
    usuario.setNome(request.nome());
    usuario.setEmail(request.email());
    usuario.setMatricula(request.matricula());
    usuario.setTipo(request.tipo());
    usuario.setSetor(
      request.setorId() == null
        ? null
        : required(setorRepository.findById(request.setorId()), "Setor")
    );
    return toResponse(usuarioRepository.save(usuario));
  }

  private UsuarioResponse toResponse(Usuario usuario) {
    return new UsuarioResponse(
      usuario.getId(),
      usuario.getNome(),
      usuario.getEmail(),
      usuario.getMatricula(),
      usuario.getTipo(),
      usuario.getSetor() == null ? null : usuario.getSetor().getId()
    );
  }

  @Transactional(readOnly = true)
  public PageResponse<UsuarioResponse> findUsuarios(
    String nome,
    TipoUsuario tipo,
    Long setorId,
    Pageable pageable
  ) {
    return page(
      usuarioRepository
        .findAll((root, query, cb) -> {
          var predicate = cb.conjunction();
          if (nome != null) {
            predicate = cb.and(
              predicate,
              cb.like(
                cb.lower(root.get("nome")),
                "%" + nome.toLowerCase() + "%"
              )
            );
          }
          if (tipo != null) {
            predicate = cb.and(predicate, cb.equal(root.get("tipo"), tipo));
          }
          if (setorId != null) {
            predicate = cb.and(
              predicate,
              cb.equal(root.get("setor").get("id"), setorId)
            );
          }
          return predicate;
        }, pageable)
        .map(this::toResponse)
    );
  }

  @Transactional(readOnly = true)
  public UsuarioResponse findUsuario(Long id) {
    return toResponse(required(usuarioRepository.findById(id), "Usuário"));
  }
}
