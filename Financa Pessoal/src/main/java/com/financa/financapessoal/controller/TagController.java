package com.financa.financapessoal.controller;

import com.financa.financapessoal.dto.TagRequestDTO;
import com.financa.financapessoal.dto.TagResponseDTO;
import com.financa.financapessoal.security.UsuarioAutenticadoService;
import com.financa.financapessoal.service.TagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST responsável por expor os endpoints de consulta e gestão
 * da entidade {@link com.financa.financapessoal.model.Tag}, garantindo o
 * isolamento automático dos dados por utilizador autenticado.
 */
@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    /**
     * Lista todas as tags pertencentes ao utilizador autenticado, ordenadas
     * alfabeticamente pelo nome.
     *
     * @return Resposta HTTP 200 (OK) com a lista de tags do utilizador.
     */
    @GetMapping
    public ResponseEntity<List<TagResponseDTO>> listarPorUsuario() {
        Long usuarioId = usuarioAutenticadoService.obterUsuarioAtual().getId();
        return ResponseEntity.ok(tagService.listarPorUsuario(usuarioId));
    }

    /**
     * Busca uma tag específica pelo seu identificador, validando se pertence
     * ao utilizador autenticado.
     *
     * @param id Identificador único da tag.
     * @return Resposta HTTP 200 (OK) com os dados da tag encontrada.
     */
    @GetMapping("/{id}")
    public ResponseEntity<TagResponseDTO> buscarPorId(@PathVariable Long id) {
        Long usuarioId = usuarioAutenticadoService.obterUsuarioAtual().getId();
        return ResponseEntity.ok(tagService.buscarPorIdEUsuario(id, usuarioId));
    }

    /**
     * Cadastra uma nova tag vinculada ao utilizador autenticado após validar
     * os dados enviados no corpo do pedido.
     *
     * @param dto Dados da nova tag.
     * @return Resposta HTTP 201 (Created) com a tag recém-criada.
     */
    @PostMapping
    public ResponseEntity<TagResponseDTO> criar(@Valid @RequestBody TagRequestDTO dto) {
        Long usuarioId = usuarioAutenticadoService.obterUsuarioAtual().getId();
        TagResponseDTO tagCriada = tagService.criar(dto, usuarioId);
        return ResponseEntity.status(HttpStatus.CREATED).body(tagCriada);
    }

    /**
     * Atualiza o nome de uma tag existente pertencente ao utilizador autenticado.
     *
     * @param id  Identificador único da tag a ser atualizada.
     * @param dto Novos dados da tag.
     * @return Resposta HTTP 200 (OK) com a tag atualizada.
     */
    @PutMapping("/{id}")
    public ResponseEntity<TagResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody TagRequestDTO dto) {

        Long usuarioId = usuarioAutenticadoService.obterUsuarioAtual().getId();
        return ResponseEntity.ok(tagService.atualizar(id, dto, usuarioId));
    }

    /**
     * Remove uma tag pertencente ao utilizador autenticado.
     *
     * @param id Identificador único da tag a ser excluída.
     * @return Resposta HTTP 204 (No Content) após a remoção.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        Long usuarioId = usuarioAutenticadoService.obterUsuarioAtual().getId();
        tagService.excluir(id, usuarioId);
        return ResponseEntity.noContent().build();
    }
}