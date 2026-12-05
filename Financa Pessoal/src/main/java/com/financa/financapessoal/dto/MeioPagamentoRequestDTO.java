package com.financa.financapessoal.dto;

import com.financa.financapessoal.model.MeioPagamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO responsável por receber e validar os dados de entrada para o cadastro
 * ou atualização de um {@link MeioPagamento}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MeioPagamentoRequestDTO {

    /**
     * Nome descritivo do meio de pagamento (ex: "PIX", "Cartão de Crédito", "Dinheiro").
     */
    @NotBlank(message = "O nome do meio de pagamento é obrigatório.")
    @Size(max = 50, message = "O nome do meio de pagamento deve ter no máximo 50 caracteres.")
    private String nome;
}