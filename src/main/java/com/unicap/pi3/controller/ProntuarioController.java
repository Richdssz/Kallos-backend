package com.unicap.pi3.controller;

import com.unicap.pi3.dto.ProntuarioRequestDTO;
import com.unicap.pi3.dto.ProntuarioResponseDTO;
import com.unicap.pi3.service.ProntuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Prontuários e CID", description = "Consulta e edição de prontuários clínicos e busca no catálogo CID-10")
public class ProntuarioController {

    private final ProntuarioService prontuarioService;

    @Operation(summary = "Consultar prontuário pelo ID do paciente", description = "Retorna anamnese, observações gerais e códigos CID do paciente vinculado ao psicólogo autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Prontuário retornado com sucesso"),
            @ApiResponse(responseCode = "401", description = "Autenticação necessária"),
            @ApiResponse(responseCode = "403", description = "Psicólogo sem vínculo com o paciente"),
            @ApiResponse(responseCode = "404", description = "Paciente ou prontuário não encontrado")
    })
    @GetMapping("/prontuarios/paciente/{pacienteId}")
    public ResponseEntity<ProntuarioResponseDTO> buscarPorPaciente(@PathVariable Long pacienteId) {
        return ResponseEntity.ok(prontuarioService.buscarPorPacienteId(pacienteId));
    }

    @Operation(summary = "Buscar prontuário pelo ID", description = "Retorna o prontuário pelo seu identificador, respeitando o vínculo do psicólogo autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Prontuário encontrado"),
            @ApiResponse(responseCode = "401", description = "Autenticação necessária"),
            @ApiResponse(responseCode = "403", description = "Psicólogo sem vínculo com o paciente"),
            @ApiResponse(responseCode = "404", description = "Prontuário não encontrado")
    })
    @GetMapping("/prontuarios/{id}")
    public ResponseEntity<ProntuarioResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(prontuarioService.buscarPorId(id));
    }

    @Operation(summary = "Atualizar anamnese, observações e CID do prontuário", description = "Atualiza os campos clínicos do prontuário e a data de última alteração.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Prontuário atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos no corpo da requisição"),
            @ApiResponse(responseCode = "401", description = "Autenticação necessária"),
            @ApiResponse(responseCode = "403", description = "Psicólogo sem vínculo com o paciente"),
            @ApiResponse(responseCode = "404", description = "Prontuário não encontrado")
    })
    @PutMapping("/prontuarios/{id}")
    public ResponseEntity<ProntuarioResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProntuarioRequestDTO dto) {
        return ResponseEntity.ok(prontuarioService.atualizar(id, dto));
    }

    @Operation(summary = "Pesquisar códigos no catálogo CID-10", description = "Filtra códigos e descrições do catálogo de referência CID-10 pelo termo informado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de códigos CID retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Autenticação necessária")
    })
    @GetMapping("/cid")
    public ResponseEntity<List<String>> buscarCid(
            @RequestParam(required = false, defaultValue = "") String termo) {
        return ResponseEntity.ok(prontuarioService.buscarCid(termo));
    }
}
