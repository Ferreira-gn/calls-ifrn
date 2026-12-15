package com.ifrn.calls.service;

import com.ifrn.calls.api.request.SetorRequest;
import com.ifrn.calls.api.response.SetorResponse;
import com.ifrn.calls.exception.RecursoNaoEncontradoException;
import com.ifrn.calls.exception.RegraNegocioException;
import com.ifrn.calls.mapper.SetorMapper;
import com.ifrn.calls.model.Setor;
import com.ifrn.calls.repository.CategoriaRepository;
import com.ifrn.calls.repository.SetorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SetorService {
    private final SetorRepository setorRepository;
    private final CategoriaRepository categoriaRepository;
    private final SetorMapper setorMapper;

    public SetorService(SetorRepository setorRepository, CategoriaRepository categoriaRepository,
                        SetorMapper setorMapper) {
        this.setorRepository = setorRepository;
        this.categoriaRepository = categoriaRepository;
        this.setorMapper = setorMapper;
    }

    @Transactional
    public SetorResponse saveSetor(SetorRequest request, Long id) {
        Setor setor = id == null ? setorMapper.toEntity(request) : buscarSetor(id);
        validarSigla(request.sigla(), id);
        if (id != null) {
            setorMapper.update(request, setor);
        }
        return setorMapper.toResponse(setorRepository.save(setor));
    }

    @Transactional(readOnly = true)
    public Page<SetorResponse> findSetores(String nome, Pageable pageable) {
        String termo = nome == null ? "" : nome;
        return setorRepository.findByNomeContainingIgnoreCase(termo, pageable)
                .map(setorMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public SetorResponse findSetor(Long id) {
        return setorMapper.toResponse(buscarSetor(id));
    }

    @Transactional
    public void deleteSetor(Long id) {
        Setor setor = buscarSetor(id);
        if (categoriaRepository.existsBySetor_Id(id)) {
            throw new RegraNegocioException("Setor possui categorias vinculadas");
        }
        setorRepository.delete(setor);
    }

    private Setor buscarSetor(Long id) {
        return setorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Setor não encontrado"));
    }

    private void validarSigla(String sigla, Long id) {
        boolean duplicada = id == null
                ? setorRepository.existsBySiglaIgnoreCase(sigla)
                : setorRepository.existsBySiglaIgnoreCaseAndIdNot(sigla, id);
        if (duplicada) {
            throw new RegraNegocioException("Sigla já cadastrada");
        }
    }
}
