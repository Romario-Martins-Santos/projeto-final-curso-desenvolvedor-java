package com.financa.financapessoal.dto;

import com.financa.financapessoal.model.Categoria;
import com.financa.financapessoal.model.Tipo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO responsável por transportar os dados de saída de uma {@link Categoria}
 * para a camada de apresentação (front-end).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaResponseDTO {

    /**
     * Identificador único da categoria.
     */
    private Long id;

    /**
     * Nome identificador da categoria.
     */
    private String nome;

    /**
     * Natureza financeira da categoria ({@link Tipo#ENTRADA} ou {@link Tipo#SAIDA}).
     */
    private Tipo tipo;

    /**
     * Construtor de conversão que transforma uma entidade {@link Categoria}
     * em seu respectivo objeto de resposta.
     *
     * @param categoria Entidade {@link Categoria} recuperada do banco de dados.
     */
    public CategoriaResponseDTO(Categoria categoria) {
        this.id = categoria.getId();
        this.nome = categoria.getNome();
        this.tipo = categoria.getTipo();
    }
}