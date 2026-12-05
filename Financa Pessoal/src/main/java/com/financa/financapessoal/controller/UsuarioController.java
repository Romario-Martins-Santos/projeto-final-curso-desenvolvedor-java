package com.financa.financapessoal.controller;

import com.financa.financapessoal.dto.UsuarioRequestDTO;
import com.financa.financapessoal.dto.UsuarioResponseDTO;
import com.financa.financapessoal.model.Perfil;
import com.financa.financapessoal.security.UsuarioAutenticadoService;
import com.financa.financapessoal.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST responsável por expor os endpoints de consulta, cadastro
 * e gestão de perfil da entidade {@link com.financa.financapessoal.model.Usuario}.
 */
@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    /**
     * Lista todos os usuários cadastrados na plataforma.
     *
     * @return Resposta HTTP 200 (OK) com a lista de usuários.
     */
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    /**
     * Retorna os dados cadastrais do usuário atualmente autenticado na sessão OAuth2.
     *
     * @return Resposta HTTP 200 (OK) com os dados do usuário logado.
     */
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> obterUsuarioLogado() {
        Long usuarioId = usuarioAutenticadoService.obterUsuarioAtual().getId();
        return ResponseEntity.ok(usuarioService.buscarPorId(usuarioId));
    }

    /**
     * Busca um usuário específico pelo seu identificador único.
     *
     * @param id Identificador único do usuário.
     * @return Resposta HTTP 200 (OK) com os dados do usuário encontrado.
     */
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    /**
     * Busca um usuário cadastrado a partir do seu endereço de e-mail.
     *
     * @param email Endereço de e-mail do usuário.
     * @return Resposta HTTP 200 (OK) com os dados do usuário encontrado.
     */
    @GetMapping("/email")
    public ResponseEntity<UsuarioResponseDTO> buscarPorEmail(@RequestParam String email) {
        return ResponseEntity.ok(usuarioService.buscarPorEmail(email));
    }

    /**
     * Cadastra um novo usuário após validar os dados enviados.
     *
     * @param dto Dados cadastrais do novo usuário.
     * @return Resposta HTTP 201 (Created) com o usuário recém-criado.
     */
    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> criar(@Valid @RequestBody UsuarioRequestDTO dto) {
        UsuarioResponseDTO usuarioCriado = usuarioService.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioCriado);
    }

    /**
     * Atualiza os dados cadastrais (nome e e-mail) de um usuário existente.
     *
     * @param id  Identificador do usuário a ser atualizado.
     * @param dto Novos dados cadastrais do usuário.
     * @return Resposta HTTP 200 (OK) com o usuário atualizado.
     */
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequestDTO dto) {

        return ResponseEntity.ok(usuarioService.atualizar(id, dto));
    }

    /**
     * Altera o perfil de permissão de um usuário existente (ex: {@link Perfil#CLIENTE} ou {@link Perfil#ADMIN}).
     *
     * @param id     Identificador único do usuário.
     * @param perfil Novo perfil de acesso a ser atribuído.
     * @return Resposta HTTP 200 (OK) com o usuário atualizado.
     */
    @PatchMapping("/{id}/perfil")
    public ResponseEntity<UsuarioResponseDTO> alterarPerfil(
            @PathVariable Long id,
            @RequestParam Perfil perfil) {

        return ResponseEntity.ok(usuarioService.alterarPerfil(id, perfil));
    }

    /**
     * Remove um usuário pelo seu identificador único.
     *
     * @param id Identificador do usuário a ser excluído.
     * @return Resposta HTTP 204 (No Content) após a remoção.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        usuarioService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}