package com.ifrn.calls.service;

import com.ifrn.calls.api.request.CategoriaRequest;
import com.ifrn.calls.api.response.CategoriaResponse;
import com.ifrn.calls.exception.RecursoNaoEncontradoException;
import com.ifrn.calls.exception.RegraNegocioException;
import com.ifrn.calls.mapper.CategoriaMapper;
import com.ifrn.calls.model.Categoria;
import com.ifrn.calls.model.Setor;
import com.ifrn.calls.repository.CategoriaRepository;
import com.ifrn.calls.repository.ChamadoRepository;
import com.ifrn.calls.repository.SetorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {
    private final SetorRepository setorRepository;
    private final CategoriaRepository categoriaRepository;
    private final ChamadoRepository chamadoRepository;
    private final CategoriaMapper categoriaMapper;

    public CategoriaService(SetorRepository setorRepository, CategoriaRepository categoriaRepository,
                            ChamadoRepository chamadoRepository, CategoriaMapper categoriaMapper) {
        this.setorRepository = setorRepository;
        this.categoriaRepository = categoriaRepository;
        this.chamadoRepository = chamadoRepository;
        this.categoriaMapper = categoriaMapper;
    }

    @Transactional
    public CategoriaResponse saveCategoria(CategoriaRequest request, Long id) {
        Categoria categoria = id == null ? categoriaMapper.toEntity(request) : buscarCategoria(id);
        Setor setor = setorRepository.findById(request.setorId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Setor não encontrado"));
        if (id != null) {
            categoriaMapper.update(request, categoria);
        }
        categoria.setSetor(setor);
        return categoriaMapper.toResponse(categoriaRepository.save(categoria));
    }

    @Transactional(readOnly = true)
    public Page<CategoriaResponse> findCategorias(String nome, Long setorId, Pageable pageable) {
        String termo = nome == null ? "" : nome;
        Page<Categoria> categorias = setorId == null
                ? categoriaRepository.findByNomeContainingIgnoreCase(termo, pageable)
                : categoriaRepository.findByNomeContainingIgnoreCaseAndSetor_Id(termo, setorId, pageable);
        return categorias.map(categoriaMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public CategoriaResponse findCategoria(Long id) {
        return categoriaMapper.toResponse(buscarCategoria(id));
    }

    @Transactional
    public void deleteCategoria(Long id) {
        Categoria categoria = buscarCategoria(id);
        if (chamadoRepository.existsByCategoriaId(id)) {
            throw new RegraNegocioException("Categoria possui chamados vinculados");
        }
        categoriaRepository.delete(categoria);
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada"));
    }
}
