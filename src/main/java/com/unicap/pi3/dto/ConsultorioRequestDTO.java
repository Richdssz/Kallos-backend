package com.unicap.pi3.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ConsultorioRequestDTO(
        @NotBlank(message = "A razão social é obrigatória.") String razaoSocial,
        String endereco,
        String telefone,
        @NotNull(message = "O valor padrão da sessão é obrigatório.")
        @PositiveOrZero(message = "O valor padrão não pode ser negativo.") BigDecimal valorPadraoSessao,
        String logo) {}
