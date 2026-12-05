package com.financa.financapessoal.dto;

import com.financa.financapessoal.model.Perfil;
import com.financa.financapessoal.model.Usuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO responsável por receber e validar os dados de entrada para cadastro
 * ou atualização cadastral de um {@link Usuario}.
 *
 * <p>O atributo {@link Perfil} não é exposto na entrada para impedir que o
 * próprio usuário altere seu nível de permissão; sua atribuição é controlada
 * internamente pela camada de serviço.</p>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioRequestDTO {

    /**
     * Nome completo ou de exibição do usuário.
     */
    @NotBlank(message = "O nome do usuário é obrigatório.")
    @Size(max = 100, message = "O nome do usuário deve ter no máximo 100 caracteres.")
    private String nome;

    /**
     * Endereço de e-mail único do usuário.
     */
    @NotBlank(message = "O e-mail do usuário é obrigatório.")
    @Email(message = "Informe um endereço de e-mail válido.")
    @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
    private String email;
}