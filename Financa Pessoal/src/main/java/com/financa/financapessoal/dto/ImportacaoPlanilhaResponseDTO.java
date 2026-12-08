package com.financa.financapessoal.dto;

import java.util.List;

/**
 * Estrutura de resposta consolidada para o processamento de importação
 * de lançamentos financeiros via planilha Excel ({@code .xlsx}).
 *
 * @param totalLinhasLidas Quantidade total de linhas de dados encontradas na planilha.
 * @param totalImportadas  Quantidade de transações validadas e gravadas com sucesso.
 * @param erros            Lista de mensagens detalhando falhas de validação por linha, quando houver.
 * @param mensagem         Resumo textual do resultado da operação.
 */
public record ImportacaoPlanilhaResponseDTO(
        int totalLinhasLidas,
        int totalImportadas,
        List<String> erros,
        String mensagem
) {
}