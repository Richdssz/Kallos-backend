package com.unicap.pi3.service;

import com.unicap.pi3.dto.ProntuarioRequestDTO;
import com.unicap.pi3.dto.ProntuarioResponseDTO;
import com.unicap.pi3.entity.Prontuario;
import com.unicap.pi3.exception.AcessoNegadoException;
import com.unicap.pi3.exception.RecursoNaoEncontradoException;
import com.unicap.pi3.repository.PacienteRepository;
import com.unicap.pi3.repository.ProntuarioRepository;
import com.unicap.pi3.security.UsuarioAutenticadoProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private UsuarioAutenticadoProvider usuarioAutenticadoProvider;

    @InjectMocks
    private ProntuarioService prontuarioService;

    @Test
    void deveBuscarProntuarioPorPacienteIdQuandoPsicologoPossuiVinculo() {
        Prontuario prontuario = new Prontuario();
        prontuario.setId(1L);
        prontuario.setPacienteId(10L);
        prontuario.setAbertoEm(LocalDate.of(2025, 3, 14));
        prontuario.setCidPrincipal("F41.1");

        when(usuarioAutenticadoProvider.obterPsicologoId()).thenReturn(2L);
        when(pacienteRepository.existsById(10L)).thenReturn(true);
        when(pacienteRepository.possuiVinculoComPsicologo(10L, 2L)).thenReturn(true);
        when(prontuarioRepository.findByPacienteId(10L)).thenReturn(Optional.of(prontuario));

        ProntuarioResponseDTO resposta = prontuarioService.buscarPorPacienteId(10L);

        assertEquals(1L, resposta.getId());
        assertEquals(10L, resposta.getPacienteId());
        assertEquals("F41.1", resposta.getCidPrincipal());
    }

    @Test
    void deveLancar403QuandoPsicologoNaoPossuiVinculoComPaciente() {
        when(usuarioAutenticadoProvider.obterPsicologoId()).thenReturn(2L);
        when(pacienteRepository.existsById(10L)).thenReturn(true);
        when(pacienteRepository.possuiVinculoComPsicologo(10L, 2L)).thenReturn(false);

        assertThrows(AcessoNegadoException.class, () -> prontuarioService.buscarPorPacienteId(10L));
    }

    @Test
    void deveLancar404QuandoPacienteNaoExistirAoBuscarProntuario() {
        when(usuarioAutenticadoProvider.obterPsicologoId()).thenReturn(2L);
        when(pacienteRepository.existsById(10L)).thenReturn(false);

        assertThrows(RecursoNaoEncontradoException.class, () -> prontuarioService.buscarPorPacienteId(10L));
    }

    @Test
    void deveLancar404QuandoProntuarioNaoExistir() {
        when(prontuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> prontuarioService.buscarPorId(99L));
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

        when(usuarioAutenticadoProvider.obterPsicologoId()).thenReturn(2L);
        when(pacienteRepository.existsById(10L)).thenReturn(true);
        when(pacienteRepository.possuiVinculoComPsicologo(10L, 2L)).thenReturn(true);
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
    void deveReaproveitarProntuarioQuandoJaExistirParaOMesmoPaciente() {
        Prontuario jaExiste = new Prontuario();
        jaExiste.setId(5L);
        jaExiste.setPacienteId(10L);

        when(prontuarioRepository.findByPacienteId(10L)).thenReturn(Optional.of(jaExiste));

        ProntuarioResponseDTO resposta = prontuarioService.criarProntuarioInicial(10L);

        assertEquals(5L, resposta.getId());
        verify(prontuarioRepository, never()).save(any(Prontuario.class));
    }
}
