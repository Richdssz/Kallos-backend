package com.unicap.pi3.controller;

import com.unicap.pi3.dto.ProntuarioRequestDTO;
import com.unicap.pi3.dto.ProntuarioResponseDTO;
import com.unicap.pi3.service.ProntuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Prontuários e CID", description = "Consulta e edição de prontuários clínicos e busca no catálogo CID-10")
public class ProntuarioController {

    private final ProntuarioService prontuarioService;

    public ProntuarioController(ProntuarioService prontuarioService) {
        this.prontuarioService = prontuarioService;
    }

    @Operation(summary = "Consultar prontuário pelo ID do paciente")
    @GetMapping("/prontuarios/paciente/{pacienteId}")
    public ResponseEntity<ProntuarioResponseDTO> buscarPorPaciente(@PathVariable Long pacienteId) {
        return ResponseEntity.ok(prontuarioService.buscarPorPacienteId(pacienteId));
    }

    @Operation(summary = "Buscar prontuário pelo ID")
    @GetMapping("/prontuarios/{id}")
    public ResponseEntity<ProntuarioResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(prontuarioService.buscarPorId(id));
    }

    @Operation(summary = "Atualizar anamnese, observações e CID do prontuário")
    @PutMapping("/prontuarios/{id}")
    public ResponseEntity<ProntuarioResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProntuarioRequestDTO dto) {
        return ResponseEntity.ok(prontuarioService.atualizar(id, dto));
    }

    @Operation(summary = "Pesquisar códigos no catálogo CID-10")
    @GetMapping("/cid")
    public ResponseEntity<List<String>> buscarCid(
            @RequestParam(required = false, defaultValue = "") String termo) {
        return ResponseEntity.ok(prontuarioService.buscarCid(termo));
    }
}
