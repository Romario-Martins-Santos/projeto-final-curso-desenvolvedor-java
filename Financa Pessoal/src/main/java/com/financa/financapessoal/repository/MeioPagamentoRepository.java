package com.financa.financapessoal.repository;

import com.financa.financapessoal.model.MeioPagamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositório responsável pelo acesso aos dados da entidade {@link MeioPagamento}.
 * Fornece as operações padrão de persistência herdadas de {@link JpaRepository}
 * e consultas auxiliares para ordenação e validação de unicidade.
 */
public interface MeioPagamentoRepository extends JpaRepository<MeioPagamento, Long> {

    /**
     * Lista todos os meios de pagamento cadastrados em ordem alfabética pelo nome,
     * facilitando a exibição organizada em menus de seleção no front-end.
     *
     * @return Lista de {@link MeioPagamento} ordenada de forma crescente pelo nome.
     */
    List<MeioPagamento> findAllByOrderByNomeAsc();

    /**
     * Verifica se já existe um meio de pagamento cadastrado com o nome informado,
     * desconsiderando diferenças entre maiúsculas e minúsculas.
     *
     * @param nome Nome do meio de pagamento a ser verificado.
     * @return {@code true} se o nome já estiver em uso; {@code false} caso contrário.
     */
    boolean existsByNomeIgnoreCase(String nome);
}