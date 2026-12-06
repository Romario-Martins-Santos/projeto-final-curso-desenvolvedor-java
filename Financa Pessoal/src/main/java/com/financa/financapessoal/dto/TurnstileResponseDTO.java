package com.financa.financapessoal.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Representa a resposta JSON devolvida pela API de verificação do Cloudflare Turnstile.
 */
@Data
public class TurnstileResponseDTO {

    private boolean success;

    @JsonProperty("error-codes")
    private String[] errorCodes;
}