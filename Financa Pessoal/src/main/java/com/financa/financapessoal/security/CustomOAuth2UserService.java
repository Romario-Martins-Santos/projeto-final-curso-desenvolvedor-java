package com.financa.financapessoal.security;

import com.financa.financapessoal.model.Perfil;
import com.financa.financapessoal.model.Usuario;
import com.financa.financapessoal.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Serviço responsável por processar os dados devolvidos pelo provedor OAuth2 (Google)
 * e sincronizar o utilizador autenticado com a base de dados local.
 */
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String email = oAuth2User.getAttribute("email");
        String nome = oAuth2User.getAttribute("name");

        if (email == null || email.isBlank()) {
            throw new OAuth2AuthenticationException("O provedor Google não forneceu um endereço de e-mail.");
        }

        String emailNormalizado = email.trim().toLowerCase();
        String nomeFinal = (nome != null && !nome.isBlank()) ? nome.trim() : emailNormalizado;

        Usuario usuario = usuarioRepository.findByEmail(emailNormalizado)
                .orElseGet(() -> criarNovoUsuario(nomeFinal, emailNormalizado));

        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + usuario.getPerfil().name());

        return new DefaultOAuth2User(
                List.of(authority),
                oAuth2User.getAttributes(),
                "email"
        );
    }

    private Usuario criarNovoUsuario(String nome, String email) {
        Usuario novoUsuario = new Usuario();
        novoUsuario.setNome(nome);
        novoUsuario.setEmail(email);
        novoUsuario.setPerfil(Perfil.CLIENTE);
        return usuarioRepository.save(novoUsuario);
    }
}