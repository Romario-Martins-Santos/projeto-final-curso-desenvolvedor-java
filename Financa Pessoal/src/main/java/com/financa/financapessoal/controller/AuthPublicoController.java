package com.financa.financapessoal.controller;

import com.financa.financapessoal.dto.CadastroPublicoRequestDTO;
import com.financa.financapessoal.dto.UsuarioResponseDTO;
import com.financa.financapessoal.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Controlador REST público responsável pelo auto-cadastro de novos usuários
 * com e-mail e senha após a validação do desafio Cloudflare Turnstile.
 */
@RestController
@RequestMapping("/api/public/auth")
@RequiredArgsConstructor
public class AuthPublicoController {

    private final UsuarioService usuarioService;

    @Value("${app.auth.bypass:false}")
    private boolean authBypass;

    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(
            @Valid @RequestBody CadastroPublicoRequestDTO dto,
            HttpSession session) {

        boolean verificado = session != null && Boolean.TRUE.equals(
                session.getAttribute(TurnstileController.SESSAO_TURNSTILE_VERIFICADO));

        if (!authBypass && !verificado) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("mensagem", "Complete a verificação Cloudflare Turnstile antes de cadastrar."));
        }

        UsuarioResponseDTO criado = usuarioService.registrarLocal(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }
}