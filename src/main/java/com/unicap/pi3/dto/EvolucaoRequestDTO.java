package com.unicap.pi3.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EvolucaoRequestDTO(
        @NotNull(message = "Prontuário é obrigatório.")
        Long prontuarioId,

        @NotNull(message = "Sessão é obrigatória.")
        Long sessaoId,

        @NotBlank(message = "Conteudo da evolução é obrigatório")
        String conteudo
) {

}