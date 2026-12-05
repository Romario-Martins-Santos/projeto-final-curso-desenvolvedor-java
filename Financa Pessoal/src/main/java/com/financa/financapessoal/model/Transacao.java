package com.financa.financapessoal.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Entidade principal que representa uma movimentação financeira (receita ou despesa)
 * registada no sistema.
 *
 * <p>Centraliza os vínculos com {@link Categoria}, {@link MeioPagamento},
 * {@link Usuario} (garantindo o isolamento dos dados por utilizador) e o
 * relacionamento N:N com {@link Tag} através da tabela associativa
 * {@code transacao_tag}.</p>
 */
@Entity
@Table(name = "transacao")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Transacao {

    /**
     * Identificador único da transação gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Data em que a movimentação financeira ocorreu.
     */
    @Column(name = "data_transacao", nullable = false)
    private LocalDate dataTransacao;

    /**
     * Descrição detalhada ou observação sobre o lançamento financeiro.
     */
    @Column(length = 255)
    private String descricao;

    /**
     * Valor monetário da transação com precisão de até 10 dígitos e 2 casas decimais.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    /**
     * Natureza da movimentação financeira (definida pelo enum {@link Tipo}).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Tipo tipo;

    /**
     * Mês e ano de competência da transação no formato {@code AAAA-MM} (ex: "2026-12").
     */
    @Column(name = "mes_referencia", nullable = false, length = 7)
    private String mesReferencia;

    /**
     * Bandeira do cartão utilizado na operação (ex: "Visa", "Mastercard"), quando aplicável.
     */
    @Column(length = 20)
    private String bandeira;

    /**
     * Número da parcela atual em compras parceladas (opcional).
     */
    @Column(name = "parcela_atual")
    private Integer parcelaAtual;

    /**
     * Quantidade total de parcelas da compra (opcional).
     */
    @Column(name = "total_parcelas")
    private Integer totalParcelas;

    /**
     * Categoria à qual a transação pertence ({@link Categoria}), mapeada pela
     * chave estrangeira {@code fk_categoria_id}.
     */
    @ManyToOne
    @JoinColumn(name = "fk_categoria_id", nullable = false)
    private Categoria categoria;

    /**
     * Meio de pagamento utilizado na transação ({@link MeioPagamento}), mapeado
     * pela chave estrangeira {@code fk_meio_pagamento_id}.
     */
    @ManyToOne
    @JoinColumn(name = "fk_meio_pagamento_id", nullable = false)
    private MeioPagamento meioPagamento;

    /**
     * Utilizador proprietário do lançamento ({@link Usuario}), mapeado pela
     * chave estrangeira {@code fk_usuario_id} para garantir o isolamento dos dados.
     */
    @ManyToOne
    @JoinColumn(name = "fk_usuario_id", nullable = false)
    private Usuario usuario;

    /**
     * Conjunto de marcadores personalizados ({@link Tag}) associados a esta transação
     * através da tabela intermediária {@code transacao_tag}.
     */
    @ManyToMany
    @JoinTable(
            name = "transacao_tag",
            joinColumns = @JoinColumn(name = "fk_transacao_id"),
            inverseJoinColumns = @JoinColumn(name = "fk_tag_id")
    )
    private Set<Tag> tags = new HashSet<>();
}