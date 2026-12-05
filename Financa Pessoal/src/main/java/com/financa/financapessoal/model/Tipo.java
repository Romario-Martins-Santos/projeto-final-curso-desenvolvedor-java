package com.financa.financapessoal.model;

/**
 * Enumeração que define a natureza das movimentações financeiras e categorias
 * no sistema, restringindo os registros apenas a operações de entrada ou saída.
 *
 * <p>Utilizada pelas entidades {@link Transacao} e {@link Categoria} para
 * diferenciar receitas de despesas.</p>
 */
public enum Tipo {

    /**
     * Representa uma movimentação financeira positiva (receita, salário, rendimento ou crédito).
     */
    ENTRADA,

    /**
     * Representa uma movimentação financeira negativa (despesa, pagamento, compra ou débito).
     */
    SAIDA
}