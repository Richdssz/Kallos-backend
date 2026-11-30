package com.unicap.pi3.repository;

import com.unicap.pi3.entity.Prontuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProntuarioRepository extends JpaRepository<Prontuario, Long> {

    @Query("SELECT COUNT(DISTINCT pr.id) FROM Prontuario pr JOIN pr.paciente p JOIN p.psicologos psi WHERE psi.id = :psicologoId AND pr.atualizadoEm >= :inicio AND pr.atualizadoEm < :fim")
    long contarAtualizadosDoPsicologo(@Param("psicologoId") Long psicologoId, @Param("inicio") OffsetDateTime inicio, @Param("fim") OffsetDateTime fim);
    Optional<Prontuario> findByPacienteId(Long pacienteId);
}
