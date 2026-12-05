package com.financa.financapessoal.repository;

import com.financa.financapessoal.model.Categoria;
import com.financa.financapessoal.model.Tipo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositório responsável pelo acesso aos dados da entidade {@link Categoria}.
 * Ao estender {@link JpaRepository}, herda automaticamente operações básicas de banco
 * (save, findAll, findById, deleteById) sem necessidade de escrever SQL manual.
 */
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    /**
     * Busca todas as categorias filtradas pelo tipo (ENTRADA ou SAIDA).
     * O Spring Data JPA gera a consulta SQL automaticamente a partir do nome do método.
     *
     * @param tipo Tipo da movimentação financeira ({@link Tipo#ENTRADA} ou {@link Tipo#SAIDA}).
     * @return Lista de categorias correspondentes ao tipo informado.
     */
    List<Categoria> findByTipo(Tipo tipo);

    /**
     * Verifica se já existe uma categoria cadastrada com o nome informado,
     * ignorando diferenças entre letras maiúsculas e minúsculas.
     *
     * @param nome Nome da categoria a ser verificado.
     * @return {@code true} se já existir uma categoria com esse nome; {@code false} caso contrário.
     */
    boolean existsByNomeIgnoreCase(String nome);
}