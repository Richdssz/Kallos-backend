package com.unicap.pi3.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "KALLOS_TESTE_BANCO_REAL", matches = "true")
class PainelRepositoryBancoRealTest {
    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    @Autowired PacienteRepository pacienteRepository;
    @Autowired ProntuarioRepository prontuarioRepository;

    @Test
    @Transactional(readOnly = true)
    void consultasDeContagemFuncionamNoPostgres() {
        var inicio = LocalDate.of(2026, 11, 1).atStartOfDay(FUSO).toOffsetDateTime();
        var fim = inicio.plusMonths(1);
        assertEquals(0, pacienteRepository.contarAtivosDoPsicologo(-1L));
        assertEquals(0, pacienteRepository.contarNovosAtivosDoPsicologo(-1L, inicio, fim));
        assertEquals(0, prontuarioRepository.contarAtualizadosDoPsicologo(-1L, inicio, fim));
    }
}