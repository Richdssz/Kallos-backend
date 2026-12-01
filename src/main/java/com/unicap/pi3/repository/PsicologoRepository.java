
package com.unicap.pi3.repository;

import com.unicap.pi3.entity.Psicologo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PsicologoRepository extends JpaRepository<Psicologo, Long> {

    Optional<Psicologo> findByCrp(String crp);

    boolean existsByCrp(String crp);

    boolean existsByCrpAndIdNot(String crp, Long id);

    Page<Psicologo> findByNomeContainingIgnoreCase(
            String nome,
            Pageable pageable
    );
}
