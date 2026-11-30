package com.unicap.pi3.controller;

import com.unicap.pi3.dto.PainelDTO;
import com.unicap.pi3.service.PainelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/painel")
@RequiredArgsConstructor
@Tag(name = "Painel geral", description = "Resumo do psicólogo autenticado")
public class PainelController {
    private final PainelService painelService;

    @GetMapping("/indicadores")
    @Operation(summary = "Consultar indicadores do painel")
    public ResponseEntity<PainelDTO.Indicadores> indicadores() {
        return ResponseEntity.ok(painelService.indicadores());
    }

    @GetMapping("/sessoes-hoje")
    @Operation(summary = "Consultar atendimentos de hoje")
    public ResponseEntity<List<PainelDTO.SessaoHoje>> sessoesHoje() {
        return ResponseEntity.ok(painelService.sessoesHoje());
    }

    @GetMapping("/ritmo-mes")
    @Operation(summary = "Consultar ritmo do mês")
    public ResponseEntity<PainelDTO.RitmoMes> ritmoMes() {
        return ResponseEntity.ok(painelService.ritmoMes());
    }
}