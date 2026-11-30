package com.unicap.pi3.service;

import com.unicap.pi3.dto.EvolucaoRequestDTO;
import com.unicap.pi3.entity.Evolucao;
import com.unicap.pi3.entity.Paciente;
import com.unicap.pi3.entity.Prontuario;
import com.unicap.pi3.entity.Sessao;
import com.unicap.pi3.exception.AcessoNegadoException;
import com.unicap.pi3.exception.RegraNegocioException;
import com.unicap.pi3.exception.RecursoNaoEncontradoException;
import com.unicap.pi3.repository.EvolucaoRepository;
import com.unicap.pi3.repository.PacienteRepository;
import com.unicap.pi3.repository.ProntuarioRepository;
import com.unicap.pi3.repository.SessaoRepository;
import com.unicap.pi3.security.UsuarioAutenticadoProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EvolucaoServiceTest {

    @Mock private EvolucaoRepository evolucaoRepository;
    @Mock private ProntuarioRepository prontuarioRepository;
    @Mock private SessaoRepository sessaoRepository;
    @Mock private PacienteRepository pacienteRepository;
    @Mock private UsuarioAutenticadoProvider usuarioAutenticadoProvider;

    private EvolucaoService service;

    @BeforeEach
    void preparar() {
        service = new EvolucaoService(evolucaoRepository, prontuarioRepository,
                sessaoRepository, pacienteRepository, usuarioAutenticadoProvider);
    }

    @Test
    void registraEvolucaoParaSessaoConcluidaDoMesmoPaciente() {
        permitirAcesso();
        when(sessaoRepository.findById(30L)).thenReturn(Optional.of(sessao(10L, 2L, "CONCLUIDA")));
        when(evolucaoRepository.saveAndFlush(any(Evolucao.class))).thenAnswer(invocation -> {
            Evolucao salva = invocation.getArgument(0);
            ReflectionTestUtils.setField(salva, "id", 40L);
            return salva;
        });

        var resposta = service.registrar(new EvolucaoRequestDTO(20L, 30L, "  Atendimento realizado.  "));

        assertEquals(40L, resposta.id());
        assertEquals(20L, resposta.prontuarioId());
        assertEquals(30L, resposta.sessaoId());
        assertEquals("Atendimento realizado.", resposta.conteudo());
    }

    @Test
    void recusaSessaoDeOutroPaciente() {
        permitirAcesso();
        when(sessaoRepository.findById(30L)).thenReturn(Optional.of(sessao(11L, 2L, "CONCLUIDA")));

        assertThrows(RegraNegocioException.class,
                () -> service.registrar(new EvolucaoRequestDTO(20L, 30L, "Texto")));
        verify(evolucaoRepository, never()).saveAndFlush(any());
    }

    @Test
    void recusaSessaoNaoConcluida() {
        permitirAcesso();
        when(sessaoRepository.findById(30L)).thenReturn(Optional.of(sessao(10L, 2L, "AGENDADA")));

        assertThrows(RegraNegocioException.class,
                () -> service.registrar(new EvolucaoRequestDTO(20L, 30L, "Texto")));
        verify(evolucaoRepository, never()).saveAndFlush(any());
    }

    @Test
    void recusaSessaoDeOutroPsicologo() {
        permitirAcesso();
        when(sessaoRepository.findById(30L)).thenReturn(Optional.of(sessao(10L, 3L, "CONCLUIDA")));

        assertThrows(AcessoNegadoException.class,
                () -> service.registrar(new EvolucaoRequestDTO(20L, 30L, "Texto")));
        verify(evolucaoRepository, never()).saveAndFlush(any());
    }

    @Test
    void recusaCadastroQuandoPacienteNaoExiste() {
        when(usuarioAutenticadoProvider.obterPsicologoId()).thenReturn(2L);
        when(prontuarioRepository.findById(20L)).thenReturn(Optional.of(prontuario()));
        when(pacienteRepository.existsById(10L)).thenReturn(false);

        assertThrows(RecursoNaoEncontradoException.class,
                () -> service.registrar(new EvolucaoRequestDTO(20L, 30L, "Texto")));
        verify(sessaoRepository, never()).findById(any());
    }

    @Test
    void listaSomenteHistoricoDasSessoesDoPsicologoEmOrdemCronologica() {
        permitirAcesso();
        when(evolucaoRepository.findByProntuarioIdAndPsicologoId(eq(20L), eq(2L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(new Evolucao(20L, 30L, "Texto"))));

        var pagina = service.listarPorProntuario(20L, PageRequest.of(0, 10));

        assertEquals(1, pagina.getTotalElements());
        assertEquals(20L, pagina.getContent().getFirst().prontuarioId());
        org.mockito.ArgumentCaptor<Pageable> captor = org.mockito.ArgumentCaptor.forClass(Pageable.class);
        verify(evolucaoRepository).findByProntuarioIdAndPsicologoId(eq(20L), eq(2L), captor.capture());
        assertEquals("criadoEm", captor.getValue().getSort().iterator().next().getProperty());
        assertTrue(captor.getValue().getSort().iterator().next().isAscending());
    }

    @Test
    void recusaListagemQuandoPsicologoNaoPossuiVinculoComPaciente() {
        when(usuarioAutenticadoProvider.obterPsicologoId()).thenReturn(2L);
        when(prontuarioRepository.findById(20L)).thenReturn(Optional.of(prontuario()));
        when(pacienteRepository.existsById(10L)).thenReturn(true);
        when(pacienteRepository.possuiVinculoComPsicologo(10L, 2L)).thenReturn(false);

        assertThrows(AcessoNegadoException.class,
                () -> service.listarPorProntuario(20L, PageRequest.of(0, 10)));
        verify(evolucaoRepository, never()).findByProntuarioIdAndPsicologoId(any(), any(), any());
    }

    @Test
    void recusaConsultaPorIdQuandoPacienteNaoExiste() {
        when(usuarioAutenticadoProvider.obterPsicologoId()).thenReturn(2L);
        Evolucao evolucao = new Evolucao(20L, 30L, "Texto");
        when(evolucaoRepository.findById(40L)).thenReturn(Optional.of(evolucao));
        when(prontuarioRepository.findById(20L)).thenReturn(Optional.of(prontuario()));
        when(pacienteRepository.existsById(10L)).thenReturn(false);

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(40L));
    }

    @Test
    void recusaConsultaPorIdQuandoEvolucaoPertenceASessaoDeOutroPsicologo() {
        permitirAcesso();
        Evolucao evolucao = new Evolucao(20L, 30L, "Texto");
        when(evolucaoRepository.findById(40L)).thenReturn(Optional.of(evolucao));
        when(sessaoRepository.findById(30L)).thenReturn(Optional.of(sessao(10L, 99L, "CONCLUIDA")));

        assertThrows(AcessoNegadoException.class, () -> service.buscarPorId(40L));
    }

    @Test
    void permiteConsultaPorIdQuandoEvolucaoPertenceASessaoDoPsicologo() {
        permitirAcesso();
        Evolucao evolucao = new Evolucao(20L, 30L, "Texto");
        ReflectionTestUtils.setField(evolucao, "id", 40L);
        when(evolucaoRepository.findById(40L)).thenReturn(Optional.of(evolucao));
        when(sessaoRepository.findById(30L)).thenReturn(Optional.of(sessao(10L, 2L, "CONCLUIDA")));

        var resposta = service.buscarPorId(40L);

        assertEquals(40L, resposta.id());
        assertEquals(30L, resposta.sessaoId());
    }

    private void permitirAcesso() {
        when(usuarioAutenticadoProvider.obterPsicologoId()).thenReturn(2L);
        when(prontuarioRepository.findById(20L)).thenReturn(Optional.of(prontuario()));
        when(pacienteRepository.existsById(10L)).thenReturn(true);
        when(pacienteRepository.possuiVinculoComPsicologo(10L, 2L)).thenReturn(true);
    }

    private Prontuario prontuario() {
        Prontuario prontuario = new Prontuario();
        prontuario.setId(20L);
        prontuario.setPacienteId(10L);
        return prontuario;
    }

    private Sessao sessao(Long pacienteId, Long psicologoId, String status) {
        return Sessao.builder().id(30L).pacienteId(pacienteId)
                .psicologoId(psicologoId).status(status).build();
    }
}
