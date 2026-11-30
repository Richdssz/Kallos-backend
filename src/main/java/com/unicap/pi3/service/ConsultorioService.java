package com.unicap.pi3.service;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unicap.pi3.dto.ConsultorioLogoDTO;
import com.unicap.pi3.dto.ConsultorioRequestDTO;
import com.unicap.pi3.dto.ConsultorioResponseDTO;
import com.unicap.pi3.entity.Consultorio;
import com.unicap.pi3.entity.Usuario;
import com.unicap.pi3.exception.AcessoNegadoException;
import com.unicap.pi3.exception.ConflitoException;
import com.unicap.pi3.exception.RecursoNaoEncontradoException;
import com.unicap.pi3.repository.ConsultorioRepository;
import com.unicap.pi3.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConsultorioService {

    private static final Short ID_CONSULTORIO_UNICO = 1;

    private final ConsultorioRepository consultorioRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public ConsultorioResponseDTO buscar() {
        return converter(consultorioRepository.findById(ID_CONSULTORIO_UNICO)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Consultório não encontrado.")));
    }

    @Transactional
    public ConsultorioResponseDTO cadastrar(ConsultorioRequestDTO dados) {
        exigirAdministrador();
        if (consultorioRepository.existsById(ID_CONSULTORIO_UNICO)) {
            throw new ConflitoException("O consultório já foi cadastrado.");
        }

        Consultorio consultorio = new Consultorio();
        consultorio.setId(ID_CONSULTORIO_UNICO);
        preencher(consultorio, dados);
        return converter(consultorioRepository.save(consultorio));
    }

    @Transactional
    public ConsultorioResponseDTO atualizar(ConsultorioRequestDTO dados) {
        exigirAdministrador();
        Consultorio consultorio = consultorioRepository.findById(ID_CONSULTORIO_UNICO)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Consultório não encontrado."));
        preencher(consultorio, dados);
        return converter(consultorioRepository.save(consultorio));
    }

    @Transactional
    public ConsultorioResponseDTO atualizarLogo(ConsultorioLogoDTO dados) {
        exigirAdministrador();
        Consultorio consultorio = consultorioRepository.findById(ID_CONSULTORIO_UNICO)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Consultório não encontrado."));
        consultorio.setLogo(dados.logo().trim());
        return converter(consultorioRepository.save(consultorio));
    }

    private void exigirAdministrador() {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (!(autenticacao instanceof JwtAuthenticationToken jwt) || !autenticacao.isAuthenticated()) {
            throw new AcessoNegadoException("Usuário não autenticado.");
        }

        UUID usuarioId = UUID.fromString(jwt.getToken().getSubject());
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new AcessoNegadoException("Usuário autenticado não encontrado."));
        if (!"ADMINISTRADOR".equalsIgnoreCase(usuario.getPapel())) {
            throw new AcessoNegadoException("Somente o administrador pode alterar os dados do consultório.");
        }
    }

    private void preencher(Consultorio consultorio, ConsultorioRequestDTO dados) {
        consultorio.setRazaoSocial(dados.razaoSocial().trim());
        consultorio.setEndereco(dados.endereco());
        consultorio.setTelefone(dados.telefone());
        consultorio.setValorPadraoSessao(dados.valorPadraoSessao());
        consultorio.setLogo(dados.logo());
    }

    private ConsultorioResponseDTO converter(Consultorio consultorio) {
        return new ConsultorioResponseDTO(
                consultorio.getId(), consultorio.getRazaoSocial(), consultorio.getEndereco(),
                consultorio.getTelefone(), consultorio.getValorPadraoSessao(), consultorio.getLogo(),
                consultorio.getCriadoEm(), consultorio.getAtualizadoEm());
    }
}
