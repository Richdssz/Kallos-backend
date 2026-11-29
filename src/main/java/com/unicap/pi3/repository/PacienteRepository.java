package com.unicap.pi3.repository;

import com.unicap.pi3.entity.Paciente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    boolean existsByPsicologoIdAndCpf(Long psicologoId, String cpf);

    boolean existsByPsicologoIdAndCpfAndIdNot(Long psicologoId, String cpf, Long id);

    Optional<Paciente> findByIdAndPsicologoId(Long id, Long psicologoId);

    @Query("""
            SELECT DISTINCT p FROM Paciente p
            LEFT JOIN p.psicologos ps
            WHERE p.id = :id
              AND (p.psicologoId = :psicologoId OR ps.id = :psicologoId)
            """)
    Optional<Paciente> findByIdAcessivelPorPsicologo(@Param("id") Long id, @Param("psicologoId") Long psicologoId);

    @Query("""
            SELECT DISTINCT p FROM Paciente p
            LEFT JOIN p.psicologos ps
            WHERE (p.psicologoId = :psicologoId OR ps.id = :psicologoId)
              AND (:status = '' OR p.status = :status)
              AND (
                :termo = ''
                OR LOWER(p.nome) LIKE LOWER(CONCAT('%', :termo, '%'))
                OR (:termoDigitos <> '' AND p.cpf LIKE CONCAT('%', :termoDigitos, '%'))
              )
            """)
    Page<Paciente> buscarComFiltros(
            @Param("psicologoId") Long psicologoId,
            @Param("status") String status,
            @Param("termo") String termo,
            @Param("termoDigitos") String termoDigitos,
            Pageable pageable
    );
}
