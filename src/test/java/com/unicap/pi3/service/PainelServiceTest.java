package com.unicap.pi3.service;

import com.unicap.pi3.entity.Paciente;
import com.unicap.pi3.entity.Sessao;
import com.unicap.pi3.repository.PacienteRepository;
import com.unicap.pi3.repository.ProntuarioRepository;
import com.unicap.pi3.repository.SessaoRepository;
import com.unicap.pi3.security.UsuarioAutenticadoProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PainelServiceTest {
    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    @Mock PacienteRepository pacienteRepository;
    @Mock ProntuarioRepository prontuarioRepository;
    @Mock SessaoRepository sessaoRepository;
    @Mock UsuarioAutenticadoProvider usuarioAutenticadoProvider;
    PainelService service;

    @BeforeEach
    void preparar() {
        service = new PainelService(pacienteRepository, prontuarioRepository,
                sessaoRepository, usuarioAutenticadoProvider);
    }

    @Test
    void contaSomenteSessoesNaoCanceladasDoPsicologo() {
        LocalDate hoje = LocalDate.now(FUSO);
        when(usuarioAutenticadoProvider.obterPsicologoId()).thenReturn(2L);
        when(sessaoRepository.buscarPorPeriodoEFiltros(eq(2L), any(), any(), eq(0L), eq("")))
                .thenReturn(List.of(
                        sessao(1L, hoje, "CONCLUIDA"),
                        sessao(2L, hoje, "AGENDADA"),
                        sessao(3L, hoje, "CANCELADA")));
        when(pacienteRepository.contarAtivosDoPsicologo(2L)).thenReturn(5L);
        when(pacienteRepository.contarNovosAtivosDoPsicologo(eq(2L), any(), any())).thenReturn(1L);
        when(prontuarioRepository.contarAtualizadosDoPsicologo(eq(2L), any(), any())).thenReturn(2L);

        var dados = service.indicadores();

        assertEquals(5, dados.pacientesAtivos());
        assertEquals(1, dados.novosPacientesMes());
        assertEquals(2, dados.sessoesNoMes());
        assertEquals(1, dados.sessoesAgendadasMes());
        assertEquals(1, dados.atendimentosHojeRealizados());
        assertEquals(1, dados.atendimentosHojePrevistos());
        assertEquals(2, dados.prontuariosAtualizados7Dias());
        verify(sessaoRepository).buscarPorPeriodoEFiltros(eq(2L), any(), any(), eq(0L), eq(""));
    }

    @Test
    void listaHojeSemCanceladasESemObservacoesClinicas() {
        LocalDate hoje = LocalDate.now(FUSO);
        when(usuarioAutenticadoProvider.obterPsicologoId()).thenReturn(2L);
        when(sessaoRepository.buscarPorPeriodoEFiltros(eq(2L), any(), any(), eq(0L), eq("")))
                .thenReturn(List.of(sessao(1L, hoje, "CONCLUIDA"), sessao(2L, hoje, "CANCELADA")));
        Paciente paciente = new Paciente();
        paciente.setId(10L);
        paciente.setNome("Ana Silva");
        when(pacienteRepository.findAllById(List.of(10L))).thenReturn(List.of(paciente));

        var sessoes = service.sessoesHoje();

        assertEquals(1, sessoes.size());
        assertEquals("Ana Silva", sessoes.getFirst().pacienteNome());
        assertEquals("concluida", sessoes.getFirst().status());
        assertEquals(50, sessoes.getFirst().duracaoMinutos());
    }

    @Test
    void separaSemanasDoMesESinalizaComparacaoIndisponivel() {
        LocalDate inicioMes = LocalDate.of(2026, 11, 1);
        var dados = service.montarRitmo(List.of(
                sessao(1L, LocalDate.of(2026, 11, 1), "CONCLUIDA"),
                sessao(2L, LocalDate.of(2026, 11, 2), "CONCLUIDA"),
                sessao(3L, LocalDate.of(2026, 11, 2), "CANCELADA")), inicioMes, 0);

        assertEquals(6, dados.semanas().size());
        assertEquals(1, dados.semanas().get(0).realizadas());
        assertEquals(1, dados.semanas().get(1).realizadas());
        assertEquals(2, dados.totalConcluidas());
        assertNull(dados.variacaoMesAnteriorPercentual());
    }

    private Sessao sessao(Long id, LocalDate data, String status) {
        OffsetDateTime inicio = data.atTime(10, 0).atZone(FUSO).toOffsetDateTime();
        return Sessao.builder().id(id).pacienteId(10L).psicologoId(2L)
                .inicioEm(inicio).fimEm(inicio.plusMinutes(50))
                .modalidade("ONLINE").status(status).build();
    }
}