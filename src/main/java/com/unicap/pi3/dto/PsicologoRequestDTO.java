
package com.unicap.pi3.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PsicologoRequestDTO(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 160, message = "O nome deve ter no máximo 160 caracteres.")
        String nome,

        @NotBlank(message = "O CRP é obrigatório.")
        @Pattern(
                regexp = "^[0-9]{2}/[0-9]{4,6}$",
                message = "O CRP deve seguir o formato 00/000000."
        )
        String crp,

        @Size(max = 24, message = "O telefone deve ter no máximo 24 caracteres.")
        String telefone,

        @Size(max = 120, message = "A especialidade deve ter no máximo 120 caracteres.")
        String especialidade
) {
}
