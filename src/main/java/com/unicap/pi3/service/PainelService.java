package com.unicap.pi3.service;

import com.unicap.pi3.dto.PainelDTO;
import com.unicap.pi3.entity.Paciente;
import com.unicap.pi3.entity.Sessao;
import com.unicap.pi3.repository.PacienteRepository;
import com.unicap.pi3.repository.ProntuarioRepository;
import com.unicap.pi3.repository.SessaoRepository;
import com.unicap.pi3.security.UsuarioAutenticadoProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PainelService {
    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    private static final Locale PORTUGUES = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter INTERVALO = DateTimeFormatter.ofPattern("dd MMM", PORTUGUES);

    private final PacienteRepository pacienteRepository;
    private final ProntuarioRepository prontuarioRepository;
    private final SessaoRepository sessaoRepository;
    private final UsuarioAutenticadoProvider usuarioAutenticadoProvider;

    @Transactional(readOnly = true)
    public PainelDTO.Indicadores indicadores() {
        Long psicologoId = usuarioAutenticadoProvider.obterPsicologoId();
        LocalDate hoje = LocalDate.now(FUSO);
        LocalDate inicioMes = hoje.withDayOfMonth(1);
        List<Sessao> mes = buscarSessoes(psicologoId, inicioMes, inicioMes.plusMonths(1));
        List<Sessao> dia = mes.stream()
                .filter(s -> dataLocal(s).equals(hoje))
                .toList();
        return new PainelDTO.Indicadores(
                pacienteRepository.contarAtivosDoPsicologo(psicologoId),
                pacienteRepository.contarNovosAtivosDoPsicologo(psicologoId,
                        inicio(inicioMes), inicio(inicioMes.plusMonths(1))),
                mes.stream().filter(s -> !status(s, "CANCELADA")).count(),
                mes.stream().filter(this::prevista).count(),
                dia.stream().filter(s -> status(s, "CONCLUIDA")).count(),
                dia.stream().filter(this::prevista).count(),
                prontuarioRepository.contarAtualizadosDoPsicologo(psicologoId,
                        inicio(hoje.minusDays(6)), inicio(hoje.plusDays(1)))
        );
    }

    @Transactional(readOnly = true)
    public List<PainelDTO.SessaoHoje> sessoesHoje() {
        Long psicologoId = usuarioAutenticadoProvider.obterPsicologoId();
        LocalDate hoje = LocalDate.now(FUSO);
        List<Sessao> sessoes = buscarSessoes(psicologoId, hoje, hoje.plusDays(1)).stream()
                .filter(s -> !status(s, "CANCELADA"))
                .toList();
        Map<Long, String> nomes = pacienteRepository.findAllById(
                        sessoes.stream().map(Sessao::getPacienteId).distinct().toList())
                .stream().collect(Collectors.toMap(Paciente::getId, Paciente::getNome));
        return sessoes.stream().map(s -> new PainelDTO.SessaoHoje(
                s.getId(), s.getInicioEm().atZoneSameInstant(FUSO)
                        .format(DateTimeFormatter.ofPattern("HH:mm")),
                Duration.between(s.getInicioEm(), s.getFimEm()).toMinutes(),
                s.getPacienteId(), nomes.getOrDefault(s.getPacienteId(), "Paciente"),
                "ONLINE".equalsIgnoreCase(s.getModalidade()) ? "online" : "presencial",
                statusPainel(s.getStatus())
        )).toList();
    }

    @Transactional(readOnly = true)
    public PainelDTO.RitmoMes ritmoMes() {
        Long psicologoId = usuarioAutenticadoProvider.obterPsicologoId();
        LocalDate inicioMes = LocalDate.now(FUSO).withDayOfMonth(1);
        List<Sessao> mes = buscarSessoes(psicologoId, inicioMes, inicioMes.plusMonths(1));
        List<Sessao> anterior = buscarSessoes(psicologoId, inicioMes.minusMonths(1), inicioMes);
        long concluidasAnteriores = anterior.stream().filter(s -> status(s, "CONCLUIDA")).count();
        return montarRitmo(mes, inicioMes, concluidasAnteriores);
    }

    PainelDTO.RitmoMes montarRitmo(List<Sessao> sessoes, LocalDate inicioMes, long concluidasAnteriores) {
        LocalDate fimMes = inicioMes.plusMonths(1);
        LocalDate inicioSemana = inicioMes;
        int numero = 1;
        List<PainelDTO.Semana> semanas = new java.util.ArrayList<>();
        while (inicioSemana.isBefore(fimMes)) {
            LocalDate fimSemana = inicioSemana.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
            if (fimSemana.isAfter(fimMes)) fimSemana = fimMes;
            LocalDate primeiro = inicioSemana;
            LocalDate depois = fimSemana;
            long realizadas = sessoes.stream()
                    .filter(s -> status(s, "CONCLUIDA"))
                    .filter(s -> !dataLocal(s).isBefore(primeiro) && dataLocal(s).isBefore(depois))
                    .count();
            semanas.add(new PainelDTO.Semana(numero, "Sem " + numero,
                    primeiro.format(INTERVALO) + "–" + depois.minusDays(1).format(INTERVALO),
                    realizadas, false));
            inicioSemana = fimSemana;
            numero++;
        }
        long total = semanas.stream().mapToLong(PainelDTO.Semana::realizadas).sum();
        long maior = semanas.stream().mapToLong(PainelDTO.Semana::realizadas).max().orElse(0);
        int picoNumero = semanas.stream().filter(s -> s.realizadas() == maior && maior > 0)
                .mapToInt(PainelDTO.Semana::semanaNumero).findFirst().orElse(0);
        List<PainelDTO.Semana> marcadas = semanas.stream()
                .map(s -> new PainelDTO.Semana(s.semanaNumero(), s.label(), s.intervalo(),
                        s.realizadas(), s.semanaNumero() == picoNumero)).toList();
        PainelDTO.Semana pico = marcadas.stream().filter(PainelDTO.Semana::ehMaiorVolume).findFirst().orElse(null);
        Double variacao = concluidasAnteriores == 0 ? null
                : Math.round((total - concluidasAnteriores) * 1000.0 / concluidasAnteriores) / 10.0;
        String referencia = inicioMes.format(DateTimeFormatter.ofPattern("MMMM 'de' yyyy", PORTUGUES));
        referencia = Character.toUpperCase(referencia.charAt(0)) + referencia.substring(1);
        return new PainelDTO.RitmoMes(referencia, marcadas, total,
                sessoes.stream().filter(this::prevista).count(),
                Math.round(total * 10.0 / semanas.size()) / 10.0, variacao,
                pico == null ? null : pico.label() + " (" + pico.intervalo() + ")",
                pico == null ? 0 : pico.realizadas());
    }

    private List<Sessao> buscarSessoes(Long psicologoId, LocalDate de, LocalDate ate) {
        return sessaoRepository.buscarPorPeriodoEFiltros(psicologoId, inicio(de), inicio(ate), 0L, "");
    }

    private OffsetDateTime inicio(LocalDate data) {
        return data.atStartOfDay(FUSO).toOffsetDateTime();
    }

    private LocalDate dataLocal(Sessao sessao) {
        return sessao.getInicioEm().atZoneSameInstant(FUSO).toLocalDate();
    }

    private boolean prevista(Sessao sessao) {
        return status(sessao, "AGENDADA") || status(sessao, "EM_ANDAMENTO");
    }

    private boolean status(Sessao sessao, String status) {
        return status.equalsIgnoreCase(sessao.getStatus());
    }

    private String statusPainel(String status) {
        if ("CONCLUIDA".equalsIgnoreCase(status)) return "concluida";
        if ("EM_ANDAMENTO".equalsIgnoreCase(status)) return "em_andamento";
        return "agendada";
    }
}