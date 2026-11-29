package com.unicap.pi3.security;

import com.unicap.pi3.entity.Usuario;
import com.unicap.pi3.exception.AcessoNegadoException;
import com.unicap.pi3.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UsuarioAutenticadoProvider {

    private final UsuarioRepository usuarioRepository;

    public Long obterPsicologoId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuth) || !authentication.isAuthenticated()) {
            throw new AcessoNegadoException("Usuário não autenticado.");
        }

        UUID usuarioId = UUID.fromString(jwtAuth.getToken().getSubject());
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new AcessoNegadoException("Usuário autenticado não encontrado."));

        if (usuario.getPsicologoId() == null) {
            throw new AcessoNegadoException("Usuário autenticado não possui perfil de psicólogo vinculado.");
        }

        return usuario.getPsicologoId();
    }
}
