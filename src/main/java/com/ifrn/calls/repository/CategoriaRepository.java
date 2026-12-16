package com.ifrn.calls.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.ifrn.calls.model.Categoria;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    Page<Categoria> findByNomeContainingIgnoreCase(String nome, Pageable pageable);
    Page<Categoria> findByNomeContainingIgnoreCaseAndSetor_Id(String nome, Long setorId, Pageable pageable);
    boolean existsBySetor_Id(Long setorId);
}
