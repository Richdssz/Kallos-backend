package com.unicap.pi3.repository;

import com.unicap.pi3.entity.Paciente;
import java.time.OffsetDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    @Query("SELECT COUNT(DISTINCT p.id) FROM Paciente p JOIN p.psicologos psi WHERE psi.id = :psicologoId AND p.status = 'ATIVO'")
    long contarAtivosDoPsicologo(@Param("psicologoId") Long psicologoId);

    @Query("SELECT COUNT(DISTINCT p.id) FROM Paciente p JOIN p.psicologos psi WHERE psi.id = :psicologoId AND p.status = 'ATIVO' AND p.criadoEm >= :inicio AND p.criadoEm < :fim")
    long contarNovosAtivosDoPsicologo(@Param("psicologoId") Long psicologoId, @Param("inicio") OffsetDateTime inicio, @Param("fim") OffsetDateTime fim);
    boolean existsByCpf(String cpf);

    boolean existsByCpfAndIdNot(String cpf, Long id);

    @Query("""
            SELECT COUNT(p) > 0 FROM Paciente p
            LEFT JOIN p.psicologos ps
            WHERE p.id = :pacienteId
              AND (p.psicologoId = :psicologoId OR ps.id = :psicologoId)
            """)
    boolean possuiVinculoComPsicologo(@Param("pacienteId") Long pacienteId, @Param("psicologoId") Long psicologoId);

        @Query("""
            SELECT COUNT(p) > 0 FROM Paciente p
            LEFT JOIN p.psicologos ps
            WHERE p.psicologoId = :psicologoId OR ps.id = :psicologoId
            """)
    boolean existePacienteVinculadoAoPsicologo(@Param("psicologoId") Long psicologoId);

    @Query("""
            SELECT p FROM Paciente p
            WHERE (:status = '' OR p.status = :status)
              AND (
                :termo = ''
                OR LOWER(p.nome) LIKE LOWER(CONCAT('%', :termo, '%'))
                OR (:termoDigitos <> '' AND p.cpf LIKE CONCAT('%', :termoDigitos, '%'))
              )
            """)
    Page<Paciente> buscarComFiltros(
            @Param("status") String status,
            @Param("termo") String termo,
            @Param("termoDigitos") String termoDigitos,
            Pageable pageable
    );
}
