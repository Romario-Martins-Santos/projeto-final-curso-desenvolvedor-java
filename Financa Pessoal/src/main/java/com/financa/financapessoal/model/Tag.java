package com.financa.financapessoal.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidade que representa os marcadores personalizados criados por cada usuário
 * para classificar suas transações financeiras.
 *
 * <p>O relacionamento N:N com {@link Transacao} (via tabela associativa
 * {@code transacao_tag}) é gerenciado de forma unidirecional pela própria
 * classe {@link Transacao}, mantendo esta entidade enxuta.</p>
 */
@Entity
@Table(name = "tag")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Tag {

    /**
     * Identificador único da tag gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nome ou rótulo identificador da tag (ex: "Viagem", "Reembolso").
     */
    @Column(nullable = false, length = 50)
    private String nome;

    /**
     * Usuário proprietário da tag ({@link Usuario}).
     * Garante o isolamento de dados para que cada cliente visualize e gerencie
     * apenas os seus próprios marcadores.
     */
    @ManyToOne
    @JoinColumn(name = "fk_usuario_id", nullable = false)
    private Usuario usuario;
}