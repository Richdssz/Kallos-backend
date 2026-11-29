package com.unicap.pi3.controller;

import com.unicap.pi3.dto.EvolucaoRequestDTO;
import com.unicap.pi3.dto.EvolucaoResponseDTO;
import com.unicap.pi3.exception.GlobalExceptionHandler;
import com.unicap.pi3.service.EvolucaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.OffsetDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class EvolucaoControllerTest {
    private EvolucaoService service;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        service = mock(EvolucaoService.class);
        mvc = MockMvcBuilders.standaloneSetup(new EvolucaoController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void retorna201ELocalizacaoAoCadastrar() throws Exception {
        when(service.registrar(any(EvolucaoRequestDTO.class)))
                .thenReturn(new EvolucaoResponseDTO(40L, 20L, 30L, "Texto", OffsetDateTime.now()));

        mvc.perform(post("/api/evolucoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"prontuarioId\":20,\"sessaoId\":30,\"conteudo\":\"Texto\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/evolucoes/40"))
                .andExpect(jsonPath("$.id").value(40));
    }

    @Test
    void recusaConteudoEmBranco() throws Exception {
        mvc.perform(post("/api/evolucoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"prontuarioId\":20,\"sessaoId\":30,\"conteudo\":\"   \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void naoPermiteEdicaoOuExclusao() throws Exception {
        mvc.perform(put("/api/evolucoes/40")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isMethodNotAllowed());
        mvc.perform(delete("/api/evolucoes/40"))
                .andExpect(status().isMethodNotAllowed());
    }
}
