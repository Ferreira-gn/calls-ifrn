package com.ifrn.calls.service;

import static com.ifrn.calls.service.ServiceSupport.page;
import static com.ifrn.calls.service.ServiceSupport.required;

import com.ifrn.calls.api.request.AcaoRequest;
import com.ifrn.calls.api.request.ChamadoRequest;
import com.ifrn.calls.api.request.InteracaoRequest;
import com.ifrn.calls.api.response.ChamadoResponse;
import com.ifrn.calls.api.response.InteracaoResponse;
import com.ifrn.calls.api.response.PageResponse;
import com.ifrn.calls.exception.RegraNegocioException;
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
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChamadoService {

  private final CategoriaRepository categoriaRepository;
  private final UsuarioRepository usuarioRepository;
  private final ChamadoRepository chamadoRepository;
  private final InteracaoRepository interacaoRepository;

  public ChamadoService(
    CategoriaRepository categoriaRepository,
    UsuarioRepository usuarioRepository,
    ChamadoRepository chamadoRepository,
    InteracaoRepository interacaoRepository
  ) {
    this.categoriaRepository = categoriaRepository;
    this.usuarioRepository = usuarioRepository;
    this.chamadoRepository = chamadoRepository;
    this.interacaoRepository = interacaoRepository;
  }

  @Transactional
  public ChamadoResponse openChamado(ChamadoRequest request) {
    Usuario solicitante = required(
      usuarioRepository.findById(request.solicitanteId()),
      "Usuário"
    );
    if (solicitante.getTipo() != TipoUsuario.SOLICITANTE) {
      throw new RegraNegocioException(
        "Apenas solicitantes podem abrir chamados"
      );
    }
    Chamado chamado = new Chamado();
    chamado.setTitulo(request.titulo());
    chamado.setDescricao(request.descricao());
    chamado.setLocal(request.local());
    chamado.setPrioridade(
      request.prioridade() == null ? Prioridade.MEDIA : request.prioridade()
    );
    chamado.setStatus(StatusChamado.ABERTO);
    chamado.setDataAbertura(LocalDateTime.now());
    chamado.setSolicitante(solicitante);
    chamado.setCategoria(
      required(categoriaRepository.findById(request.categoriaId()), "Categoria")
    );
    return toResponse(chamadoRepository.save(chamado));
  }

  @Transactional
  public ChamadoResponse assignChamado(Long id, Long usuarioId) {
    Chamado chamado = getChamadoEntity(id);
    Usuario tecnico = required(usuarioRepository.findById(usuarioId), "Usuário");
    if (
      tecnico.getTipo() != TipoUsuario.TECNICO ||
      tecnico.getSetor() == null ||
      !tecnico
        .getSetor()
        .getId()
        .equals(chamado.getCategoria().getSetor().getId())
    ) {
      throw new RegraNegocioException(
        "Técnico não pertence ao setor da categoria"
      );
    }
    if (chamado.getStatus() != StatusChamado.ABERTO) {
      throw new RegraNegocioException("Chamado não está aberto");
    }
    chamado.setTecnico(tecnico);
    chamado.setStatus(StatusChamado.EM_ATENDIMENTO);
    return toResponse(chamadoRepository.save(chamado));
  }

  @Transactional
  public ChamadoResponse resolveChamado(Long id, AcaoRequest request) {
    Chamado chamado = getChamadoEntity(id);
    if (
      chamado.getStatus() != StatusChamado.EM_ATENDIMENTO ||
      chamado.getTecnico() == null ||
      !chamado.getTecnico().getId().equals(request.usuarioId())
    ) {
      throw new RegraNegocioException(
        "Somente o técnico atribuído pode resolver"
      );
    }
    if (request.solucao() == null || request.solucao().isBlank()) {
      throw new RegraNegocioException("Solução é obrigatória");
    }
    chamado.setSolucao(request.solucao());
    chamado.setStatus(StatusChamado.RESOLVIDO);
    chamado.setDataFechamento(LocalDateTime.now());
    return toResponse(chamadoRepository.save(chamado));
  }

  @Transactional
  public ChamadoResponse cancelChamado(Long id, Long usuarioId) {
    Chamado chamado = getChamadoEntity(id);
    if (
      chamado.getStatus() != StatusChamado.ABERTO ||
      !chamado.getSolicitante().getId().equals(usuarioId)
    ) {
      throw new RegraNegocioException(
        "Somente o solicitante pode cancelar chamado aberto"
      );
    }
    chamado.setStatus(StatusChamado.CANCELADO);
    chamado.setDataFechamento(LocalDateTime.now());
    return toResponse(chamadoRepository.save(chamado));
  }

  private Chamado getChamadoEntity(Long id) {
    return required(chamadoRepository.findById(id), "Chamado");
  }

  @Transactional(readOnly = true)
  public ChamadoResponse findChamado(Long id) {
    return toResponse(getChamadoEntity(id));
  }

  @Transactional
  public InteracaoResponse addInteracao(Long id, InteracaoRequest request) {
    Chamado chamado = getChamadoEntity(id);
    Usuario autor = required(usuarioRepository.findById(request.autorId()), "Usuário");
    if (
      chamado.getStatus() == StatusChamado.RESOLVIDO ||
      chamado.getStatus() == StatusChamado.CANCELADO
    ) {
      throw new RegraNegocioException(
        "Chamado encerrado não aceita interações"
      );
    }
    boolean solicitante = autor
      .getId()
      .equals(chamado.getSolicitante().getId());
    boolean tecnico =
      chamado.getTecnico() != null &&
      autor.getId().equals(chamado.getTecnico().getId());
    if (!solicitante && !tecnico) {
      throw new RegraNegocioException("Usuário não participa do chamado");
    }
    Interacao interacao = new Interacao();
    interacao.setTexto(request.texto());
    interacao.setDataHora(LocalDateTime.now());
    interacao.setChamado(chamado);
    interacao.setAutor(autor);
    return toResponse(interacaoRepository.save(interacao));
  }

  @Transactional(readOnly = true)
  public PageResponse<ChamadoResponse> findChamados(
    StatusChamado status,
    Prioridade prioridade,
    Long setorId,
    Long categoriaId,
    Long solicitanteId,
    Long tecnicoId,
    LocalDateTime dataInicio,
    LocalDateTime dataFim,
    Pageable pageable
  ) {
    return page(
      chamadoRepository
        .findAll((root, query, cb) -> {
          var predicate = cb.conjunction();
          if (status != null) {
            predicate = cb.and(predicate, cb.equal(root.get("status"), status));
          }
          if (prioridade != null) {
            predicate = cb.and(
              predicate,
              cb.equal(root.get("prioridade"), prioridade)
            );
          }
          if (setorId != null) {
            predicate = cb.and(
              predicate,
              cb.equal(root.get("categoria").get("setor").get("id"), setorId)
            );
          }
          if (categoriaId != null) {
            predicate = cb.and(
              predicate,
              cb.equal(root.get("categoria").get("id"), categoriaId)
            );
          }
          if (solicitanteId != null) {
            predicate = cb.and(
              predicate,
              cb.equal(root.get("solicitante").get("id"), solicitanteId)
            );
          }
          if (tecnicoId != null) {
            predicate = cb.and(
              predicate,
              cb.equal(root.get("tecnico").get("id"), tecnicoId)
            );
          }
          if (dataInicio != null) {
            predicate = cb.and(
              predicate,
              cb.greaterThanOrEqualTo(root.get("dataAbertura"), dataInicio)
            );
          }
          if (dataFim != null) {
            predicate = cb.and(
              predicate,
              cb.lessThanOrEqualTo(root.get("dataAbertura"), dataFim)
            );
          }
          return predicate;
        }, pageable)
        .map(this::toResponse)
    );
  }

  @Transactional(readOnly = true)
  public PageResponse<ChamadoResponse> findChamadosDoUsuario(
    Long id,
    StatusChamado status,
    Pageable pageable
  ) {
    Usuario usuario = required(usuarioRepository.findById(id), "Usuário");
    Long solicitanteId =
      usuario.getTipo() == TipoUsuario.SOLICITANTE ? id : null;
    Long tecnicoId = usuario.getTipo() == TipoUsuario.TECNICO ? id : null;
    return findChamados(
      status,
      null,
      null,
      null,
      solicitanteId,
      tecnicoId,
      null,
      null,
      pageable
    );
  }

  private ChamadoResponse toResponse(Chamado chamado) {
    return new ChamadoResponse(
      chamado.getId(),
      chamado.getTitulo(),
      chamado.getDescricao(),
      chamado.getLocal(),
      chamado.getPrioridade(),
      chamado.getStatus(),
      chamado.getDataAbertura(),
      chamado.getDataFechamento(),
      chamado.getSolucao(),
      chamado.getSolicitante().getId(),
      chamado.getCategoria().getId(),
      chamado.getCategoria().getSetor().getId(),
      chamado.getTecnico() == null ? null : chamado.getTecnico().getId(),
      chamado.getInteracoes().stream().map(this::toResponse).toList()
    );
  }

  private InteracaoResponse toResponse(Interacao interacao) {
    return new InteracaoResponse(
      interacao.getId(),
      interacao.getTexto(),
      interacao.getDataHora(),
      interacao.getAutor().getId(),
      interacao.getAutor().getNome()
    );
  }
}
