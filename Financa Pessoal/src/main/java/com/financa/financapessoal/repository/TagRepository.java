package com.financa.financapessoal.repository;

import com.financa.financapessoal.model.Tag;
import com.financa.financapessoal.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório responsável pelo acesso aos dados da entidade {@link Tag}.
 * Todas as consultas personalizadas aplicam filtro pelo identificador do {@link Usuario}
 * proprietário, assegurando o isolamento de dados entre diferentes contas.
 */
public interface TagRepository extends JpaRepository<Tag, Long> {

    /**
     * Lista todas as tags pertencentes a um usuário específico, ordenadas
     * alfabeticamente pelo nome.
     *
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @return Lista de {@link Tag} do usuário ordenada de forma crescente pelo nome.
     */
    List<Tag> findByUsuarioIdOrderByNomeAsc(Long usuarioId);

    /**
     * Busca uma tag específica pelo seu identificador, garantindo que ela pertença
     * ao usuário informado. Impede que um usuário acesse, edite ou exclua tags de terceiros.
     *
     * @param id        Identificador único da {@link Tag}.
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @return Um {@link Optional} contendo a {@link Tag} se pertencer ao usuário, ou vazio caso contrário.
     */
    Optional<Tag> findByIdAndUsuarioId(Long id, Long usuarioId);

    /**
     * Verifica se um usuário específico já possui uma tag cadastrada com o nome informado,
     * desconsiderando diferenças entre letras maiúsculas e minúsculas.
     *
     * @param nome      Nome da tag a ser verificado.
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @return {@code true} se o usuário já tiver uma tag com esse nome; {@code false} caso contrário.
     */
    boolean existsByNomeIgnoreCaseAndUsuarioId(String nome, Long usuarioId);
}