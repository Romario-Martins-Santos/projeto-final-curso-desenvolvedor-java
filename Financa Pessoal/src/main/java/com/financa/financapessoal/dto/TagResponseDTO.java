package com.financa.financapessoal.dto;

import com.financa.financapessoal.model.Tag;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO responsável por transportar os dados de saída de uma {@link Tag}
 * para a camada de apresentação (front-end).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TagResponseDTO {

    /**
     * Identificador único da tag.
     */
    private Long id;

    /**
     * Nome ou rótulo identificador da tag.
     */
    private String nome;

    /**
     * Construtor de conversão que transforma uma entidade {@link Tag}
     * em seu respectivo objeto de resposta.
     *
     * @param tag Entidade {@link Tag} recuperada do banco de dados.
     */
    public TagResponseDTO(Tag tag) {
        this.id = tag.getId();
        this.nome = tag.getNome();
    }
}
