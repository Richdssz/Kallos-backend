package com.unicap.pi3.dto;

import jakarta.validation.constraints.Size;

public class ProntuarioRequestDTO {

    private String anamnese;
    private String observacoesGerais;

    @Size(max = 12, message = "O código do CID principal deve ter no máximo 12 caracteres.")
    private String cidPrincipal;

    @Size(max = 240, message = "A descrição do CID principal deve ter no máximo 240 caracteres.")
    private String descricaoCidPrincipal;

    @Size(max = 12, message = "O código do CID secundário deve ter no máximo 12 caracteres.")
    private String cidSecundario;

    @Size(max = 240, message = "A descrição do CID secundário deve ter no máximo 240 caracteres.")
    private String descricaoCidSecundario;

    public ProntuarioRequestDTO() {
    }

    public String getAnamnese() {
        return anamnese;
    }

    public void setAnamnese(String anamnese) {
        this.anamnese = anamnese;
    }

    public String getObservacoesGerais() {
        return observacoesGerais;
    }

    public void setObservacoesGerais(String observacoesGerais) {
        this.observacoesGerais = observacoesGerais;
    }

    public String getCidPrincipal() {
        return cidPrincipal;
    }

    public void setCidPrincipal(String cidPrincipal) {
        this.cidPrincipal = cidPrincipal;
    }

    public String getDescricaoCidPrincipal() {
        return descricaoCidPrincipal;
    }

    public void setDescricaoCidPrincipal(String descricaoCidPrincipal) {
        this.descricaoCidPrincipal = descricaoCidPrincipal;
    }

    public String getCidSecundario() {
        return cidSecundario;
    }

    public void setCidSecundario(String cidSecundario) {
        this.cidSecundario = cidSecundario;
    }

    public String getDescricaoCidSecundario() {
        return descricaoCidSecundario;
    }

    public void setDescricaoCidSecundario(String descricaoCidSecundario) {
        this.descricaoCidSecundario = descricaoCidSecundario;
    }
}
