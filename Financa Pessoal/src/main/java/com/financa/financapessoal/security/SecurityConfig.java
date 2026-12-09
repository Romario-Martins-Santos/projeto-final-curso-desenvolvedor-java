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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Configuração central do Spring Security com suporte a autenticação convencional (e-mail e senha),
 * OAuth2 (Google), validação prévia via Cloudflare Turnstile e controle de acesso por perfis (CLIENTE e ADMIN).
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomOAuth2UserService customOAuth2UserService;
    private final CustomUserDetailsService customUserDetailsService;
    private final UsuarioRepository usuarioRepository;
    private final ClientRegistrationRepository clientRegistrationRepository;

    @Value("${app.auth.bypass:false}")
    private boolean authBypass;

    @Value("${app.auth.bypass-email:}")
    private String bypassEmail;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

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
                boolean isOAuthLogin = request.getRequestURI().startsWith("/oauth2/authorization/");
                boolean isFormLogin = "POST".equalsIgnoreCase(request.getMethod()) && "/login".equals(request.getRequestURI());

                if (!authBypass && (isOAuthLogin || isFormLogin)) {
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
                .userDetailsService(customUserDetailsService)
                .addFilterBefore(devBypassFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(turnstileFilter, UsernamePasswordAuthenticationFilter.class)

                .authorizeHttpRequests(auth -> auth
                        // Página inicial, cadastro público, validação Turnstile e rotas de login
                        .requestMatchers("/", "/index.html", "/cadastro.html", "/api/public/turnstile/**", "/api/public/auth/**", "/login/**", "/oauth2/**", "/error").permitAll()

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

                .formLogin(form -> form
                        .loginPage("/index.html")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("senha")
                        .defaultSuccessUrl("/dashboard.html", true)
                        .failureUrl("/index.html?erro=credenciais")
                )

                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/index.html")
                        .authorizationEndpoint(authorization -> authorization
                                .authorizationRequestResolver(authorizationRequestResolver()))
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

    private OAuth2AuthorizationRequestResolver authorizationRequestResolver() {
        DefaultOAuth2AuthorizationRequestResolver resolver =
                new DefaultOAuth2AuthorizationRequestResolver(clientRegistrationRepository, "/oauth2/authorization");
        resolver.setAuthorizationRequestCustomizer(
                customizer -> customizer.additionalParameters(params -> params.put("prompt", "select_account")));
        return resolver;
    }
}