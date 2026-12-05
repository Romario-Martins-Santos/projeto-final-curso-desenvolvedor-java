package com.financa.financapessoal.dto;

import com.financa.financapessoal.model.Tipo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO responsável por receber e validar os dados de entrada para o cadastro
 * ou atualização de uma {@link com.financa.financapessoal.model.Categoria}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaRequestDTO {

    /**
     * Nome identificador da categoria (ex: "Salário", "Alimentação").
     * Não pode ser nulo nem conter apenas espaços em branco.
     */
    @NotBlank(message = "O nome da categoria é obrigatório.")
    @Size(max = 50, message = "O nome da categoria deve ter no máximo 50 caracteres.")
    private String nome;

    /**
     * Natureza financeira da categoria ({@link Tipo#ENTRADA} ou {@link Tipo#SAIDA}).
     */
    @NotNull(message = "O tipo da categoria (ENTRADA ou SAIDA) é obrigatório.")
    private Tipo tipo;
}