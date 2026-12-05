package com.financa.financapessoal.dto;

import com.financa.financapessoal.model.Tipo;
import com.financa.financapessoal.model.Transacao;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * DTO responsável por transportar os dados de saída de uma {@link Transacao}
 * para a camada de apresentação (front-end), expondo os objetos aninhados de
 * categoria, meio de pagamento e tags associadas.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransacaoResponseDTO {

    /**
     * Identificador único da transação.
     */
    private Long id;

    /**
     * Data em que a movimentação financeira ocorreu.
     */
    private LocalDate dataTransacao;

    /**
     * Descrição detalhada ou observação sobre o lançamento financeiro.
     */
    private String descricao;

    /**
     * Valor monetário da transação.
     */
    private BigDecimal valor;

    /**
     * Natureza da movimentação financeira ({@link Tipo#ENTRADA} ou {@link Tipo#SAIDA}).
     */
    private Tipo tipo;

    /**
     * Mês e ano de competência no formato {@code AAAA-MM}.
     */
    private String mesReferencia;

    /**
     * Bandeira do cartão utilizado na operação, quando aplicável.
     */
    private String bandeira;

    /**
     * Número da parcela atual em compras parceladas.
     */
    private Integer parcelaAtual;

    /**
     * Quantidade total de parcelas da compra.
     */
    private Integer totalParcelas;

    /**
     * Dados da categoria vinculada à transação.
     */
    private CategoriaResponseDTO categoria;

    /**
     * Dados do meio de pagamento vinculado à transação.
     */
    private MeioPagamentoResponseDTO meioPagamento;

    /**
     * Conjunto de tags associadas à transação.
     */
    private Set<TagResponseDTO> tags;

    /**
     * Construtor de conversão que transforma uma entidade {@link Transacao}
     * e seus relacionamentos em seu respectivo objeto de resposta.
     *
     * @param transacao Entidade {@link Transacao} recuperada do banco de dados.
     */
    public TransacaoResponseDTO(Transacao transacao) {
        this.id = transacao.getId();
        this.dataTransacao = transacao.getDataTransacao();
        this.descricao = transacao.getDescricao();
        this.valor = transacao.getValor();
        this.tipo = transacao.getTipo();
        this.mesReferencia = transacao.getMesReferencia();
        this.bandeira = transacao.getBandeira();
        this.parcelaAtual = transacao.getParcelaAtual();
        this.totalParcelas = transacao.getTotalParcelas();
        this.categoria = transacao.getCategoria() != null
                ? new CategoriaResponseDTO(transacao.getCategoria())
                : null;
        this.meioPagamento = transacao.getMeioPagamento() != null
                ? new MeioPagamentoResponseDTO(transacao.getMeioPagamento())
                : null;
        this.tags = transacao.getTags() != null
                ? transacao.getTags().stream()
                .map(TagResponseDTO::new)
                .collect(Collectors.toSet())
                : new HashSet<>();
    }
}