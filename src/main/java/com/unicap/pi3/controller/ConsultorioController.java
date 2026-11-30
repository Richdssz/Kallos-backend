package com.unicap.pi3.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.unicap.pi3.dto.ConsultorioLogoDTO;
import com.unicap.pi3.dto.ConsultorioRequestDTO;
import com.unicap.pi3.dto.ConsultorioResponseDTO;
import com.unicap.pi3.service.ConsultorioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/consultorio")
@RequiredArgsConstructor
@Tag(name = "Consultório", description = "Consulta e manutenção dos dados do consultório")
public class ConsultorioController {

    private final ConsultorioService consultorioService;

    @GetMapping
    @Operation(summary = "Consultar dados do consultório")
    public ResponseEntity<ConsultorioResponseDTO> buscar() {
        return ResponseEntity.ok(consultorioService.buscar());
    }

    @PostMapping
    @Operation(summary = "Cadastrar o consultório inicial")
    public ResponseEntity<ConsultorioResponseDTO> cadastrar(@Valid @RequestBody ConsultorioRequestDTO dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(consultorioService.cadastrar(dados));
    }

    @PutMapping
    @Operation(summary = "Atualizar os dados do consultório")
    public ResponseEntity<ConsultorioResponseDTO> atualizar(@Valid @RequestBody ConsultorioRequestDTO dados) {
        return ResponseEntity.ok(consultorioService.atualizar(dados));
    }

    @PutMapping("/logo")
    @Operation(summary = "Atualizar a referência do logotipo")
    public ResponseEntity<ConsultorioResponseDTO> atualizarLogo(@Valid @RequestBody ConsultorioLogoDTO dados) {
        return ResponseEntity.ok(consultorioService.atualizarLogo(dados));
    }
}
