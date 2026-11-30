package com.unicap.pi3.dto;

import jakarta.validation.constraints.NotBlank;

public record ConsultorioLogoDTO(@NotBlank(message = "A referência do logotipo é obrigatória.") String logo) {}
