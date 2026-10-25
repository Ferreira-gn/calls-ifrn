package com.ifrn.calls.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.ifrn.calls.model.Chamado;

@Repository
public interface ChamadoRepository extends JpaRepository<Chamado, Long>,
        JpaSpecificationExecutor<Chamado> {
    boolean existsByCategoriaId(Long id);
}
