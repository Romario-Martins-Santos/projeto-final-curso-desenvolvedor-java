package com.financa.financapessoal.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Entidade que representa cada usuário autenticado na plataforma.
 * Garante o isolamento dos dados financeiros e o controle de acesso por perfil.
 * Os campos complementares (CPF, telefone, data de nascimento e endereço) e a senha
 * aceitam valores nulos no banco para manter compatibilidade com o cadastro automático via Google OAuth2.
 */
@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /**
     * Hash BCrypt da senha para autenticação local.
     * Permanece nulo para usuários autenticados exclusivamente via Google OAuth2.
     */
    @Column(length = 255)
    private String senha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Perfil perfil;

    /**
     * CPF formatado (000.000.000-00). Único quando preenchido, mas aceita nulo
     * para contas criadas via login social.
     */
    @Column(length = 14, unique = true)
    private String cpf;

    @Column(length = 20)
    private String telefone;

    @Column(name = "data_nascimento")
    private LocalDate dataNascimento;

    @Column(length = 9)
    private String cep;

    @Column(length = 200)
    private String endereco;

    @Column(length = 100)
    private String cidade;

    /**
     * Sigla da Unidade Federativa (UF) com 2 caracteres (ex: DF, SP, RJ).
     */
    @Column(length = 2)
    private String estado;
}