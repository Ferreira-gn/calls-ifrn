package com.ifrn.calls.service;

import com.ifrn.calls.api.request.AcaoRequest;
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

@Service
public class ChamadoService {
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ChamadoRepository chamadoRepository;
    private final InteracaoRepository interacaoRepository;
    private final ChamadoMapper chamadoMapper;
    private final InteracaoMapper interacaoMapper;

    public ChamadoService(CategoriaRepository categoriaRepository, UsuarioRepository usuarioRepository,
                          ChamadoRepository chamadoRepository, InteracaoRepository interacaoRepository,
                          ChamadoMapper chamadoMapper, InteracaoMapper interacaoMapper) {
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
        this.chamadoRepository = chamadoRepository;
        this.interacaoRepository = interacaoRepository;
        this.chamadoMapper = chamadoMapper;
        this.interacaoMapper = interacaoMapper;
    }

    @Transactional
    public ChamadoResponse openChamado(ChamadoRequest request) {
        Usuario solicitante = buscarUsuario(request.solicitanteId());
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
    public ChamadoResponse assignChamado(Long id, Long usuarioId) {
        Chamado chamado = buscarChamado(id);
        Usuario tecnico = buscarUsuario(usuarioId);
        validarTecnicoDoSetor(tecnico, chamado);
        if (chamado.getStatus() != StatusChamado.ABERTO) {
            throw new RegraNegocioException("Chamado não está aberto");
        }
        chamado.setTecnico(tecnico);
        chamado.setStatus(StatusChamado.EM_ATENDIMENTO);
        return salvar(chamado);
    }

    @Transactional
    public ChamadoResponse resolveChamado(Long id, AcaoRequest request) {
        Chamado chamado = buscarChamado(id);
        if (chamado.getStatus() != StatusChamado.EM_ATENDIMENTO
                || chamado.getTecnico() == null
                || !chamado.getTecnico().getId().equals(request.usuarioId())) {
            throw new RegraNegocioException("Somente o técnico atribuído pode resolver");
        }
        validarTecnicoDoSetor(chamado.getTecnico(), chamado);
        if (request.solucao() == null || request.solucao().isBlank()) {
            throw new RegraNegocioException("Solução é obrigatória");
        }
        chamado.setSolucao(request.solucao());
        chamado.setStatus(StatusChamado.RESOLVIDO);
        chamado.setDataFechamento(LocalDateTime.now());
        return salvar(chamado);
    }

    @Transactional
    public ChamadoResponse cancelChamado(Long id, Long usuarioId) {
        Chamado chamado = buscarChamado(id);
        if (chamado.getStatus() != StatusChamado.ABERTO
                || !chamado.getSolicitante().getId().equals(usuarioId)) {
            throw new RegraNegocioException("Somente o solicitante pode cancelar chamado aberto");
        }
        chamado.setStatus(StatusChamado.CANCELADO);
        chamado.setDataFechamento(LocalDateTime.now());
        return salvar(chamado);
    }

    @Transactional(readOnly = true)
    public ChamadoResponse findChamado(Long id) {
        return chamadoMapper.toResponse(buscarChamado(id));
    }

    @Transactional
    public InteracaoResponse addInteracao(Long id, InteracaoRequest request) {
        Chamado chamado = buscarChamado(id);
        Usuario autor = buscarUsuario(request.autorId());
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
    public Page<ChamadoResponse> findChamadosDoUsuario(Long id, StatusChamado status, Pageable pageable) {
        Usuario usuario = buscarUsuario(id);
        ChamadoFiltro filtro = switch (usuario.getTipo()) {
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
            throw new RegraNegocioException("Técnico não pertence ao setor da categoria");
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
        if (!solicitante && !tecnico) {
            throw new RegraNegocioException("Usuário não participa do chamado");
        }
    }
}
