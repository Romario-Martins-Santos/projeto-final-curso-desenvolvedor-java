package com.financa.financapessoal.exception;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Estrutura padronizada para as respostas de erro devolvidas pela API REST.
 *
 * @param timestamp Data e hora exatas em que o erro ocorreu.
 * @param status    Código de estado HTTP (ex: 400, 404, 500).
 * @param erro      Descrição curta do estado HTTP.
 * @param mensagem  Mensagem explicativa destinada ao cliente ou front-end.
 * @param caminho   URI do pedido onde ocorreu a falha.
 * @param campos    Lista detalhada de erros por campo (preenchida em falhas de validação).
 */
public record ErroResposta(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        List<ErroCampo> campos
) {

    /**
     * Representa um erro específico de validação associado a um atributo do DTO.
     *
     * @param campo    Nome do campo inválido.
     * @param mensagem Motivo da rejeição definido nas anotações de validação.
     */
    public record ErroCampo(String campo, String mensagem) {
    }
}