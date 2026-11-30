package com.unicap.pi3.entity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "consultorio")
@Getter
@Setter
@NoArgsConstructor
public class Consultorio {

    @Id
    @Column(name = "id")
    private Short id;

    @Column(name = "razao_social", nullable = false)
    private String razaoSocial;

    private String endereco;

    private String telefone;

    @Column(name = "valor_padrao_sessao", nullable = false)
    private BigDecimal valorPadraoSessao;

    private String logo;

    @Column(name = "criado_em", insertable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em", insertable = false, updatable = false)
    private OffsetDateTime atualizadoEm;

}
