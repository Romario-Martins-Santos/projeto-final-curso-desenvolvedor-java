package com.financa.financapessoal.dto;

import com.financa.financapessoal.model.MeioPagamento;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO responsável por transportar os dados de saída de um {@link MeioPagamento}
 * para a camada de apresentação (front-end).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MeioPagamentoResponseDTO {

    /**
     * Identificador único do meio de pagamento.
     */
    private Long id;

    /**
     * Nome descritivo do meio de pagamento.
     */
    private String nome;

    /**
     * Construtor de conversão que transforma uma entidade {@link MeioPagamento}
     * em seu respectivo objeto de resposta.
     *
     * @param meioPagamento Entidade {@link MeioPagamento} recuperada do banco de dados.
     */
    public MeioPagamentoResponseDTO(MeioPagamento meioPagamento) {
        this.id = meioPagamento.getId();
        this.nome = meioPagamento.getNome();
    }
}