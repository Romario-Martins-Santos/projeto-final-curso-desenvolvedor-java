package com.financa.financapessoal.controller;

import com.financa.financapessoal.service.TurnstileService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Controlador REST público para validar o desafio Cloudflare Turnstile
 * antes do redirecionamento para o login OAuth2.
 */
@RestController
@RequestMapping("/api/public/turnstile")
@RequiredArgsConstructor
public class TurnstileController {

    public static final String SESSAO_TURNSTILE_VERIFICADO = "TURNSTILE_VERIFICADO";

    private final TurnstileService turnstileService;

    @PostMapping("/verificar")
    public ResponseEntity<?> verificar(
            @RequestBody Map<String, String> payload,
            HttpSession session) {

        String token = payload != null ? payload.get("token") : null;
        boolean valido = turnstileService.validarToken(token);

        if (!valido) {
            session.removeAttribute(SESSAO_TURNSTILE_VERIFICADO);
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "sucesso", false,
                            "mensagem", "Falha na verificação de segurança Cloudflare Turnstile."
                    ));
        }

        session.setAttribute(SESSAO_TURNSTILE_VERIFICADO, true);
        return ResponseEntity.ok(Map.of(
                "sucesso", true,
                "mensagem", "Verificação concluída com sucesso."
        ));
    }
}