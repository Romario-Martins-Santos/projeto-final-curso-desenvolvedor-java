package com.financa.financapessoal.controller;

import com.financa.financapessoal.dto.TagRequestDTO;
import com.financa.financapessoal.dto.TagResponseDTO;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST responsável por expor os endpoints de consulta e gestão
 * da entidade {@link com.financa.financapessoal.model.Tag}, garantindo o
 * isolamento dos dados por utilizador.
 */
@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    /**
     * Lista todas as tags pertencentes ao utilizador informado, ordenadas
     * alfabeticamente pelo nome.
     *
     * @param usuarioId Identificador único do utilizador proprietário.
     * @return Resposta HTTP 200 (OK) com a lista de tags do utilizador.
     */
    @GetMapping
    public ResponseEntity<List<TagResponseDTO>> listarPorUsuario(@RequestParam Long usuarioId) {
        return ResponseEntity.ok(tagService.listarPorUsuario(usuarioId));
    }

    /**
     * Busca uma tag específica pelo seu identificador, validando se pertence
     * ao utilizador informado.
     *
     * @param id        Identificador único da tag.
     * @param usuarioId Identificador único do utilizador proprietário.
     * @return Resposta HTTP 200 (OK) com os dados da tag encontrada.
     */
    @GetMapping("/{id}")
    public ResponseEntity<TagResponseDTO> buscarPorId(
            @PathVariable Long id,
            @RequestParam Long usuarioId) {

        return ResponseEntity.ok(tagService.buscarPorIdEUsuario(id, usuarioId));
    }

    /**
     * Cadastra uma nova tag vinculada ao utilizador informado após validar
     * os dados enviados no corpo do pedido.
     *
     * @param usuarioId Identificador único do utilizador proprietário.
     * @param dto       Dados da nova tag.
     * @return Resposta HTTP 201 (Created) com a tag recém-criada.
     */
    @PostMapping
    public ResponseEntity<TagResponseDTO> criar(
            @RequestParam Long usuarioId,
            @Valid @RequestBody TagRequestDTO dto) {

        TagResponseDTO tagCriada = tagService.criar(dto, usuarioId);
        return ResponseEntity.status(HttpStatus.CREATED).body(tagCriada);
    }

    /**
     * Atualiza o nome de uma tag existente pertencente ao utilizador informado.
     *
     * @param id        Identificador único da tag a ser atualizada.
     * @param usuarioId Identificador único do utilizador proprietário.
     * @param dto       Novos dados da tag.
     * @return Resposta HTTP 200 (OK) com a tag atualizada.
     */
    @PutMapping("/{id}")
    public ResponseEntity<TagResponseDTO> atualizar(
            @PathVariable Long id,
            @RequestParam Long usuarioId,
            @Valid @RequestBody TagRequestDTO dto) {

        return ResponseEntity.ok(tagService.atualizar(id, dto, usuarioId));
    }

    /**
     * Remove uma tag pertencente ao utilizador informado.
     *
     * @param id        Identificador único da tag a ser excluída.
     * @param usuarioId Identificador único do utilizador proprietário.
     * @return Resposta HTTP 204 (No Content) após a remoção.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Long id,
            @RequestParam Long usuarioId) {

        tagService.excluir(id, usuarioId);
        return ResponseEntity.noContent().build();
    }
}