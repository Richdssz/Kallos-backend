package com.unicap.pi3.service;

import com.unicap.pi3.entity.Sessao;
import com.unicap.pi3.exception.AcessoNegadoException;
import com.unicap.pi3.exception.RecursoNaoEncontradoException;
import com.unicap.pi3.exception.RegraNegocioException;
import com.unicap.pi3.repository.ConsultorioRepository;
import com.unicap.pi3.repository.EvolucaoRepository;
import com.unicap.pi3.repository.PacienteRepository;
import com.unicap.pi3.repository.PsicologoRepository;
import com.unicap.pi3.repository.SessaoRepository;
import com.unicap.pi3.security.UsuarioAutenticadoProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessaoServiceTest {

    @Mock
    private SessaoRepository sessaoRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private PsicologoRepository psicologoRepository;

    @Mock
    private EvolucaoRepository evolucaoRepository;

    @Mock
    private ConsultorioRepository consultorioRepository;

    @Mock
    private UsuarioAutenticadoProvider usuarioAutenticadoProvider;

    private SessaoService service;

    @BeforeEach
    void setUp() {
        service = new SessaoService(
                sessaoRepository,
                pacienteRepository,
                psicologoRepository,
                evolucaoRepository,
                consultorioRepository,
                usuarioAutenticadoProvider,
                List.of()
        );
        when(usuarioAutenticadoProvider.obterPsicologoId()).thenReturn(2L);
    }

    @Test
    @DisplayName("Deve excluir fisicamente sessão AGENDADA sem evolução vinculada")
    void deveExcluirSessaoAgendadaSemEvolucao() {
        Sessao sessao = criarSessao(10L, 2L, "AGENDADA");
        when(sessaoRepository.findByIdAndPsicologoId(10L, 2L)).thenReturn(Optional.of(sessao));
        when(evolucaoRepository.existsBySessaoId(10L)).thenReturn(false);

        service.excluir(10L);

        verify(sessaoRepository).delete(sessao);
    }

    @Test
    @DisplayName("Deve excluir fisicamente sessão CANCELADA sem evolução vinculada")
    void deveExcluirSessaoCanceladaSemEvolucao() {
        Sessao sessao = criarSessao(11L, 2L, "CANCELADA");
        when(sessaoRepository.findByIdAndPsicologoId(11L, 2L)).thenReturn(Optional.of(sessao));
        when(evolucaoRepository.existsBySessaoId(11L)).thenReturn(false);

        service.excluir(11L);

        verify(sessaoRepository).delete(sessao);
    }

    @Test
    @DisplayName("Deve bloquear exclusão de sessão CONCLUIDA")
    void deveBloquearExclusaoDeSessaoConcluida() {
        Sessao sessao = criarSessao(12L, 2L, "CONCLUIDA");
        when(sessaoRepository.findByIdAndPsicologoId(12L, 2L)).thenReturn(Optional.of(sessao));

        assertThrows(RegraNegocioException.class, () -> service.excluir(12L));
        verify(sessaoRepository, never()).delete(sessao);
    }

    @Test
    @DisplayName("Deve bloquear exclusão quando existir evolução clínica vinculada à sessão")
    void deveBloquearExclusaoQuandoExistirEvolucaoVinculada() {
        Sessao sessao = criarSessao(13L, 2L, "AGENDADA");
        when(sessaoRepository.findByIdAndPsicologoId(13L, 2L)).thenReturn(Optional.of(sessao));
        when(evolucaoRepository.existsBySessaoId(13L)).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> service.excluir(13L));
        verify(sessaoRepository, never()).delete(sessao);
    }

    @Test
    @DisplayName("Deve lançar AcessoNegadoException (403) ao tentar excluir sessão de outro psicólogo")
    void deveLancar403AoExcluirSessaoDeOutroPsicologo() {
        when(sessaoRepository.findByIdAndPsicologoId(14L, 2L)).thenReturn(Optional.empty());
        when(sessaoRepository.existsById(14L)).thenReturn(true);

        assertThrows(AcessoNegadoException.class, () -> service.excluir(14L));
    }

    @Test
    @DisplayName("Deve lançar RecursoNaoEncontradoException (404) ao tentar excluir sessão inexistente")
    void deveLancar404AoExcluirSessaoInexistente() {
        when(sessaoRepository.findByIdAndPsicologoId(99L, 2L)).thenReturn(Optional.empty());
        when(sessaoRepository.existsById(99L)).thenReturn(false);

        assertThrows(RecursoNaoEncontradoException.class, () -> service.excluir(99L));
    }

    private Sessao criarSessao(Long id, Long psicologoId, String status) {
        return Sessao.builder()
                .id(id)
                .pacienteId(1L)
                .psicologoId(psicologoId)
                .inicioEm(OffsetDateTime.now())
                .fimEm(OffsetDateTime.now().plusMinutes(50))
                .modalidade("PRESENCIAL")
                .valor(new BigDecimal("150.00"))
                .status(status)
                .build();
    }
}
