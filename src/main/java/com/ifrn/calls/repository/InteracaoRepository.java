package com.ifrn.calls.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ifrn.calls.model.Interacao;

@Repository
public interface InteracaoRepository extends JpaRepository<Interacao, Long> {
}
