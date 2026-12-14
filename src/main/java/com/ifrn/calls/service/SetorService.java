package com.ifrn.calls.service;

import static com.ifrn.calls.service.ServiceSupport.page;
import static com.ifrn.calls.service.ServiceSupport.required;

import com.ifrn.calls.api.request.SetorRequest;
import com.ifrn.calls.api.response.PageResponse;
import com.ifrn.calls.api.response.SetorResponse;
import com.ifrn.calls.exception.RecursoNaoEncontradoException;
import com.ifrn.calls.exception.RegraNegocioException;
import com.ifrn.calls.model.Setor;
import com.ifrn.calls.repository.CategoriaRepository;
import com.ifrn.calls.repository.SetorRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SetorService {

  private final SetorRepository setorRepository;
  private final CategoriaRepository categoriaRepository;

  public SetorService(SetorRepository setorRepository, CategoriaRepository categoriaRepository) {
    this.setorRepository = setorRepository;
    this.categoriaRepository = categoriaRepository;
  }

  @Transactional
  public SetorResponse saveSetor(SetorRequest request, Long id) {
    Setor setor =
      id == null ? new Setor() : required(setorRepository.findById(id), "Setor");
    boolean duplicate =
      id == null
        ? setorRepository.existsBySiglaIgnoreCase(request.sigla())
        : setorRepository.existsBySiglaIgnoreCaseAndIdNot(request.sigla(), id);
    if (duplicate) {
      throw new RegraNegocioException("Sigla já cadastrada");
    }
    setor.setNome(request.nome());
    setor.setSigla(request.sigla());
    setor = setorRepository.save(setor);
    return new SetorResponse(setor.getId(), setor.getNome(), setor.getSigla());
  }

  @Transactional(readOnly = true)
  public PageResponse<SetorResponse> findSetores(
    String nome,
    Pageable pageable
  ) {
    return page(
      setorRepository
        .findAll(
          (root, query, cb) ->
            nome == null
              ? null
              : cb.like(
                  cb.lower(root.get("nome")),
                  "%" + nome.toLowerCase() + "%"
                ),
          pageable
        )
        .map(setor ->
          new SetorResponse(setor.getId(), setor.getNome(), setor.getSigla())
        )
    );
  }

  @Transactional(readOnly = true)
  public SetorResponse findSetor(Long id) {
    Setor setor = required(setorRepository.findById(id), "Setor");
    return new SetorResponse(setor.getId(), setor.getNome(), setor.getSigla());
  }

  @Transactional
  public void deleteSetor(Long id) {
    if (!setorRepository.existsById(id)) {
      throw new RecursoNaoEncontradoException("Setor não encontrado");
    }
    if (
      categoriaRepository.count((root, query, cb) ->
        cb.equal(root.get("setor").get("id"), id)
      ) > 0
    ) {
      throw new RegraNegocioException("Setor possui categorias vinculadas");
    }
    setorRepository.deleteById(id);
  }
}
