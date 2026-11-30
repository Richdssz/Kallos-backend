package com.unicap.pi3.dto;

import java.util.List;

public final class PainelDTO {
    private PainelDTO() {}

    public record Indicadores(long pacientesAtivos, long novosPacientesMes,
            long sessoesNoMes, long sessoesAgendadasMes,
            long atendimentosHojeRealizados, long atendimentosHojePrevistos,
            long prontuariosAtualizados7Dias) {}

    public record SessaoHoje(Long id, String horario, long duracaoMinutos,
            Long pacienteId, String pacienteNome, String modalidade, String status) {}

    public record Semana(int semanaNumero, String label, String intervalo,
            long realizadas, boolean ehMaiorVolume) {}

    public record RitmoMes(String mesReferencia, List<Semana> semanas,
            long totalConcluidas, long totalPendentes, double mediaSemanal,
            Double variacaoMesAnteriorPercentual, String semanaPicoLabel,
            long semanaPicoQuantidade) {}
}