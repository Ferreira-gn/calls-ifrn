package com.ifrn.calls.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.ifrn.calls.model.Setor;

@Repository
public interface SetorRepository extends JpaRepository<Setor, Long> {
    Page<Setor> findByNomeContainingIgnoreCase(String nome, Pageable pageable);
    boolean existsBySiglaIgnoreCase(String sigla);
    boolean existsBySiglaIgnoreCaseAndIdNot(String sigla, Long id);
}
