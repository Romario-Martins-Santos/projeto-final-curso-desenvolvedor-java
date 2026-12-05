package com.financa.financapessoal.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuração central do Spring Security com suporte a autenticação via OAuth2 (Google)
 * e controlo de acesso baseado nos perfis {@code CLIENTE} e {@code ADMIN}.
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomOAuth2UserService customOAuth2UserService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Desativa CSRF para facilitar chamadas REST durante o desenvolvimento da API
                .csrf(AbstractHttpConfigurer::disable)

                .authorizeHttpRequests(auth -> auth
                        // Endpoints públicos necessários para o fluxo de autenticação OAuth2
                        .requestMatchers("/login/**", "/oauth2/**", "/error").permitAll()

                        // Operações administrativas restritas ao perfil ADMIN
                        .requestMatchers(HttpMethod.PATCH, "/api/usuarios/*/perfil").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/usuarios/*").hasRole("ADMIN")

                        // Todos os restantes endpoints da API exigem utilizador autenticado
                        .anyRequest().authenticated()
                )

                .oauth2Login(oauth2 -> oauth2
                        .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                        // Redireciona para o perfil do utilizador logado logo após o login com o Google
                        .defaultSuccessUrl("/api/usuarios/me", true)
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                );

        return http.build();
    }
}