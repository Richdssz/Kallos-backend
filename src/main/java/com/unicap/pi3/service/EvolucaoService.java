package com.unicap.pi3.service;

import com.unicap.pi3.dto.EvolucaoRequestDTO;
import com.unicap.pi3.dto.EvolucaoResponseDTO;
import com.unicap.pi3.entity.Evolucao;
import com.unicap.pi3.entity.Prontuario;
import com.unicap.pi3.entity.Sessao;
import com.unicap.pi3.exception.AcessoNegadoException;
import com.unicap.pi3.exception.RecursoNaoEncontradoException;
import com.unicap.pi3.exception.RegraNegocioException;
import com.unicap.pi3.repository.EvolucaoRepository;
import com.unicap.pi3.repository.PacienteRepository;
import com.unicap.pi3.repository.ProntuarioRepository;
import com.unicap.pi3.repository.SessaoRepository;
import com.unicap.pi3.security.UsuarioAutenticadoProvider;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class EvolucaoService {
    private final EvolucaoRepository evolucaoRepository;
    private final ProntuarioRepository prontuarioRepository;
    private final SessaoRepository sessaoRepository;
    private final PacienteRepository pacienteRepository;
    private final UsuarioAutenticadoProvider usuarioAutenticadoProvider;

    @Transactional
    public EvolucaoResponseDTO registrar(EvolucaoRequestDTO dados) {
        Long psicologoId = usuarioAutenticadoProvider.obterPsicologoId();
        Prontuario prontuario = buscarProntuario(dados.prontuarioId());
        validarAcesso(prontuario.getPacienteId(), psicologoId);

        Sessao sessao = sessaoRepository.findById(dados.sessaoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sessão não encontrada."));

        if (!prontuario.getPacienteId().equals(sessao.getPacienteId())) {
            throw new RegraNegocioException("A sessão não pertence ao paciente do prontuário.");
        }
        if (!psicologoId.equals(sessao.getPsicologoId())) {
            throw new AcessoNegadoException("Você não pode registrar evolução para esta sessão.");
        }
        if (!"CONCLUIDA".equalsIgnoreCase(sessao.getStatus())) {
            throw new RegraNegocioException("A sessão precisa estar concluída para registrar uma evolução.");
        }
        if (dados.conteudo() == null || dados.conteudo().isBlank()) {
            throw new RegraNegocioException("Conteúdo da evolução é obrigatório.");
        }

        Evolucao evolucao = evolucaoRepository.saveAndFlush(
                new Evolucao(prontuario.getId(), sessao.getId(), dados.conteudo().trim()));
        return converterParaDTO(evolucao);
    }

    @Transactional(readOnly = true)
    public Page<EvolucaoResponseDTO> listarPorProntuario(Long prontuarioId, Pageable pageable) {
        Long psicologoId = usuarioAutenticadoProvider.obterPsicologoId();
        Prontuario prontuario = buscarProntuario(prontuarioId);
        validarAcesso(prontuario.getPacienteId(), psicologoId);

        Pageable ordenado = PageRequest.of(
                pageable.isPaged() ? pageable.getPageNumber() : 0,
                pageable.isPaged() ? pageable.getPageSize() : 20,
                Sort.by(Sort.Order.asc("criadoEm"), Sort.Order.asc("id")));
        return evolucaoRepository.findByProntuarioIdAndPsicologoId(prontuarioId, psicologoId, ordenado)
                .map(this::converterParaDTO);
    }

    @Transactional(readOnly = true)
    public EvolucaoResponseDTO buscarPorId(Long id) {
        Long psicologoId = usuarioAutenticadoProvider.obterPsicologoId();
        Evolucao evolucao = evolucaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evolução não encontrada."));
        Prontuario prontuario = buscarProntuario(evolucao.getProntuarioId());
        validarAcesso(prontuario.getPacienteId(), psicologoId);

        Sessao sessao = sessaoRepository.findById(evolucao.getSessaoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sessão não encontrada."));
        if (!psicologoId.equals(sessao.getPsicologoId())) {
            throw new AcessoNegadoException("Você não tem permissão para visualizar esta evolução.");
        }
        return converterParaDTO(evolucao);
    }

    private Prontuario buscarProntuario(Long id) {
        return prontuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Prontuário não encontrado."));
    }

    private void validarAcesso(Long pacienteId, Long psicologoId) {
        if (!pacienteRepository.existsById(pacienteId)) {
            throw new RecursoNaoEncontradoException("Paciente não encontrado.");
        }
        if (!pacienteRepository.possuiVinculoComPsicologo(pacienteId, psicologoId)) {
            throw new AcessoNegadoException("Você não possui vínculo com este paciente.");
        }
    }

    private EvolucaoResponseDTO converterParaDTO(Evolucao evolucao) {
        return new EvolucaoResponseDTO(
                evolucao.getId(), evolucao.getProntuarioId(), evolucao.getSessaoId(),
                evolucao.getConteudo(), evolucao.getCriadoEm());
    }
}
