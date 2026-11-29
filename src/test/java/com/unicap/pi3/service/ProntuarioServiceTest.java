package com.unicap.pi3.service;

import com.unicap.pi3.dto.ProntuarioRequestDTO;
import com.unicap.pi3.dto.ProntuarioResponseDTO;
import com.unicap.pi3.entity.Prontuario;
import com.unicap.pi3.repository.ProntuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProntuarioServiceTest {

    @Mock
    private ProntuarioRepository prontuarioRepository;

    @InjectMocks
    private ProntuarioService prontuarioService;

    @Test
    void deveBuscarProntuarioPorPacienteId() {
        Prontuario prontuario = new Prontuario();
        prontuario.setId(1L);
        prontuario.setPacienteId(10L);
        prontuario.setAbertoEm(LocalDate.of(2025, 3, 14));
        prontuario.setCidPrincipal("F41.1");

        when(prontuarioRepository.findByPacienteId(10L)).thenReturn(Optional.of(prontuario));

        ProntuarioResponseDTO resposta = prontuarioService.buscarPorPacienteId(10L);

        assertEquals(1L, resposta.getId());
        assertEquals(10L, resposta.getPacienteId());
        assertEquals("F41.1", resposta.getCidPrincipal());
    }

    @Test
    void deveRetornar404QuandoProntuarioNaoExistir() {
        when(prontuarioRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> prontuarioService.buscarPorId(99L));

        assertEquals(HttpStatus.NOT_FOUND, erro.getStatusCode());
    }

    @Test
    void deveAtualizarDadosClinicosDoProntuario() {
        Prontuario existente = new Prontuario();
        existente.setId(1L);
        existente.setPacienteId(10L);

        ProntuarioRequestDTO dto = new ProntuarioRequestDTO();
        dto.setAnamnese("Paciente relata ansiedade no trabalho.");
        dto.setObservacoesGerais("Sessões semanais.");
        dto.setCidPrincipal("F41.1");
        dto.setDescricaoCidPrincipal("Ansiedade generalizada");

        when(prontuarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(prontuarioRepository.save(any(Prontuario.class))).thenAnswer(inv -> inv.getArgument(0));

        ProntuarioResponseDTO atualizado = prontuarioService.atualizar(1L, dto);

        assertEquals("Paciente relata ansiedade no trabalho.", atualizado.getAnamnese());
        assertEquals("F41.1", atualizado.getCidPrincipal());
        assertNotNull(atualizado.getAtualizadoEm());
        verify(prontuarioRepository, times(1)).save(existente);
    }

    @Test
    void deveFiltrarCodigosCidPorTermo() {
        List<String> resultado = prontuarioService.buscarCid("F41.1");

        assertEquals(1, resultado.size());
        assertTrue(resultado.get(0).contains("Ansiedade generalizada"));
    }

    @Test
    void deveImpedirCriarProntuarioDuplicadoParaMesmoPaciente() {
        Prontuario jaExiste = new Prontuario();
        jaExiste.setPacienteId(10L);

        when(prontuarioRepository.findByPacienteId(10L)).thenReturn(Optional.of(jaExiste));

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> prontuarioService.criarProntuarioInicial(10L));

        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
    }
}
