package com.unicap.pi3.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ConsultorioResponseDTO(
        Short id,
        String razaoSocial,
        String endereco,
        String telefone,
        BigDecimal valorPadraoSessao,
        String logo,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm) {}
