package com.financa.financapessoal.security;

import com.financa.financapessoal.model.Usuario;
import com.financa.financapessoal.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

/**
 * Componente utilitário para obter a entidade {@link Usuario} correspondente
 * à sessão autenticada no contexto atual do Spring Security (OAuth2 ou login convencional).
 */
@Service
@RequiredArgsConstructor
public class UsuarioAutenticadoService {

    private final UsuarioRepository usuarioRepository;

    @Value("${app.auth.bypass:false}")
    private boolean authBypass;

    @Value("${app.auth.bypass-email:}")
    private String bypassEmail;

    /**
     * Obtém o utilizador autenticado a partir do contexto de segurança atual.
     *
     * @return Entidade {@link Usuario} persistida na base de dados.
     */
    public Usuario obterUsuarioAtual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = null;

        if (authentication != null && authentication.isAuthenticated()) {
            if (authentication.getPrincipal() instanceof OAuth2User oAuth2User) {
                email = oAuth2User.getAttribute("email");
            } else if (authentication.getPrincipal() instanceof UserDetails userDetails) {
                email = userDetails.getUsername();
            } else if (authBypass && authentication.getPrincipal() instanceof String principalEmail) {
                email = principalEmail;
            }
        }

        if ((email == null || email.isBlank()) && authBypass && bypassEmail != null && !bypassEmail.isBlank()) {
            email = bypassEmail;
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Nenhum utilizador autenticado encontrado na sessão.");
        }

        return usuarioRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new EntityNotFoundException("Utilizador autenticado não encontrado na base de dados."));
    }
}