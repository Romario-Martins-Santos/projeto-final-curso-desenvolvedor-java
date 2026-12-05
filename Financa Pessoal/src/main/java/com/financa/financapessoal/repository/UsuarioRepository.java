package com.financa.financapessoal.repository;

import com.financa.financapessoal.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositório responsável pelo acesso aos dados da entidade {@link Usuario}.
 * Fornece operações de persistência e consultas essenciais para o fluxo de
 * autenticação (como login via Google), controle de perfis de acesso e
 * isolamento dos dados financeiros por usuario.
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /**
     * Busca um usuário cadastrado a partir do seu endereço de e-mail único.
     * Utilizado pelo Spring Security para identificar o usuário autenticado
     * e carregar suas  permissões de acesso.
     *
     * @param email Endereço de e-mail do usuário.
     * @return Um {@link Optional} contendo o {@link Usuario} encontrando, ou vazio caso não exista cadastro.
     */
    Optional<Usuario> findByEmail(String email);

    /**
     * Verifica se já existe um usuário cadastrado com o e-meil informado.
     *
     * @param  email Endereço de e-mail a ser verificado.
     * @return {@code true} se o e-mail já estiver cadastrado; {@code false} caso contrário.
     */
    boolean existsByEmail(String email);
}
