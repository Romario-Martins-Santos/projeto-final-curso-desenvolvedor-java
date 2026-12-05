package com.financa.financapessoal.dto;

import com.financa.financapessoal.model.Tag;
import com.financa.financapessoal.model.Usuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO responsável por receber e validar os dados de entrada para o cadastro
 * ou atualização de uma {@link Tag}.
 *
 * <p>O identificador do {@link Usuario} proprietário não é recebido no corpo
 * da requisição, sendo obtido automaticamente pela camada de serviço a partir
 * do usuário autenticado para garantir o isolamento dos dados.</p>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TagRequestDTO {

    /**
     * Nome ou rótulo identificador da tag (ex: "Viagem", "Reembolso").
     */
    @NotBlank(message = "O nome da tag é obrigatório.")
    @Size(max = 50, message = "O nome da tag deve ter no máximo 50 caracteres.")
    private String nome;
}