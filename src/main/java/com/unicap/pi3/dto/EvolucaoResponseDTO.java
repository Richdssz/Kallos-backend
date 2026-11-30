package com.unicap.pi3.dto;

import java.time.OffsetDateTime;

public record EvolucaoResponseDTO(
        Long id,
        Long prontuarioId,
        Long sessaoId,
        String conteudo,
        OffsetDateTime criadoEm
) {
}