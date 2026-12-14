package com.ifrn.calls.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ifrn.calls.api.request.AcaoRequest;
import com.ifrn.calls.api.request.CategoriaRequest;
import com.ifrn.calls.api.response.CategoriaResponse;
import com.ifrn.calls.api.request.ChamadoRequest;
import com.ifrn.calls.api.response.ChamadoResponse;
import com.ifrn.calls.api.request.InteracaoRequest;
import com.ifrn.calls.api.response.InteracaoResponse;
import com.ifrn.calls.api.response.PageResponse;
import com.ifrn.calls.api.request.SetorRequest;
import com.ifrn.calls.api.response.SetorResponse;
import com.ifrn.calls.api.request.UsuarioRequest;
import com.ifrn.calls.api.response.UsuarioResponse;
import com.ifrn.calls.exception.RecursoNaoEncontradoException;
import com.ifrn.calls.exception.RegraNegocioException;
import com.ifrn.calls.model.Categoria;
import com.ifrn.calls.model.Chamado;
import com.ifrn.calls.model.Interacao;
import com.ifrn.calls.model.Prioridade;
import com.ifrn.calls.model.Setor;
import com.ifrn.calls.model.StatusChamado;
import com.ifrn.calls.model.TipoUsuario;
import com.ifrn.calls.model.Usuario;
import com.ifrn.calls.repository.CategoriaRepository;
import com.ifrn.calls.repository.ChamadoRepository;
import com.ifrn.calls.repository.InteracaoRepository;
import com.ifrn.calls.repository.SetorRepository;
import com.ifrn.calls.repository.UsuarioRepository;

@Service
public class CrudService {
    private final SetorRepository setores;
    private final CategoriaRepository categorias;
    private final UsuarioRepository usuarios;
    private final ChamadoRepository chamados;
    private final InteracaoRepository interacoes;

    public CrudService(SetorRepository setores, CategoriaRepository categorias,
                       UsuarioRepository usuarios, ChamadoRepository chamados,
                       InteracaoRepository interacoes) {
        this.setores = setores;
        this.categorias = categorias;
        this.usuarios = usuarios;
        this.chamados = chamados;
        this.interacoes = interacoes;
    }

    private <T> T required(Optional<T> value, String resource) {
        return value.orElseThrow(() -> new RecursoNaoEncontradoException(
                resource + " não encontrado"));
    }

    private <T> PageResponse<T> page(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }

    @Transactional
    public SetorResponse saveSetor(SetorRequest request, Long id) {
        Setor setor = id == null ? new Setor() : required(setores.findById(id), "Setor");
        boolean duplicate = id == null
                ? setores.existsBySiglaIgnoreCase(request.sigla())
                : setores.existsBySiglaIgnoreCaseAndIdNot(request.sigla(), id);
        if (duplicate) {
            throw new RegraNegocioException("Sigla já cadastrada");
        }
        setor.setNome(request.nome());
        setor.setSigla(request.sigla());
        setor = setores.save(setor);
        return new SetorResponse(setor.getId(), setor.getNome(), setor.getSigla());
    }

    @Transactional(readOnly = true)
    public PageResponse<SetorResponse> findSetores(String nome, Pageable pageable) {
        return page(setores.findAll((root, query, cb) -> nome == null ? null
                : cb.like(cb.lower(root.get("nome")), "%" + nome.toLowerCase() + "%"), pageable)
                .map(setor -> new SetorResponse(setor.getId(), setor.getNome(), setor.getSigla())));
    }

    @Transactional(readOnly = true)
    public SetorResponse findSetor(Long id) {
        Setor setor = required(setores.findById(id), "Setor");
        return new SetorResponse(setor.getId(), setor.getNome(), setor.getSigla());
    }

