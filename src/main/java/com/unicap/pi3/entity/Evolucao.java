package com.unicap.pi3.entity;

import java.time.OffsetDateTime;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import org.hibernate.annotations.CreationTimestamp;
import lombok.Getter;
import lombok.NoArgsConstructor;



@Getter
@NoArgsConstructor
@Entity
@Table(name = "evolucoes")
public class Evolucao {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "prontuario_id", nullable = false)
    private Long prontuarioId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prontuario_id", insertable = false, updatable = false)
    private Prontuario prontuario;

    @Column(name = "sessao_id", nullable = false)
    private Long sessaoId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sessao_id", insertable = false, updatable = false)
    private Sessao sessao;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String conteudo;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;


    public Evolucao(Long prontuarioId, Long sessaoId, String conteudo) {
    this.prontuarioId = prontuarioId;
    this.sessaoId = sessaoId;
    this.conteudo = conteudo;
}

}
