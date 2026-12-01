
package com.unicap.pi3.controller;

import com.unicap.pi3.dto.PsicologoCadastroDTO;
import com.unicap.pi3.dto.PsicologoRequestDTO;
import com.unicap.pi3.dto.PsicologoResponseDTO;
import com.unicap.pi3.service.PsicologoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/psicologos")
@RequiredArgsConstructor
@Tag(name = "Psicólogos", description = "Gerenciamento de perfis profissionais")
public class PsicologoController {

    private final PsicologoService psicologoService;

    @PostMapping
    @Operation(
            summary = "Cadastrar psicólogo",
            description = "Cria o perfil profissional e a conta de acesso do psicólogo."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Psicólogo cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Usuário não autenticado"),
            @ApiResponse(responseCode = "403", description = "Somente administradores podem cadastrar"),
            @ApiResponse(responseCode = "409", description = "E-mail ou CRP já cadastrado")
    })
    public ResponseEntity<PsicologoResponseDTO> cadastrar(
            @Valid @RequestBody PsicologoCadastroDTO dto
    ) {
        PsicologoResponseDTO resposta =
                psicologoService.cadastrar(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping
    @Operation(
            summary = "Listar psicólogos",
            description = "Retorna uma lista paginada de psicólogos, com busca opcional por nome."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listagem retornada com sucesso"),
            @ApiResponse(responseCode = "403", description = "Usuário sem permissão")
    })
    public ResponseEntity<Page<PsicologoResponseDTO>> listar(
            @RequestParam(required = false) String busca,
            @PageableDefault(size = 5, sort = "nome") Pageable pageable
    ) {
        return ResponseEntity.ok(
                psicologoService.listar(busca, pageable)
        );
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar psicólogo por ID",
            description = "Retorna os dados de um perfil profissional."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Psicólogo encontrado"),
            @ApiResponse(responseCode = "403", description = "Usuário sem permissão para acessar o perfil"),
            @ApiResponse(responseCode = "404", description = "Psicólogo não encontrado")
    })
    public ResponseEntity<PsicologoResponseDTO> buscarPorId(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                psicologoService.buscarPorId(id)
        );
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Atualizar psicólogo",
            description = "Atualiza os dados profissionais de um psicólogo."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Psicólogo atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "403", description = "Usuário sem permissão para atualizar o perfil"),
            @ApiResponse(responseCode = "404", description = "Psicólogo não encontrado"),
            @ApiResponse(responseCode = "409", description = "CRP já cadastrado")
    })
    public ResponseEntity<PsicologoResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody PsicologoRequestDTO dto
    ) {
        return ResponseEntity.ok(
                psicologoService.atualizar(id, dto)
        );
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Excluir psicólogo",
            description = "Exclui um perfil profissional somente quando não existem vínculos ou dependências."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Psicólogo excluído com sucesso"),
            @ApiResponse(responseCode = "403", description = "Somente administradores podem excluir"),
            @ApiResponse(responseCode = "404", description = "Psicólogo não encontrado"),
            @ApiResponse(responseCode = "409", description = "Exclusão bloqueada por vínculos existentes")
    })
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        psicologoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
