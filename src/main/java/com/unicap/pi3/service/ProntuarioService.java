package com.unicap.pi3.service;

import com.unicap.pi3.dto.ProntuarioRequestDTO;
import com.unicap.pi3.dto.ProntuarioResponseDTO;
import com.unicap.pi3.entity.Prontuario;
import com.unicap.pi3.exception.AcessoNegadoException;
import com.unicap.pi3.exception.ConflitoNegocioException;
import com.unicap.pi3.exception.RecursoNaoEncontradoException;
import com.unicap.pi3.repository.PacienteRepository;
import com.unicap.pi3.repository.ProntuarioRepository;
import com.unicap.pi3.security.UsuarioAutenticadoProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProntuarioService {

    private final ProntuarioRepository prontuarioRepository;
    private final PacienteRepository pacienteRepository;
    private final UsuarioAutenticadoProvider usuarioAutenticadoProvider;

    private static final List<String> CATALOGO_CID = List.of(
            "F41.1 — Ansiedade generalizada",
            "F41.0 — Transtorno de pânico",
            "F32.0 — Episódio depressivo leve",
            "F32.1 — Episódio depressivo moderado",
            "F43.1 — Estresse pós-traumático",
            "F43.2 — Transtornos de adaptação",
            "F40.1 — Fobias sociais",
            "F90.0 — TDAH",
            "Z73.0 — Esgotamento (Burnout)");

    @Transactional
    public ProntuarioResponseDTO criarProntuarioInicial(Long pacienteId) {
        if (prontuarioRepository.findByPacienteId(pacienteId).isPresent()) {
            throw new ConflitoNegocioException("Este paciente já possui prontuário cadastrado.");
        }

        Prontuario novo = new Prontuario();
        novo.setPacienteId(pacienteId);
        novo.setAbertoEm(LocalDate.now());
        novo.setCriadoEm(OffsetDateTime.now());
        novo.setAtualizadoEm(OffsetDateTime.now());

        return converterParaDTO(prontuarioRepository.save(novo));
    }

    @Transactional(readOnly = true)
    public ProntuarioResponseDTO buscarPorPacienteId(Long pacienteId) {
        validarAcessoAoPaciente(pacienteId);

        Prontuario prontuario = prontuarioRepository.findByPacienteId(pacienteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Prontuário não encontrado para este paciente."));

        return converterParaDTO(prontuario);
    }

    @Transactional(readOnly = true)
    public ProntuarioResponseDTO buscarPorId(Long id) {
        Prontuario prontuario = buscarEntidade(id);
        validarAcessoAoPaciente(prontuario.getPacienteId());
        return converterParaDTO(prontuario);
    }

    @Transactional
    public ProntuarioResponseDTO atualizar(Long id, ProntuarioRequestDTO dto) {
        Prontuario prontuario = buscarEntidade(id);
        validarAcessoAoPaciente(prontuario.getPacienteId());

        prontuario.setAnamnese(dto.getAnamnese());
        prontuario.setObservacoesGerais(dto.getObservacoesGerais());
        prontuario.setCidPrincipal(dto.getCidPrincipal());
        prontuario.setDescricaoCidPrincipal(dto.getDescricaoCidPrincipal());
        prontuario.setCidSecundario(dto.getCidSecundario());
        prontuario.setDescricaoCidSecundario(dto.getDescricaoCidSecundario());
        prontuario.setAtualizadoEm(OffsetDateTime.now());

        Prontuario salvo = prontuarioRepository.save(prontuario);
        return converterParaDTO(salvo);
    }

    public List<String> buscarCid(String termo) {
        if (termo == null || termo.isBlank()) {
            return CATALOGO_CID;
        }

        String filtro = termo.toLowerCase();
        List<String> resultados = new ArrayList<>();

        for (String cid : CATALOGO_CID) {
            if (cid.toLowerCase().contains(filtro)) {
                resultados.add(cid);
            }
        }

        return resultados;
    }

    private void validarAcessoAoPaciente(Long pacienteId) {
        Long psicologoId = usuarioAutenticadoProvider.obterPsicologoId();
        boolean possuiVinculo = pacienteRepository
                .findByIdAcessivelPorPsicologo(pacienteId, psicologoId)
                .isPresent();

        if (!possuiVinculo) {
            if (pacienteRepository.existsById(pacienteId)) {
                throw new AcessoNegadoException("Você não possui vínculo ativo com este paciente.");
            }
            throw new RecursoNaoEncontradoException("Paciente não encontrado.");
        }
    }

    private Prontuario buscarEntidade(Long id) {
        return prontuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Prontuário não encontrado."));
    }

    private ProntuarioResponseDTO converterParaDTO(Prontuario p) {
        return new ProntuarioResponseDTO(
                p.getId(),
                p.getPacienteId(),
                p.getAbertoEm(),
                p.getAnamnese(),
                p.getObservacoesGerais(),
                p.getCidPrincipal(),
                p.getDescricaoCidPrincipal(),
                p.getCidSecundario(),
                p.getDescricaoCidSecundario(),
                p.getAtualizadoEm());
    }
}
