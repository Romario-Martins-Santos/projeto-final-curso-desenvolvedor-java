package com.financa.financapessoal.repository;

import com.financa.financapessoal.model.Categoria;
import com.financa.financapessoal.model.Tag;
import com.financa.financapessoal.model.Tipo;
import com.financa.financapessoal.model.Transacao;
import com.financa.financapessoal.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repositório responsável pelo acesso aos dados da entidade {@link Transacao}.
 * Todas as consultas aplicam filtro pelo identificador do {@link Usuario} proprietário,
 * assegurando o isolamento financeiro entre contas e oferecendo filtros por período,
 * {@link Tipo}, {@link Categoria} e {@link Tag}.
 */
public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    /**
     * Lista todas as transações de um usuário ordenadas da mais recente para a mais antiga.
     *
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @return Lista de {@link Transacao} ordenada de forma decrescente pela data da transação.
     */
    List<Transacao> findByUsuarioIdOrderByDataTransacaoDesc(Long usuarioId);

    /**
     * Busca uma transação específica pelo seu identificador, garantindo que ela pertença
     * ao usuário informado. Impede acesso, edição ou exclusão de lançamentos de terceiros.
     *
     * @param id        Identificador único da {@link Transacao}.
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @return Um {@link Optional} contendo a {@link Transacao} se pertencer ao usuário, ou vazio caso contrário.
     */
    Optional<Transacao> findByIdAndUsuarioId(Long id, Long usuarioId);

    /**
     * Lista as transações de um usuário filtradas pelo mês e ano de competência
     * (formato {@code AAAA-MM}), ordenadas da data mais recente para a mais antiga.
     *
     * @param usuarioId     Identificador único do {@link Usuario} proprietário.
     * @param mesReferencia Mês de referência no formato {@code AAAA-MM} (ex: "2026-12").
     * @return Lista de {@link Transacao} do período informado.
     */
    List<Transacao> findByUsuarioIdAndMesReferenciaOrderByDataTransacaoDesc(Long usuarioId, String mesReferencia);

    /**
     * Lista as transações de um usuário filtradas pela natureza da movimentação
     * ({@link Tipo#ENTRADA} ou {@link Tipo#SAIDA}).
     *
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @param tipo      Tipo da movimentação financeira.
     * @return Lista de {@link Transacao} correspondente ao tipo informado.
     */
    List<Transacao> findByUsuarioIdAndTipoOrderByDataTransacaoDesc(Long usuarioId, Tipo tipo);

    /**
     * Lista as transações de um usuário associadas a uma {@link Categoria} específica.
     *
     * @param usuarioId   Identificador único do {@link Usuario} proprietário.
     * @param categoriaId Identificador único da {@link Categoria}.
     * @return Lista de {@link Transacao} pertencentes à categoria informada.
     */
    List<Transacao> findByUsuarioIdAndCategoriaIdOrderByDataTransacaoDesc(Long usuarioId, Long categoriaId);

    /**
     * Lista as transações de um usuário vinculadas a uma {@link Tag} específica,
     * navegando pelo relacionamento N:N ({@code transacao_tag}).
     *
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @param tagId     Identificador único da {@link Tag}.
     * @return Lista de {@link Transacao} marcadas com a tag informada.
     */
    List<Transacao> findByUsuarioIdAndTagsIdOrderByDataTransacaoDesc(Long usuarioId, Long tagId);

    /**
     * Calcula o valor total das transações de um usuário em determinado mês de referência
     * para um {@link Tipo} específico (total de entradas ou total de saídas).
     *
     * @param usuarioId     Identificador único do {@link Usuario} proprietário.
     * @param mesReferencia Mês de referência no formato {@code AAAA-MM}.
     * @param tipo          Tipo da movimentação ({@link Tipo#ENTRADA} ou {@link Tipo#SAIDA}).
     * @return Soma dos valores encontrados, ou {@link BigDecimal#ZERO} caso não existam lançamentos.
     */
    @Query("SELECT COALESCE(SUM(t.valor), 0) FROM Transacao t " +
            "WHERE t.usuario.id = :usuarioId AND t.mesReferencia = :mesReferencia AND t.tipo = :tipo")
    BigDecimal somarValorPorUsuarioMesETipo(@Param("usuarioId") Long usuarioId,
                                            @Param("mesReferencia") String mesReferencia,
                                            @Param("tipo") Tipo tipo);
}