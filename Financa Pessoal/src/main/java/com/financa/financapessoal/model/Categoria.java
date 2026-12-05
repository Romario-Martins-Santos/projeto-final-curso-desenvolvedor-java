package com.financa.financapessoal.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidade que representa as categorias utilizadas para classificar e agrupar
 * as movimentações financeiras ({@link Transacao}), como "Alimentação",
 * "Transporte" ou "Salário".
 */
@Entity
@Table(name = "categoria")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Categoria {

    /**
     * Identificador único da categoria gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nome único e descritivo da categoria (máximo de 50 caracteres).
     */
    @Column(nullable = false, unique = true, length = 50)
    private String nome;

    /**
     * Natureza financeira da categoria ({@link Tipo#ENTRADA} ou {@link Tipo#SAIDA}),
     * armazenada em formato textual no banco de dados em vez de índice numérico.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Tipo tipo;
}