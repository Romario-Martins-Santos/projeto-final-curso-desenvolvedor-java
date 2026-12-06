package com.financa.financapessoal.service;

import com.financa.financapessoal.dto.TurnstileResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

/**
 * Serviço responsável por validar o token do widget Cloudflare Turnstile
 * junto aos servidores da Cloudflare antes de permitir o fluxo de login.
 */
@Slf4j
@Service
public class TurnstileService {

    private static final String CLOUDFLARE_VERIFY_URL = "https://challenges.cloudflare.com/turnstile/v0/siteverify";

    private final RestClient restClient = RestClient.create();

    @Value("${cloudflare.turnstile.secret-key}")
    private String secretKey;

    public boolean validarToken(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        if (secretKey == null || secretKey.isBlank()) {
            log.error("Chave secreta do Cloudflare Turnstile não configurada (CLOUDFLARE_TURNSTILE_SECRET_KEY).");
            return false;
        }

        try {
            MultiValueMap<String, String> dadosFormulario = new LinkedMultiValueMap<>();
            dadosFormulario.add("secret", secretKey);
            dadosFormulario.add("response", token);

            TurnstileResponseDTO resposta = restClient.post()
                    .uri(CLOUDFLARE_VERIFY_URL)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(dadosFormulario)
                    .retrieve()
                    .body(TurnstileResponseDTO.class);

            if (resposta != null && resposta.isSuccess()) {
                return true;
            }

            log.warn("Falha na verificação Cloudflare Turnstile. Códigos: {}",
                    resposta != null ? resposta.getErrorCodes() : "resposta nula");
            return false;
        } catch (Exception e) {
            log.error("Erro ao comunicar com a API do Cloudflare Turnstile: {}", e.getMessage());
            return false;
        }
    }
}