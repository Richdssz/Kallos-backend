package com.unicap.pi3.entity;

import com.unicap.pi3.exception.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "sessoes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sessao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "paciente_id", nullable = false)
    private Long pacienteId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paciente_id", insertable = false, updatable = false)
    private Paciente paciente;

    @Column(name = "psicologo_id", nullable = false)
    private Long psicologoId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "psicologo_id", insertable = false, updatable = false)
    private Psicologo psicologo;

    @Column(name = "inicio_em", nullable = false)
    private OffsetDateTime inicioEm;

    @Column(name = "fim_em", nullable = false)
    private OffsetDateTime fimEm;

    @Column(nullable = false)
    private String modalidade;

    @Builder.Default
    @Column(nullable = false)
    private String status = "AGENDADA";

    @Column(nullable = false)
    private BigDecimal valor;

    @Column(name = "forma_pagamento")
    private String formaPagamento;

    @Builder.Default
    @Column(name = "status_pagamento", nullable = false)
    private String statusPagamento = "PENDENTE";

    @Column(name = "pago_em")
    private OffsetDateTime pagoEm;

    private String observacoes;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    public static final String STATUS_AGENDADA = "AGENDADA";
    public static final String STATUS_EM_ANDAMENTO = "EM_ANDAMENTO";
    public static final String STATUS_CONCLUIDA = "CONCLUIDA";
    public static final String STATUS_CANCELADA = "CANCELADA";

    public boolean sobrepoe(OffsetDateTime inicio, OffsetDateTime fim) {
        return this.inicioEm.isBefore(fim) && this.fimEm.isAfter(inicio);
    }

    public boolean isAgendada() {
        return STATUS_AGENDADA.equalsIgnoreCase(this.status);
    }

    public boolean isEmAndamento() {
        return STATUS_EM_ANDAMENTO.equalsIgnoreCase(this.status);
    }

    public boolean isCancelada() {
        return STATUS_CANCELADA.equalsIgnoreCase(this.status);
    }

    public void iniciarAtendimento() {
        if (!isAgendada()) {
            throw new RegraNegocioException("Somente sessões agendadas podem iniciar atendimento.");
        }
        this.status = STATUS_EM_ANDAMENTO;
    }

    public void concluir() {
        this.status = STATUS_CONCLUIDA;
    }

    public void cancelar() {
        this.status = STATUS_CANCELADA;
    }

    public void registrarPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
        this.statusPagamento = "PAGO";
        this.pagoEm = OffsetDateTime.now();
    }

    public void marcarPagamentoPendente() {
        this.statusPagamento = "PENDENTE";
        this.formaPagamento = null;
        this.pagoEm = null;
    }
}
