package com.financa.financapessoal.dto;

import com.financa.financapessoal.model.Perfil;
import com.financa.financapessoal.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO responsável por transportar os dados de saída de um {@link Usuario}
 * para a camada de apresentação (front-end), incluindo seu perfil de acesso.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponseDTO {

    /**
     * Identificador único do usuário.
     */
    private Long id;

    /**
     * Nome completo ou de exibição do usuário.
     */
    private String nome;

    /**
     * Endereço de e-mail cadastrado do usuário.
     */
    private String email;

    /**
     * Perfil de permissão atribuído ao usuário ({@link Perfil}).
     */
    private Perfil perfil;

    /**
     * Construtor de conversão que transforma uma entidade {@link Usuario}
     * em seu respectivo objeto de resposta.
     *
     * @param usuario Entidade {@link Usuario} recuperada do banco de dados.
     */
    public UsuarioResponseDTO(Usuario usuario) {
        this.id = usuario.getId();
        this.nome = usuario.getNome();
        this.email = usuario.getEmail();
        this.perfil = usuario.getPerfil();
    }
}