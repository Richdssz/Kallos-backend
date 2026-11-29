package com.unicap.pi3.service;

import com.unicap.pi3.dto.EvolucaoRequestDTO;
import com.unicap.pi3.dto.EvolucaoResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EvolucaoService {
    EvolucaoResponseDTO registrar(EvolucaoRequestDTO dados);

    Page<EvolucaoResponseDTO> listarPorProntuario(
            Long prontuarioId, Pageable pageable);

    EvolucaoResponseDTO buscarPorId(Long id);
}