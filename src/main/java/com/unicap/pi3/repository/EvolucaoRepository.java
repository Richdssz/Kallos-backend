package com.unicap.pi3.repository;

import com.unicap.pi3.entity.Evolucao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface EvolucaoRepository extends JpaRepository<Evolucao, Long> {

    Page<Evolucao> findByProntuarioId(Long prontuarioId, Pageable pageable);


}