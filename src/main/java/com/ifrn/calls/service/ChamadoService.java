package com.ifrn.calls.service;

import com.ifrn.calls.api.request.SolucaoRequest;
import com.ifrn.calls.api.request.ChamadoFiltro;
import com.ifrn.calls.api.request.ChamadoRequest;
import com.ifrn.calls.api.request.InteracaoRequest;
import com.ifrn.calls.api.response.ChamadoResponse;
import com.ifrn.calls.api.response.InteracaoResponse;
import com.ifrn.calls.exception.RecursoNaoEncontradoException;
import com.ifrn.calls.exception.RegraNegocioException;
import com.ifrn.calls.mapper.ChamadoMapper;
import com.ifrn.calls.mapper.InteracaoMapper;
import com.ifrn.calls.model.Categoria;
import com.ifrn.calls.model.Chamado;
import com.ifrn.calls.model.Interacao;
import com.ifrn.calls.model.Prioridade;
import com.ifrn.calls.model.StatusChamado;
import com.ifrn.calls.model.TipoUsuario;
import com.ifrn.calls.model.Usuario;
import com.ifrn.calls.repository.CategoriaRepository;
import com.ifrn.calls.repository.ChamadoRepository;
import com.ifrn.calls.repository.InteracaoRepository;
import com.ifrn.calls.repository.UsuarioRepository;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

@Service
public class ChamadoService {
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ChamadoRepository chamadoRepository;
    private final InteracaoRepository interacaoRepository;
    private final ChamadoMapper chamadoMapper;
    private final InteracaoMapper interacaoMapper;
    private final CurrentUser currentUser;

    public ChamadoService(CategoriaRepository categoriaRepository, UsuarioRepository usuarioRepository,
                          ChamadoRepository chamadoRepository, InteracaoRepository interacaoRepository,
                          ChamadoMapper chamadoMapper, InteracaoMapper interacaoMapper,
                          CurrentUser currentUser) {
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
        this.chamadoRepository = chamadoRepository;
        this.interacaoRepository = interacaoRepository;
        this.chamadoMapper = chamadoMapper;
        this.interacaoMapper = interacaoMapper;
        this.currentUser = currentUser;
    }

    @Transactional
    public ChamadoResponse openChamado(ChamadoRequest request) {
        Usuario solicitante = currentUser.require();
        if (solicitante.getTipo() != TipoUsuario.SOLICITANTE) {
            throw new RegraNegocioException("Apenas solicitantes podem abrir chamados");
        }
        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada"));

        Chamado chamado = chamadoMapper.toEntity(request);
        chamado.setPrioridade(request.prioridade() == null ? Prioridade.MEDIA : request.prioridade());
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setDataAbertura(LocalDateTime.now());
        chamado.setSolicitante(solicitante);
        chamado.setCategoria(categoria);
        return salvar(chamado);
    }

    @Transactional
    public ChamadoResponse assignChamado(Long id) {
        Chamado chamado = buscarChamado(id);
        Usuario tecnico = currentUser.require();
        validarTecnicoDoSetor(tecnico, chamado);
        if (chamado.getStatus() != StatusChamado.ABERTO) {
            throw new RegraNegocioException("Chamado não está aberto");
        }
        chamado.setTecnico(tecnico);
        chamado.setStatus(StatusChamado.EM_ATENDIMENTO);
        return salvar(chamado);
    }

    @Transactional
    public ChamadoResponse resolveChamado(Long id, SolucaoRequest request) {
        Chamado chamado = buscarChamado(id);
        Usuario tecnico = currentUser.require();
        if (chamado.getStatus() != StatusChamado.EM_ATENDIMENTO
                || chamado.getTecnico() == null
                || !chamado.getTecnico().getId().equals(tecnico.getId())) {
            throw new AccessDeniedException("Somente o técnico atribuído pode resolver");
        }
        validarTecnicoDoSetor(tecnico, chamado);
        if (request.solucao() == null || request.solucao().isBlank()) {
            throw new RegraNegocioException("Solução é obrigatória");
        }
        chamado.setSolucao(request.solucao());
        chamado.setStatus(StatusChamado.RESOLVIDO);
        chamado.setDataFechamento(LocalDateTime.now());
        return salvar(chamado);
    }

