package com.unicap.pi3.repository;

import com.unicap.pi3.entity.Paciente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    boolean existsByCpf(String cpf);

    boolean existsByCpfAndIdNot(String cpf, Long id);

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
