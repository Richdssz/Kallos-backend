package com.unicap.pi3.service;

import com.unicap.pi3.dto.SessaoRequestDTO;
import com.unicap.pi3.dto.SessaoResponseDTO;
import com.unicap.pi3.entity.Paciente;
import com.unicap.pi3.entity.Psicologo;
import com.unicap.pi3.entity.Sessao;
import com.unicap.pi3.exception.AcessoNegadoException;
import com.unicap.pi3.repository.PacienteRepository;
import com.unicap.pi3.repository.PsicologoRepository;
import com.unicap.pi3.repository.SessaoRepository;
import com.unicap.pi3.security.UsuarioAutenticadoProvider;
import com.unicap.pi3.service.validacao.ValidadorSessao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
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
    private UsuarioAutenticadoProvider usuarioAutenticadoProvider;

    @Mock
    private ValidadorSessao validador;

    private SessaoService service;

    @BeforeEach
    void setUp() {
        service = new SessaoService(
                sessaoRepository,
                pacienteRepository,
                psicologoRepository,
                usuarioAutenticadoProvider,
                List.of(validador)
        );
        when(usuarioAutenticadoProvider.obterPsicologoId()).thenReturn(2L);
    }

    @Test
    @DisplayName("Deve listar apenas as sessões do psicólogo autenticado para o paciente")
    void deveListarApenasSessoesDoPsicologoAutenticadoPorPaciente() {
        Paciente paciente = Paciente.builder().id(10L).nome("Ana Silva").build();
        Sessao sessao = Sessao.builder()
                .id(30L)
                .pacienteId(10L)
                .psicologoId(2L)
                .inicioEm(OffsetDateTime.of(2026, 5, 10, 14, 0, 0, 0, ZoneOffset.of("-03:00")))
                .fimEm(OffsetDateTime.of(2026, 5, 10, 14, 50, 0, 0, ZoneOffset.of("-03:00")))
                .modalidade("PRESENCIAL")
                .status("AGENDADA")
                .valor(new BigDecimal("150.00"))
                .statusPagamento("PENDENTE")
                .build();

        when(pacienteRepository.findById(10L)).thenReturn(Optional.of(paciente));
        when(sessaoRepository.findByPacienteIdAndPsicologoIdOrderByInicioEmDesc(10L, 2L))
                .thenReturn(List.of(sessao));

        List<SessaoResponseDTO> resposta = service.listarPorPaciente(10L);

        assertEquals(1, resposta.size());
        assertEquals(30L, resposta.getFirst().id());
        assertEquals("Ana Silva", resposta.getFirst().pacienteNome());
        verify(sessaoRepository).findByPacienteIdAndPsicologoIdOrderByInicioEmDesc(10L, 2L);
    }

    @Test
    @DisplayName("Deve vincular psicólogo em psicologo_pacientes antes de salvar sessão ao agendar")
    void deveVincularPsicologoNoNNAntesDeSalvarSessaoAoAgendar() {
        Paciente paciente = Paciente.builder().id(10L).psicologoId(99L).nome("Ana Silva").build();
        Psicologo psicologo = new Psicologo();
        psicologo.setId(2L);

        SessaoRequestDTO dto = new SessaoRequestDTO(
                10L,
                LocalDate.of(2026, 5, 20),
                LocalTime.of(10, 0),
                50,
                "ONLINE",
                new BigDecimal("180.00"),
                "Primeira consulta"
        );

        when(pacienteRepository.findById(10L)).thenReturn(Optional.of(paciente));
        when(psicologoRepository.getReferenceById(2L)).thenReturn(psicologo);
        when(sessaoRepository.save(any(Sessao.class))).thenAnswer(inv -> {
            Sessao s = inv.getArgument(0);
            s.setId(50L);
            return s;
        });

        SessaoResponseDTO resposta = service.agendar(dto);

        assertEquals(50L, resposta.id());
        assertTrue(paciente.getPsicologos().stream().anyMatch(p -> Long.valueOf(2L).equals(p.getId())));

        InOrder ordem = inOrder(pacienteRepository, sessaoRepository);
        ordem.verify(pacienteRepository).saveAndFlush(paciente);
        ordem.verify(sessaoRepository).save(any(Sessao.class));
    }

    @Test
    @DisplayName("Deve lançar AcessoNegadoException (403) ao buscar sessão de outro psicólogo")
    void deveLancarAcessoNegadoAoBuscarSessaoDeOutroPsicologo() {
        when(sessaoRepository.findByIdAndPsicologoId(30L, 2L)).thenReturn(Optional.empty());
        when(sessaoRepository.existsById(30L)).thenReturn(true);

        assertThrows(AcessoNegadoException.class, () -> service.buscarPorId(30L));
    }
}
