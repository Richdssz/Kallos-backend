
package com.unicap.pi3.service;

import com.unicap.pi3.dto.PsicologoRequestDTO;
import com.unicap.pi3.entity.Psicologo;
import com.unicap.pi3.entity.Usuario;
import com.unicap.pi3.exception.AcessoNegadoException;
import com.unicap.pi3.exception.ConflitoException;
import com.unicap.pi3.repository.PacienteRepository;
import com.unicap.pi3.repository.PsicologoRepository;
import com.unicap.pi3.repository.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PsicologoServiceTest {

    @Mock
    private PsicologoRepository psicologoRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private UsuarioService usuarioService;

    private PsicologoService service;
    private UUID usuarioId;

    @BeforeEach
    void setUp() {
        service = new PsicologoService(
                psicologoRepository,
                pacienteRepository,
                usuarioRepository,
                usuarioService
        );

        usuarioId = UUID.randomUUID();
    }

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    private void autenticar(String papel, Long psicologoId) {
        Usuario usuario = new Usuario();
        usuario.setId(usuarioId);
        usuario.setPapel(papel);
        usuario.setPsicologoId(psicologoId);
        usuario.setAtivo(true);

        Jwt jwt = Jwt.withTokenValue("token-teste")
                .header("alg", "none")
                .subject(usuarioId.toString())
                .build();

        JwtAuthenticationToken authentication =
                new JwtAuthenticationToken(jwt);

        authentication.setAuthenticated(true);

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));
    }

    @Test
    @DisplayName("ADMIN deve conseguir listar psicólogos")
    void deveListarPsicologosComoAdministrador() {
        autenticar("ADMIN", null);

        Psicologo psicologo = criarPsicologo(1L);

        when(psicologoRepository.findAll(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(psicologo)));

        var resposta = service.listar(null, PageRequest.of(0, 5));

        assertEquals(1, resposta.getTotalElements());
        assertEquals("Ana Silva", resposta.getContent().get(0).nome());
    }

    @Test
    @DisplayName("PSICOLOGO deve conseguir consultar apenas seu próprio perfil")
    void deveConsultarProprioPerfil() {
        autenticar("PSICOLOGO", 10L);

        Psicologo psicologo = criarPsicologo(10L);

        when(psicologoRepository.findById(10L))
                .thenReturn(Optional.of(psicologo));

        var resposta = service.buscarPorId(10L);

        assertEquals(10L, resposta.id());
        assertEquals("Ana Silva", resposta.nome());
    }

    @Test
    @DisplayName("PSICOLOGO não deve acessar perfil de outro psicólogo")
    void deveBloquearAcessoAoPerfilDeOutroPsicologo() {
        autenticar("PSICOLOGO", 10L);

        assertThrows(
                AcessoNegadoException.class,
                () -> service.buscarPorId(20L)
        );

        verify(psicologoRepository, never()).findById(20L);
    }

    @Test
    @DisplayName("Deve impedir atualização com CRP já utilizado por outro psicólogo")
    void deveImpedirCrpDuplicado() {
        autenticar("ADMIN", null);

        Psicologo psicologo = criarPsicologo(10L);

        when(psicologoRepository.findById(10L))
                .thenReturn(Optional.of(psicologo));

        when(psicologoRepository.existsByCrpAndIdNot(
                "00/123456", 10L
        )).thenReturn(true);

        PsicologoRequestDTO dto = new PsicologoRequestDTO(
                "Ana Silva",
                "00/123456",
                "81999999999",
                "Clínica"
        );

        assertThrows(
                ConflitoException.class,
                () -> service.atualizar(10L, dto)
        );

        verify(psicologoRepository, never()).save(any(Psicologo.class));
    }

    @Test
    @DisplayName("Deve bloquear exclusão quando existem pacientes vinculados")
    void deveBloquearExclusaoComPacientes() {
        autenticar("ADMIN", null);

        Psicologo psicologo = criarPsicologo(10L);

        when(psicologoRepository.findById(10L))
                .thenReturn(Optional.of(psicologo));

        when(pacienteRepository.existePacienteVinculadoAoPsicologo(10L))
                .thenReturn(true);

        assertThrows(
                ConflitoException.class,
                () -> service.excluir(10L)
        );

        verify(pacienteRepository)
                .existePacienteVinculadoAoPsicologo(10L);

        verify(psicologoRepository, never()).delete(any(Psicologo.class));
    }

    @Test
    @DisplayName("Deve excluir psicólogo sem pacientes, sessões ou conta vinculada")
    void deveExcluirPsicologoSemVinculos() {
        autenticar("ADMIN", null);

        Psicologo psicologo = criarPsicologo(10L);

        when(psicologoRepository.findById(10L))
                .thenReturn(Optional.of(psicologo));

        when(pacienteRepository.existePacienteVinculadoAoPsicologo(10L))
                .thenReturn(false);

        when(usuarioRepository.findByPsicologoId(10L))
                .thenReturn(Optional.empty());

        service.excluir(10L);

        verify(psicologoRepository).delete(psicologo);
    }

    private Psicologo criarPsicologo(Long id) {
        Psicologo psicologo = new Psicologo();
        psicologo.setId(id);
        psicologo.setNome("Ana Silva");
        psicologo.setCrp("00/654321");
        psicologo.setTelefone("81999999999");
        psicologo.setEspecialidade("Clínica");

        return psicologo;
    }
}
