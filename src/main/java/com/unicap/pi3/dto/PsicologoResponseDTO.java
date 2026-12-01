
package com.unicap.pi3.dto;

import com.unicap.pi3.entity.Psicologo;

import java.time.OffsetDateTime;

public record PsicologoResponseDTO(
        Long id,
        String nome,
        String crp,
        String telefone,
        String especialidade,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm
) {

    public static PsicologoResponseDTO fromEntity(Psicologo psicologo) {
        return new PsicologoResponseDTO(
                psicologo.getId(),
                psicologo.getNome(),
                psicologo.getCrp(),
                psicologo.getTelefone(),
                psicologo.getEspecialidade(),
                psicologo.getCriadoEm(),
                psicologo.getAtualizadoEm()
        );
    }
}
