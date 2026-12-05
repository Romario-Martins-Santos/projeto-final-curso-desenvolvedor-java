package com.financa.financapessoal.security;

import com.financa.financapessoal.model.Usuario;
import com.financa.financapessoal.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

/**
 * Componente utilitário para obter a entidade {@link Usuario} correspondente
 * à sessão autenticada no contexto atual do Spring Security.
 */
@Service
@RequiredArgsConstructor
public class UsuarioAutenticadoService {

    private final UsuarioRepository usuarioRepository;

    /**
     * Obtém o utilizador autenticado a partir do contexto de segurança atual.
     *
     * @return Entidade {@link Usuario} persistida na base de dados.
     */
    public Usuario obterUsuarioAtual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof OAuth2User oAuth2User)) {
            throw new IllegalArgumentException("Nenhum utilizador autenticado encontrado na sessão.");
        }

        String email = oAuth2User.getAttribute("email");
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("E-mail do utilizador autenticado não disponível.");
        }

        return usuarioRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new EntityNotFoundException("Utilizador autenticado não encontrado na base de dados."));
    }
}