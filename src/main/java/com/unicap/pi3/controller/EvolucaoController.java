package com.unicap.pi3.controller;

import com.unicap.pi3.dto.EvolucaoRequestDTO;
import com.unicap.pi3.dto.EvolucaoResponseDTO;
import com.unicap.pi3.service.EvolucaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/evolucoes")
@RequiredArgsConstructor
@Tag(name = "Evoluções", description = "Registro e consulta de evoluções clínicas imutáveis")
public class EvolucaoController {

    private final EvolucaoService evolucaoService;

    @PostMapping
    @Operation(summary = "Registrar evolução", description = "Registra uma evolução para sessão concluída do mesmo paciente do prontuário.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Evolução registrada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou sessão não concluída"),
            @ApiResponse(responseCode = "401", description = "Autenticação necessária"),
            @ApiResponse(responseCode = "403", description = "Sem vínculo com o paciente ou sessão de outro psicólogo"),
            @ApiResponse(responseCode = "404", description = "Prontuário ou sessão não encontrado")
    })
    public ResponseEntity<EvolucaoResponseDTO> registrar(
            @Valid @RequestBody EvolucaoRequestDTO dados,
            UriComponentsBuilder uriBuilder) {
        EvolucaoResponseDTO criada = evolucaoService.registrar(dados);
        return ResponseEntity.created(uriBuilder.path("/api/evolucoes/{id}")
                .buildAndExpand(criada.id()).toUri()).body(criada);
    }

    @GetMapping
    @Operation(summary = "Listar evoluções", description = "Lista as evoluções de um prontuário em páginas e em ordem cronológica.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Histórico retornado"),
            @ApiResponse(responseCode = "401", description = "Autenticação necessária"),
            @ApiResponse(responseCode = "403", description = "Sem vínculo com o paciente"),
            @ApiResponse(responseCode = "404", description = "Prontuário não encontrado")
    })
    public ResponseEntity<Page<EvolucaoResponseDTO>> listar(
            @RequestParam Long prontuarioId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(evolucaoService.listarPorProntuario(prontuarioId, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar evolução por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Evolução encontrada"),
            @ApiResponse(responseCode = "401", description = "Autenticação necessária"),
            @ApiResponse(responseCode = "403", description = "Sem vínculo com o paciente"),
            @ApiResponse(responseCode = "404", description = "Evolução não encontrada")
    })
    public ResponseEntity<EvolucaoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(evolucaoService.buscarPorId(id));
    }
}