    @Transactional
    public void deleteSetor(Long id) {
        if (!setores.existsById(id)) {
            throw new RecursoNaoEncontradoException("Setor não encontrado");
        }
        if (categorias.count((root, query, cb) ->
                cb.equal(root.get("setor").get("id"), id)) > 0) {
            throw new RegraNegocioException("Setor possui categorias vinculadas");
        }
        setores.deleteById(id);
    }

    @Transactional
    public CategoriaResponse saveCategoria(CategoriaRequest request, Long id) {
        Setor setor = required(setores.findById(request.setorId()), "Setor");
        Categoria categoria = id == null ? new Categoria()
                : required(categorias.findById(id), "Categoria");
        categoria.setNome(request.nome());
        categoria.setDescricao(request.descricao());
        categoria.setSetor(setor);
        categoria = categorias.save(categoria);
        return new CategoriaResponse(categoria.getId(), categoria.getNome(),
                categoria.getDescricao(), setor.getId());
    }

    @Transactional(readOnly = true)
    public PageResponse<CategoriaResponse> findCategorias(String nome, Long setorId,
                                                            Pageable pageable) {
        return page(categorias.findAll((root, query, cb) -> {
            var predicate = cb.conjunction();
            if (nome != null) {
                predicate = cb.and(predicate,
                        cb.like(cb.lower(root.get("nome")), "%" + nome.toLowerCase() + "%"));
            }
            if (setorId != null) {
                predicate = cb.and(predicate,
                        cb.equal(root.get("setor").get("id"), setorId));
            }
            return predicate;
        }, pageable).map(categoria -> new CategoriaResponse(categoria.getId(), categoria.getNome(),
                categoria.getDescricao(), categoria.getSetor().getId())));
    }

    @Transactional(readOnly = true)
    public CategoriaResponse findCategoria(Long id) {
        Categoria categoria = required(categorias.findById(id), "Categoria");
        return new CategoriaResponse(categoria.getId(), categoria.getNome(),
                categoria.getDescricao(), categoria.getSetor().getId());
    }

    @Transactional
    public void deleteCategoria(Long id) {
        if (!categorias.existsById(id)) {
            throw new RecursoNaoEncontradoException("Categoria não encontrada");
        }
        if (chamados.existsByCategoriaId(id)) {
            throw new RegraNegocioException("Categoria possui chamados vinculados");
        }
        categorias.deleteById(id);
    }

    @Transactional
    public UsuarioResponse saveUsuario(UsuarioRequest request, Long id) {
        boolean duplicate = id == null
                ? usuarios.existsByEmailIgnoreCase(request.email())
                : usuarios.existsByEmailIgnoreCaseAndIdNot(request.email(), id);
        if (duplicate) {
            throw new RegraNegocioException("Email já cadastrado");
        }
        if (request.tipo() == TipoUsuario.TECNICO && request.setorId() == null) {
            throw new RegraNegocioException("Técnico deve pertencer a um setor");
        }
        Usuario usuario = id == null ? new Usuario()
                : required(usuarios.findById(id), "Usuário");
        usuario.setNome(request.nome());
        usuario.setEmail(request.email());
        usuario.setMatricula(request.matricula());
        usuario.setTipo(request.tipo());
        usuario.setSetor(request.setorId() == null ? null
                : required(setores.findById(request.setorId()), "Setor"));
        return toResponse(usuarios.save(usuario));
    }