    @Transactional
    public ChamadoResponse cancelChamado(Long id) {
        Chamado chamado = buscarChamado(id);
        Usuario usuario = currentUser.require();
        if (usuario.getTipo() != TipoUsuario.SOLICITANTE
                || !chamado.getSolicitante().getId().equals(usuario.getId())) {
            throw new AccessDeniedException("Chamado não pertence ao solicitante");
        }
        if (chamado.getStatus() != StatusChamado.ABERTO) {
            throw new RegraNegocioException("Somente chamados abertos podem ser cancelados");
        }
        chamado.setStatus(StatusChamado.CANCELADO);
        chamado.setDataFechamento(LocalDateTime.now());
        return salvar(chamado);
    }

    @Transactional(readOnly = true)
    public ChamadoResponse findChamado(Long id) {
        Chamado chamado = buscarChamado(id);
        Usuario usuario = currentUser.require();
        if (usuario.getTipo() == TipoUsuario.SOLICITANTE
                && !chamado.getSolicitante().getId().equals(usuario.getId())) {
            throw new AccessDeniedException("Chamado não pertence ao solicitante");
        }
        if (usuario.getTipo() == TipoUsuario.TECNICO) {
            validarTecnicoDoSetor(usuario, chamado);
        }
        return chamadoMapper.toResponse(chamado);
    }

    @Transactional
    public InteracaoResponse addInteracao(Long id, InteracaoRequest request) {
        Chamado chamado = buscarChamado(id);
        Usuario autor = currentUser.require();
        validarInteracao(chamado, autor);

        Interacao interacao = interacaoMapper.toEntity(request);
        interacao.setDataHora(LocalDateTime.now());
        interacao.setChamado(chamado);
        interacao.setAutor(autor);
        return interacaoMapper.toResponse(interacaoRepository.save(interacao));
    }

    @Transactional(readOnly = true)
    public Page<ChamadoResponse> findChamados(ChamadoFiltro filtro, Pageable pageable) {
        return chamadoRepository.findByFilters(filtro, pageable).map(chamadoMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ChamadoResponse> findMeus(StatusChamado status, Pageable pageable) {
        Usuario usuario = currentUser.require();
        if (usuario.getTipo() != TipoUsuario.SOLICITANTE) {
            throw new AccessDeniedException("Acesso restrito a solicitantes");
        }
        return findChamados(ChamadoFiltro.doSolicitante(usuario.getId(), status), pageable);
    }

    @Transactional(readOnly = true)
    public Page<ChamadoResponse> findDoSetor(StatusChamado status, Pageable pageable) {
        Usuario usuario = currentUser.require();
        if (usuario.getTipo() != TipoUsuario.TECNICO || usuario.getSetor() == null) {
            throw new AccessDeniedException("Acesso restrito a técnicos com setor");
        }
        ChamadoFiltro filtro = new ChamadoFiltro(status, null, usuario.getSetor().getId(),
                null, null, null, null, null);
        return findChamados(filtro, pageable);
    }

    @Transactional(readOnly = true)
    public Page<ChamadoResponse> findChamadosDoUsuario(Long id, StatusChamado status, Pageable pageable) {
        Usuario usuario = buscarUsuario(id);
        ChamadoFiltro filtro = switch (usuario.getTipo()) {
            case ADMIN -> throw new RegraNegocioException("ADMIN não é participante de chamado");
            case SOLICITANTE -> ChamadoFiltro.doSolicitante(id, status);
            case TECNICO -> ChamadoFiltro.doTecnico(id, status);
        };
        return findChamados(filtro, pageable);
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
    }

    private Chamado buscarChamado(Long id) {
        return chamadoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado não encontrado"));
    }

    private ChamadoResponse salvar(Chamado chamado) {
        return chamadoMapper.toResponse(chamadoRepository.save(chamado));
    }

    private void validarTecnicoDoSetor(Usuario tecnico, Chamado chamado) {
        if (tecnico.getTipo() != TipoUsuario.TECNICO
                || tecnico.getSetor() == null
                || !tecnico.getSetor().getId().equals(chamado.getCategoria().getSetor().getId())) {
            throw new AccessDeniedException("Técnico não pertence ao setor da categoria");
        }
    }

    private void validarInteracao(Chamado chamado, Usuario autor) {
        if (chamado.getStatus() == StatusChamado.RESOLVIDO
                || chamado.getStatus() == StatusChamado.CANCELADO) {
            throw new RegraNegocioException("Chamado encerrado não aceita interações");
        }
        boolean solicitante = autor.getId().equals(chamado.getSolicitante().getId());
        boolean tecnico = chamado.getTecnico() != null
                && autor.getId().equals(chamado.getTecnico().getId());
        if (tecnico) {
            validarTecnicoDoSetor(autor, chamado);
        }
        if (!solicitante && !tecnico) {
            throw new AccessDeniedException("Usuário não participa do chamado");
        }
    }
}
