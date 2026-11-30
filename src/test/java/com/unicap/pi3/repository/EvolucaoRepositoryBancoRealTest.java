package com.unicap.pi3.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "KALLOS_TESTE_BANCO_REAL", matches = "true")
class EvolucaoRepositoryBancoRealTest {

    @Autowired
    private EvolucaoRepository evolucaoRepository;

    @Test
    @Transactional(readOnly = true)
    void consultaPaginadaFuncionaNoPostgresReal() {
        var pagina = evolucaoRepository.findByProntuarioId(-1L, PageRequest.of(0, 1));
        assertTrue(pagina.isEmpty());
    }
}
