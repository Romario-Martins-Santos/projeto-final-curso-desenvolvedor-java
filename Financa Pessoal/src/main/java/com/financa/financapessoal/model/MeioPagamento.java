package com.financa.financapessoal.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidade que representa as formas ou instrumentos utilizados para realizar
 * movimentações financeiras ({@link Transacao}), como "PIX", "Cartão de Crédito"
 * ou "Dinheiro".
 */
@Entity
@Table(name = "meio_pagamento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MeioPagamento {

    /**
     * Identificador único do meio de pagamento gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nome único e descritivo do meio de pagamento (máximo de 50 caracteres).
     */
    @Column(nullable = false, unique = true, length = 50)
    private String nome;
}