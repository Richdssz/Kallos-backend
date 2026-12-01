
package com.unicap.pi3.service;

import com.unicap.pi3.dto.CadastroContaDTO;
import com.unicap.pi3.dto.PsicologoCadastroDTO;
import com.unicap.pi3.dto.PsicologoRequestDTO;
import com.unicap.pi3.dto.PsicologoResponseDTO;
import com.unicap.pi3.dto.UsuarioResponseDTO;
import com.unicap.pi3.entity.Psicologo;
import com.unicap.pi3.entity.Usuario;
import com.unicap.pi3.exception.AcessoNegadoException;
import com.unicap.pi3.exception.ConflitoException;
import com.unicap.pi3.exception.RecursoNaoEncontradoException;
import com.unicap.pi3.repository.PacienteRepository;
import com.unicap.pi3.repository.PsicologoRepository;
import com.unicap.pi3.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PsicologoService {

    private final PsicologoRepository psicologoRepository;
    private final PacienteRepository pacienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;

    @Transactional
    public PsicologoResponseDTO cadastrar(PsicologoCadastroDTO dados) {
        Usuario administrador = obterUsuarioAutenticado();

        if (!"ADMIN".equals(administrador.getPapel())) {
            throw new AcessoNegadoException(
                    "Somente administradores podem cadastrar psicólogos."
            );
        }

        CadastroContaDTO cadastroConta = new CadastroContaDTO();
        cadastroConta.setNome(dados.nome());
        cadastroConta.setCrp(normalizarCrp(dados.crp()));
        cadastroConta.setEmail(dados.email());
        cadastroConta.setSenha(dados.senha());

        UsuarioResponseDTO usuarioCriado =
                usuarioService.cadastrar(cadastroConta);

        Psicologo psicologo = buscarEntidade(
                usuarioCriado.getPsicologoId()
        );

        psicologo.setTelefone(normalizarTexto(dados.telefone()));
        psicologo.setEspecialidade(
                normalizarTexto(dados.especialidade())
        );

        Psicologo salvo = psicologoRepository.save(psicologo);

        return PsicologoResponseDTO.fromEntity(salvo);
    }

    @Transactional(readOnly = true)
    public Page<PsicologoResponseDTO> listar(
            String busca,
            Pageable pageable
    ) {
        Usuario usuario = obterUsuarioAutenticado();

        if ("ADMIN".equals(usuario.getPapel())) {
            Page<Psicologo> psicologos;

            if (busca == null || busca.isBlank()) {
                psicologos = psicologoRepository.findAll(pageable);
            } else {
                psicologos = psicologoRepository
                        .findByNomeContainingIgnoreCase(
                                busca.trim(),
                                pageable
                        );
            }

            return psicologos.map(PsicologoResponseDTO::fromEntity);
        }

        verificarPsicologo(usuario);

        Psicologo psicologo = buscarEntidade(usuario.getPsicologoId());

        List<PsicologoResponseDTO> resultado =
                pageable.getOffset() == 0
                        ? List.of(PsicologoResponseDTO.fromEntity(psicologo))
                        : List.of();

        return new PageImpl<>(resultado, pageable, 1);
    }

    @Transactional(readOnly = true)
    public PsicologoResponseDTO buscarPorId(Long id) {
        Usuario usuario = obterUsuarioAutenticado();
        verificarPermissaoSobrePerfil(usuario, id);

        return PsicologoResponseDTO.fromEntity(buscarEntidade(id));
    }

    @Transactional
    public PsicologoResponseDTO atualizar(
            Long id,
            PsicologoRequestDTO dados
    ) {
        Usuario usuario = obterUsuarioAutenticado();
        verificarPermissaoSobrePerfil(usuario, id);

        Psicologo psicologo = buscarEntidade(id);

        String crp = normalizarCrp(dados.crp());

        if (psicologoRepository.existsByCrpAndIdNot(crp, id)) {
            throw new ConflitoException(
                    "Já existe um psicólogo cadastrado com este CRP."
            );
        }

        psicologo.setNome(dados.nome().trim());
        psicologo.setCrp(crp);
        psicologo.setTelefone(normalizarTexto(dados.telefone()));
        psicologo.setEspecialidade(
                normalizarTexto(dados.especialidade())
        );

        Psicologo atualizado = psicologoRepository.save(psicologo);

        return PsicologoResponseDTO.fromEntity(atualizado);
    }

    @Transactional
    public void excluir(Long id) {
        Usuario usuario = obterUsuarioAutenticado();

        if (!"ADMIN".equals(usuario.getPapel())) {
            throw new AcessoNegadoException(
                    "Somente administradores podem excluir psicólogos."
            );
        }

        Psicologo psicologo = buscarEntidade(id);

        if (pacienteRepository.existePacienteVinculadoAoPsicologo(id)) {
            throw new ConflitoException(
                    "Não é possível excluir o psicólogo porque existem pacientes vinculados."
            );
        }

        if (!psicologo.getSessoes().isEmpty()) {
            throw new ConflitoException(
                    "Não é possível excluir o psicólogo porque existem sessões vinculadas."
            );
        }

        if (usuarioRepository.findByPsicologoId(id).isPresent()) {
            throw new ConflitoException(
                    "Não é possível excluir o psicólogo enquanto existir uma conta de usuário vinculada."
            );
        }

        psicologoRepository.delete(psicologo);
    }

    private Usuario obterUsuarioAutenticado() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)
                || !authentication.isAuthenticated()) {
            throw new AcessoNegadoException(
                    "Usuário não autenticado."
            );
        }

        UUID usuarioId;

        try {
            usuarioId = UUID.fromString(
                    jwtAuth.getToken().getSubject()
            );
        } catch (IllegalArgumentException exception) {
            throw new AcessoNegadoException(
                    "Identificação do usuário inválida."
            );
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new AcessoNegadoException(
                        "Usuário autenticado não encontrado."
                ));

        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new AcessoNegadoException(
                    "A conta do usuário está inativa."
            );
        }

        return usuario;
    }

    private void verificarPsicologo(Usuario usuario) {
        if (!"PSICOLOGO".equals(usuario.getPapel())
                || usuario.getPsicologoId() == null) {
            throw new AcessoNegadoException(
                    "O usuário não possui permissão para acessar este recurso."
            );
        }
    }

    private void verificarPermissaoSobrePerfil(
            Usuario usuario,
            Long psicologoId
    ) {
        if ("ADMIN".equals(usuario.getPapel())) {
            return;
        }

        verificarPsicologo(usuario);

        if (!usuario.getPsicologoId().equals(psicologoId)) {
            throw new AcessoNegadoException(
                    "Você não possui permissão para acessar o perfil deste psicólogo."
            );
        }
    }

    private Psicologo buscarEntidade(Long id) {
        return psicologoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Psicólogo não encontrado."
                ));
    }

    private String normalizarCrp(String crp) {
        return crp.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizarTexto(String valor) {
        return valor == null || valor.isBlank()
                ? null
                : valor.trim();
    }
}
