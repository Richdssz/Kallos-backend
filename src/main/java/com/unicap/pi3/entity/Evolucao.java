package com.unicap.pi3.entity;

import java.time.OffsetDateTime;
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

    @Column(name = "sessao_id", nullable = false)
    private Long sessaoId;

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