    private UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getMatricula(), usuario.getTipo(),
                usuario.getSetor() == null ? null : usuario.getSetor().getId());
    }

    @Transactional(readOnly = true)
    public PageResponse<UsuarioResponse> findUsuarios(String nome, TipoUsuario tipo,
                                                       Long setorId, Pageable pageable) {
        return page(usuarios.findAll((root, query, cb) -> {
            var predicate = cb.conjunction();
            if (nome != null) {
                predicate = cb.and(predicate,
                        cb.like(cb.lower(root.get("nome")), "%" + nome.toLowerCase() + "%"));
            }
            if (tipo != null) {
                predicate = cb.and(predicate, cb.equal(root.get("tipo"), tipo));
            }
            if (setorId != null) {
                predicate = cb.and(predicate,
                        cb.equal(root.get("setor").get("id"), setorId));
            }
            return predicate;
        }, pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse findUsuario(Long id) {
        return toResponse(required(usuarios.findById(id), "Usuário"));
    }

    @Transactional
    public ChamadoResponse openChamado(ChamadoRequest request) {
        Usuario solicitante = required(usuarios.findById(request.solicitanteId()), "Usuário");
        if (solicitante.getTipo() != TipoUsuario.SOLICITANTE) {
            throw new RegraNegocioException("Apenas solicitantes podem abrir chamados");
        }
        Chamado chamado = new Chamado();
        chamado.setTitulo(request.titulo());
        chamado.setDescricao(request.descricao());
        chamado.setLocal(request.local());
        chamado.setPrioridade(request.prioridade() == null ? Prioridade.MEDIA : request.prioridade());
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setDataAbertura(LocalDateTime.now());
        chamado.setSolicitante(solicitante);
        chamado.setCategoria(required(categorias.findById(request.categoriaId()), "Categoria"));
        return toResponse(chamados.save(chamado));
    }

    @Transactional
    public ChamadoResponse assignChamado(Long id, Long usuarioId) {
        Chamado chamado = getChamadoEntity(id);
        Usuario tecnico = required(usuarios.findById(usuarioId), "Usuário");
        if (tecnico.getTipo() != TipoUsuario.TECNICO || tecnico.getSetor() == null
                || !tecnico.getSetor().getId().equals(chamado.getCategoria().getSetor().getId())) {
            throw new RegraNegocioException("Técnico não pertence ao setor da categoria");
        }
        if (chamado.getStatus() != StatusChamado.ABERTO) {
            throw new RegraNegocioException("Chamado não está aberto");
        }
        chamado.setTecnico(tecnico);
        chamado.setStatus(StatusChamado.EM_ATENDIMENTO);
        return toResponse(chamado);
    }

    @Transactional
    public ChamadoResponse resolveChamado(Long id, AcaoRequest request) {
        Chamado chamado = getChamadoEntity(id);
        if (chamado.getStatus() != StatusChamado.EM_ATENDIMENTO
                || chamado.getTecnico() == null
                || !chamado.getTecnico().getId().equals(request.usuarioId())) {
            throw new RegraNegocioException("Somente o técnico atribuído pode resolver");
        }
        if (request.solucao() == null || request.solucao().isBlank()) {
            throw new RegraNegocioException("Solução é obrigatória");
        }
        chamado.setSolucao(request.solucao());
        chamado.setStatus(StatusChamado.RESOLVIDO);
        chamado.setDataFechamento(LocalDateTime.now());
        return toResponse(chamado);
    }

    @Transactional
    public ChamadoResponse cancelChamado(Long id, Long usuarioId) {
        Chamado chamado = getChamadoEntity(id);
        if (chamado.getStatus() != StatusChamado.ABERTO
                || !chamado.getSolicitante().getId().equals(usuarioId)) {
            throw new RegraNegocioException("Somente o solicitante pode cancelar chamado aberto");
        }
        chamado.setStatus(StatusChamado.CANCELADO);
        chamado.setDataFechamento(LocalDateTime.now());
        return toResponse(chamado);
    }

    private Chamado getChamadoEntity(Long id) {
        return required(chamados.findById(id), "Chamado");
    }

    @Transactional(readOnly = true)
    public ChamadoResponse findChamado(Long id) {
        return toResponse(getChamadoEntity(id));
    }

    @Transactional
    public InteracaoResponse addInteracao(Long id, InteracaoRequest request) {
        Chamado chamado = getChamadoEntity(id);
        Usuario autor = required(usuarios.findById(request.autorId()), "Usuário");
        if (chamado.getStatus() == StatusChamado.RESOLVIDO
                || chamado.getStatus() == StatusChamado.CANCELADO) {
            throw new RegraNegocioException("Chamado encerrado não aceita interações");
        }
        boolean solicitante = autor.getId().equals(chamado.getSolicitante().getId());
        boolean tecnico = chamado.getTecnico() != null
                && autor.getId().equals(chamado.getTecnico().getId());
        if (!solicitante && !tecnico) {
            throw new RegraNegocioException("Usuário não participa do chamado");
        }
        Interacao interacao = new Interacao();
        interacao.setTexto(request.texto());
        interacao.setDataHora(LocalDateTime.now());
        interacao.setChamado(chamado);
        interacao.setAutor(autor);
        return toResponse(interacoes.save(interacao));
    }

    @Transactional(readOnly = true)
    public PageResponse<ChamadoResponse> findChamados(StatusChamado status, Prioridade prioridade,
                                                       Long setorId, Long categoriaId,
                                                       Long solicitanteId, Long tecnicoId,
                                                       LocalDateTime dataInicio,
                                                       LocalDateTime dataFim, Pageable pageable) {
        return page(chamados.findAll((root, query, cb) -> {
            var predicate = cb.conjunction();
            if (status != null) {
                predicate = cb.and(predicate, cb.equal(root.get("status"), status));
            }
            if (prioridade != null) {
                predicate = cb.and(predicate, cb.equal(root.get("prioridade"), prioridade));
            }
            if (setorId != null) {
                predicate = cb.and(predicate,
                        cb.equal(root.get("categoria").get("setor").get("id"), setorId));
            }
            if (categoriaId != null) {
                predicate = cb.and(predicate,
                        cb.equal(root.get("categoria").get("id"), categoriaId));
            }
            if (solicitanteId != null) {
                predicate = cb.and(predicate,
                        cb.equal(root.get("solicitante").get("id"), solicitanteId));
            }
            if (tecnicoId != null) {
                predicate = cb.and(predicate,
                        cb.equal(root.get("tecnico").get("id"), tecnicoId));
            }
            if (dataInicio != null) {
                predicate = cb.and(predicate,
                        cb.greaterThanOrEqualTo(root.get("dataAbertura"), dataInicio));
            }
            if (dataFim != null) {
                predicate = cb.and(predicate,
                        cb.lessThanOrEqualTo(root.get("dataAbertura"), dataFim));
            }
            return predicate;
        }, pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<ChamadoResponse> findChamadosDoUsuario(Long id, StatusChamado status,
                                                                 Pageable pageable) {
        Usuario usuario = required(usuarios.findById(id), "Usuário");
        Long solicitanteId = usuario.getTipo() == TipoUsuario.SOLICITANTE ? id : null;
        Long tecnicoId = usuario.getTipo() == TipoUsuario.TECNICO ? id : null;
        return findChamados(status, null, null, null, solicitanteId, tecnicoId,
                null, null, pageable);
    }

    private ChamadoResponse toResponse(Chamado chamado) {
        return new ChamadoResponse(chamado.getId(), chamado.getTitulo(), chamado.getDescricao(),
                chamado.getLocal(), chamado.getPrioridade(), chamado.getStatus(),
                chamado.getDataAbertura(), chamado.getDataFechamento(), chamado.getSolucao(),
                chamado.getSolicitante().getId(), chamado.getCategoria().getId(),
                chamado.getCategoria().getSetor().getId(),
                chamado.getTecnico() == null ? null : chamado.getTecnico().getId(),
                chamado.getInteracoes().stream().map(this::toResponse).toList());
    }

    private InteracaoResponse toResponse(Interacao interacao) {
        return new InteracaoResponse(interacao.getId(), interacao.getTexto(),
                interacao.getDataHora(), interacao.getAutor().getId(), interacao.getAutor().getNome());
    }
}
