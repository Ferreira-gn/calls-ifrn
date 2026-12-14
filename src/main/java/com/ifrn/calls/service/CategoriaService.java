package com.ifrn.calls.service;

import static com.ifrn.calls.service.ServiceSupport.page;
import static com.ifrn.calls.service.ServiceSupport.required;

import com.ifrn.calls.api.request.CategoriaRequest;
import com.ifrn.calls.api.response.CategoriaResponse;
import com.ifrn.calls.api.response.PageResponse;
import com.ifrn.calls.exception.RecursoNaoEncontradoException;
import com.ifrn.calls.exception.RegraNegocioException;
import com.ifrn.calls.model.Categoria;
import com.ifrn.calls.model.Setor;
import com.ifrn.calls.repository.CategoriaRepository;
import com.ifrn.calls.repository.ChamadoRepository;
import com.ifrn.calls.repository.SetorRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {

  private final SetorRepository setorRepository;
  private final CategoriaRepository categoriaRepository;
  private final ChamadoRepository chamadoRepository;

  public CategoriaService(
    SetorRepository setorRepository,
    CategoriaRepository categoriaRepository,
    ChamadoRepository chamadoRepository
  ) {
    this.setorRepository = setorRepository;
    this.categoriaRepository = categoriaRepository;
    this.chamadoRepository = chamadoRepository;
  }

  @Transactional
  public CategoriaResponse saveCategoria(CategoriaRequest request, Long id) {
    Setor setor = required(setorRepository.findById(request.setorId()), "Setor");
    Categoria categoria =
      id == null
        ? new Categoria()
        : required(categoriaRepository.findById(id), "Categoria");
    categoria.setNome(request.nome());
    categoria.setDescricao(request.descricao());
    categoria.setSetor(setor);
    categoria = categoriaRepository.save(categoria);
    return new CategoriaResponse(
      categoria.getId(),
      categoria.getNome(),
      categoria.getDescricao(),
      setor.getId()
    );
  }

  @Transactional(readOnly = true)
  public PageResponse<CategoriaResponse> findCategorias(
    String nome,
    Long setorId,
    Pageable pageable
  ) {
    return page(
      categoriaRepository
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
          if (setorId != null) {
            predicate = cb.and(
              predicate,
              cb.equal(root.get("setor").get("id"), setorId)
            );
          }
          return predicate;
        }, pageable)
        .map(categoria ->
          new CategoriaResponse(
            categoria.getId(),
            categoria.getNome(),
            categoria.getDescricao(),
            categoria.getSetor().getId()
          )
        )
    );
  }

  @Transactional(readOnly = true)
  public CategoriaResponse findCategoria(Long id) {
    Categoria categoria = required(categoriaRepository.findById(id), "Categoria");
    return new CategoriaResponse(
      categoria.getId(),
      categoria.getNome(),
      categoria.getDescricao(),
      categoria.getSetor().getId()
    );
  }

  @Transactional
  public void deleteCategoria(Long id) {
    if (!categoriaRepository.existsById(id)) {
      throw new RecursoNaoEncontradoException("Categoria não encontrada");
    }
    if (chamadoRepository.existsByCategoriaId(id)) {
      throw new RegraNegocioException("Categoria possui chamados vinculados");
    }
    categoriaRepository.deleteById(id);
  }
}
