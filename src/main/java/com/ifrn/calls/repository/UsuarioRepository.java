package com.ifrn.calls.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.ifrn.calls.model.Usuario;
import com.ifrn.calls.model.TipoUsuario;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long>,
        JpaSpecificationExecutor<Usuario> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    Optional<Usuario> findByEmailIgnoreCase(String email);
    boolean existsBySetor_Id(Long setorId);

    default Page<Usuario> findByFilters(String nome, TipoUsuario tipo, Long setorId, Pageable pageable) {
        return findAll((root, query, cb) -> {
            var predicate = cb.conjunction();
            if (nome != null) {
                predicate = cb.and(predicate,
                        cb.like(cb.lower(root.get("nome")), "%" + nome.toLowerCase() + "%"));
            }
            if (tipo != null) {
                predicate = cb.and(predicate, cb.equal(root.get("tipo"), tipo));
            }
            if (setorId != null) {
                predicate = cb.and(predicate, cb.equal(root.get("setor").get("id"), setorId));
            }
            return predicate;
        }, pageable);
    }
}
