package com.financa.financapessoal.dto;

import com.financa.financapessoal.model.Categoria;
import com.financa.financapessoal.model.MeioPagamento;
import com.financa.financapessoal.model.Tag;
import com.financa.financapessoal.model.Tipo;
import com.financa.financapessoal.model.Transacao;
import com.financa.financapessoal.model.Usuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

/**
 * DTO responsável por receber e validar os dados de entrada para o registro
 * ou edição de uma {@link Transacao}.
 *
 * <p>Os relacionamentos obrigatórios com {@link Categoria} e {@link MeioPagamento},
 * bem como o conjunto opcional de {@link Tag}, são recebidos por meio de seus
 * respectivos identificadores. O vínculo com o {@link Usuario} proprietário é
 * atribuído internamente pela camada de serviço.</p>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransacaoRequestDTO {

    /**
     * Data em que a movimentação financeira ocorreu.
     */
    @NotNull(message = "A data da transação é obrigatória.")
    private LocalDate dataTransacao;

    /**
     * Descrição detalhada ou observação sobre o lançamento financeiro (opcional).
     */
    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
    private String descricao;

    /**
     * Valor monetário da transação (deve ser estritamente maior que zero).
     */
    @NotNull(message = "O valor da transação é obrigatório.")
    @Positive(message = "O valor da transação deve ser maior que zero.")
    private BigDecimal valor;

    /**
     * Natureza da movimentação financeira ({@link Tipo#ENTRADA} ou {@link Tipo#SAIDA}).
     */
    @NotNull(message = "O tipo da transação (ENTRADA ou SAIDA) é obrigatório.")
    private Tipo tipo;

    /**
     * Mês e ano de competência no formato {@code AAAA-MM} (ex: "2026-12").
     */
    @NotBlank(message = "O mês de referência é obrigatório.")
    @Pattern(
            regexp = "^\\d{4}-(0[1-9]|1[0-2])$",
            message = "O mês de referência deve seguir o formato AAAA-MM (ex: 2026-12)."
    )
    private String mesReferencia;

    /**
     * Bandeira do cartão utilizado na operação (ex: "Visa", "Mastercard"), quando aplicável.
     */
    @Size(max = 20, message = "A bandeira do cartão deve ter no máximo 20 caracteres.")
    private String bandeira;

    /**
     * Número da parcela atual em compras parceladas (opcional).
     */
    @Positive(message = "O número da parcela atual deve ser maior que zero.")
    private Integer parcelaAtual;

    /**
     * Quantidade total de parcelas da compra (opcional).
     */
    @Positive(message = "O total de parcelas deve ser maior que zero.")
    private Integer totalParcelas;

    /**
     * Identificador da {@link Categoria} associada à transação.
     */
    @NotNull(message = "O identificador da categoria é obrigatório.")
    private Long categoriaId;

    /**
     * Identificador do {@link MeioPagamento} utilizado na transação.
     */
    @NotNull(message = "O identificador do meio de pagamento é obrigatório.")
    private Long meioPagamentoId;

    /**
     * Conjunto opcional de identificadores das {@link Tag} associadas ao lançamento.
     */
    private Set<Long> tagIds;
}