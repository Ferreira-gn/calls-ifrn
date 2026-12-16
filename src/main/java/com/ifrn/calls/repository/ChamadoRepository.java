package com.ifrn.calls.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.ifrn.calls.model.Chamado;
import com.ifrn.calls.api.request.ChamadoFiltro;

@Repository
public interface ChamadoRepository extends JpaRepository<Chamado, Long>,
        JpaSpecificationExecutor<Chamado> {
    boolean existsByCategoriaId(Long id);

    default Page<Chamado> findByFilters(ChamadoFiltro filtro, Pageable pageable) {
        return findAll((root, query, cb) -> {
            var predicate = cb.conjunction();
            if (filtro.status() != null) {
                predicate = cb.and(predicate, cb.equal(root.get("status"), filtro.status()));
            }
            if (filtro.prioridade() != null) {
                predicate = cb.and(predicate, cb.equal(root.get("prioridade"), filtro.prioridade()));
            }
            if (filtro.setorId() != null) {
                predicate = cb.and(predicate,
                        cb.equal(root.get("categoria").get("setor").get("id"), filtro.setorId()));
            }
            if (filtro.categoriaId() != null) {
                predicate = cb.and(predicate,
                        cb.equal(root.get("categoria").get("id"), filtro.categoriaId()));
            }
            if (filtro.solicitanteId() != null) {
                predicate = cb.and(predicate,
                        cb.equal(root.get("solicitante").get("id"), filtro.solicitanteId()));
            }
            if (filtro.tecnicoId() != null) {
                predicate = cb.and(predicate,
                        cb.equal(root.get("tecnico").get("id"), filtro.tecnicoId()));
            }
            if (filtro.dataInicio() != null) {
                predicate = cb.and(predicate,
                        cb.greaterThanOrEqualTo(root.get("dataAbertura"), filtro.dataInicio()));
            }
            if (filtro.dataFim() != null) {
                predicate = cb.and(predicate,
                        cb.lessThanOrEqualTo(root.get("dataAbertura"), filtro.dataFim()));
            }
            return predicate;
        }, pageable);
    }
}
