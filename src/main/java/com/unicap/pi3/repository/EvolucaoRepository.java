package com.unicap.pi3.repository;

import com.unicap.pi3.entity.Evolucao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface EvolucaoRepository extends JpaRepository<Evolucao, Long> {

    Page<Evolucao> findByProntuarioId(Long prontuarioId, Pageable pageable);

    boolean existsBySessaoId(Long sessaoId);

    @Query("""
            SELECT e FROM Evolucao e
            JOIN Sessao s ON s.id = e.sessaoId
            WHERE e.prontuarioId = :prontuarioId
              AND s.psicologoId = :psicologoId
            """)
    Page<Evolucao> findByProntuarioIdAndPsicologoId(
            @Param("prontuarioId") Long prontuarioId,
            @Param("psicologoId") Long psicologoId,
            Pageable pageable
    );
}