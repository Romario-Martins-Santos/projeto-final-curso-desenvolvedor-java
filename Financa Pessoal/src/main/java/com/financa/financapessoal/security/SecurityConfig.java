package com.financa.financapessoal.security;

import com.financa.financapessoal.controller.TurnstileController;
import com.financa.financapessoal.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Configuração central do Spring Security com suporte a autenticação via OAuth2 (Google),
 * validação prévia via Cloudflare Turnstile, controlo de acesso por perfis (CLIENTE e ADMIN)
 * e modo opcional de bypass para testes locais.
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomOAuth2UserService customOAuth2UserService;
    private final UsuarioRepository usuarioRepository;

    @Value("${app.auth.bypass:false}")
    private boolean authBypass;

    @Value("${app.auth.bypass-email:}")
    private String bypassEmail;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        OncePerRequestFilter devBypassFilter = new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request,
                                            HttpServletResponse response,
                                            FilterChain filterChain) throws ServletException, IOException {
                if (authBypass && bypassEmail != null && !bypassEmail.isBlank()) {
                    usuarioRepository.findByEmail(bypassEmail.trim().toLowerCase()).ifPresent(usuario -> {
                        String perfil = String.valueOf(usuario.getPerfil());
                        var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + perfil));
                        var auth = new UsernamePasswordAuthenticationToken(usuario.getEmail(), null, authorities);
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    });
                }
                filterChain.doFilter(request, response);
            }
        };

        OncePerRequestFilter turnstileFilter = new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request,
                                            HttpServletResponse response,
                                            FilterChain filterChain) throws ServletException, IOException {
                if (!authBypass && request.getRequestURI().startsWith("/oauth2/authorization/")) {
                    HttpSession session = request.getSession(false);
                    boolean verificado = session != null && Boolean.TRUE.equals(
                            session.getAttribute(TurnstileController.SESSAO_TURNSTILE_VERIFICADO));
                    if (!verificado) {
                        response.sendRedirect("/index.html?erro=turnstile");
                        return;
                    }
                }
                filterChain.doFilter(request, response);
            }
        };

        http
                .csrf(AbstractHttpConfigurer::disable)
                .addFilterBefore(devBypassFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(turnstileFilter, UsernamePasswordAuthenticationFilter.class)

                .authorizeHttpRequests(auth -> auth
                        // Página inicial, validação pública do Turnstile e rotas de callback OAuth2
                        .requestMatchers("/", "/index.html", "/api/public/turnstile/**", "/login/**", "/oauth2/**", "/error").permitAll()

                        // Qualquer utilizador autenticado pode consultar o seu próprio perfil
                        .requestMatchers(HttpMethod.GET, "/api/usuarios/me").authenticated()

                        // Gestão global de contas e alteração de perfis restrita ao ADMIN
                        .requestMatchers("/api/usuarios/**").hasRole("ADMIN")

                        // Escrita nos catálogos globais (categorias e meios de pagamento) restrita ao ADMIN
                        .requestMatchers(HttpMethod.POST, "/api/categorias/**", "/api/meios-pagamento/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/categorias/**", "/api/meios-pagamento/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/categorias/**", "/api/meios-pagamento/**").hasRole("ADMIN")

                        // Painel principal, Swagger e endpoints de finanças exigem autenticação
                        .anyRequest().authenticated()
                )

                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/index.html")
                        .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                        .defaultSuccessUrl("/dashboard.html", true)
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/index.html?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                );

        return http.build();
    }
}