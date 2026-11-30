package com.unicap.pi3.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.unicap.pi3.dto.ConsultorioLogoDTO;
import com.unicap.pi3.dto.ConsultorioRequestDTO;
import com.unicap.pi3.entity.Consultorio;
import com.unicap.pi3.entity.Usuario;
import com.unicap.pi3.exception.AcessoNegadoException;
import com.unicap.pi3.exception.ConflitoException;
import com.unicap.pi3.exception.RecursoNaoEncontradoException;
import com.unicap.pi3.repository.ConsultorioRepository;
import com.unicap.pi3.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class ConsultorioServiceTest {

    private static final Short ID = 1;
    private static final UUID ADMIN_ID = UUID.randomUUID();

    @Mock
    private ConsultorioRepository consultorioRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ConsultorioService consultorioService;

    @BeforeEach
    void autenticarComoAdministrador() {
        Jwt jwt = Jwt.withTokenValue("token-teste")
                .header("alg", "none")
                .subject(ADMIN_ID.toString())
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR"))));
    }

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveConsultarConsultorioExistente() {
        Consultorio consultorio = consultorioValido();
        when(consultorioRepository.findById(ID)).thenReturn(Optional.of(consultorio));

        var resposta = consultorioService.buscar();

        assertEquals("Kallos Psi", resposta.razaoSocial());
        assertEquals(new BigDecimal("220.00"), resposta.valorPadraoSessao());
    }

    @Test
    void deveRetornarErroQuandoConsultorioNaoExiste() {
        when(consultorioRepository.findById(ID)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> consultorioService.buscar());
    }

    @Test
    void deveCadastrarConsultorioInicial() {
        prepararUsuario("ADMINISTRADOR");
        when(consultorioRepository.existsById(ID)).thenReturn(false);
        when(consultorioRepository.save(any(Consultorio.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        var resposta = consultorioService.cadastrar(dadosValidos());

        assertEquals(ID, resposta.id());
        assertEquals("Kallos Psi", resposta.razaoSocial());
        verify(consultorioRepository).save(any(Consultorio.class));
    }

    @Test
    void naoDeveCadastrarConsultorioDuplicado() {
        prepararUsuario("ADMINISTRADOR");
        when(consultorioRepository.existsById(ID)).thenReturn(true);

        assertThrows(ConflitoException.class, () -> consultorioService.cadastrar(dadosValidos()));
        verify(consultorioRepository, never()).save(any(Consultorio.class));
    }

    @Test
    void deveAtualizarDadosDoConsultorio() {
        prepararUsuario("ADMINISTRADOR");
        Consultorio consultorio = consultorioValido();
        when(consultorioRepository.findById(ID)).thenReturn(Optional.of(consultorio));
        when(consultorioRepository.save(any(Consultorio.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        var resposta = consultorioService.atualizar(dadosValidos());

        assertEquals("Kallos Psi", resposta.razaoSocial());
        assertEquals("Rua das Acácias, 120", resposta.endereco());
    }

    @Test
    void deveAtualizarLogotipo() {
        prepararUsuario("ADMINISTRADOR");
        Consultorio consultorio = consultorioValido();
        when(consultorioRepository.findById(ID)).thenReturn(Optional.of(consultorio));
        when(consultorioRepository.save(any(Consultorio.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        var resposta = consultorioService.atualizarLogo(new ConsultorioLogoDTO(" logo.png "));

        assertEquals("logo.png", resposta.logo());
    }

    @Test
    void psicologoNaoPodeAlterarConsultorio() {
        prepararUsuario("PSICOLOGO");

        assertThrows(AcessoNegadoException.class,
                () -> consultorioService.atualizar(dadosValidos()));
        verify(consultorioRepository, never()).save(any(Consultorio.class));
    }

    private Consultorio consultorioValido() {
        Consultorio consultorio = new Consultorio();
        consultorio.setId(ID);
        consultorio.setRazaoSocial("Kallos Psi");
        consultorio.setValorPadraoSessao(new BigDecimal("220.00"));
        return consultorio;
    }

    private void prepararUsuario(String papel) {
        Usuario usuario = new Usuario();
        usuario.setId(ADMIN_ID);
        usuario.setPapel(papel);
        when(usuarioRepository.findById(ADMIN_ID)).thenReturn(Optional.of(usuario));
    }

    private ConsultorioRequestDTO dadosValidos() {
        return new ConsultorioRequestDTO(
                "Kallos Psi", "Rua das Acácias, 120", "(81) 3333-4444",
                new BigDecimal("220.00"), null);
    }
}
