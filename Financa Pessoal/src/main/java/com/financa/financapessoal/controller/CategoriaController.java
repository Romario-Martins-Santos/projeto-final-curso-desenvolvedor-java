package com.financa.financapessoal.controller;

import com.financa.financapessoal.dto.CategoriaRequestDTO;
import com.financa.financapessoal.dto.CategoriaResponseDTO;
import com.financa.financapessoal.model.Tipo;
import com.financa.financapessoal.service.CategoriaService;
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
 * da entidade {@link com.financa.financapessoal.model.Categoria}.
 */
@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService categoriaService;

    /**
     * Lista todas as categorias ou filtra por tipo ({@link Tipo#ENTRADA} ou {@link Tipo#SAIDA})
     * quando o parâmetro opcional {@code tipo} é informado na URL.
     *
     * @param tipo Filtro opcional pela natureza da movimentação.
     * @return Resposta HTTP 200 (OK) com a lista de categorias.
     */
    @GetMapping
    public ResponseEntity<List<CategoriaResponseDTO>> listar(
            @RequestParam(required = false) Tipo tipo) {

        List<CategoriaResponseDTO> categorias = (tipo != null)
                ? categoriaService.listarPorTipo(tipo)
                : categoriaService.listarTodas();

        return ResponseEntity.ok(categorias);
    }

    /**
     * Busca uma categoria específica pelo seu identificador único.
     *
     * @param id Identificador da categoria.
     * @return Resposta HTTP 200 (OK) com os dados da categoria encontrada.
     */
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(categoriaService.buscarPorId(id));
    }

    /**
     * Cadastra uma nova categoria após validar os dados recebidos no corpo do pedido.
     *
     * @param dto Dados da nova categoria.
     * @return Resposta HTTP 201 (Created) com a categoria recém-criada.
     */
    @PostMapping
    public ResponseEntity<CategoriaResponseDTO> criar(@Valid @RequestBody CategoriaRequestDTO dto) {
        CategoriaResponseDTO categoriaCriada = categoriaService.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaCriada);
    }

    /**
     * Atualiza os dados de uma categoria existente.
     *
     * @param id  Identificador da categoria a ser atualizada.
     * @param dto Novos dados da categoria.
     * @return Resposta HTTP 200 (OK) com a categoria atualizada.
     */
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaRequestDTO dto) {

        return ResponseEntity.ok(categoriaService.atualizar(id, dto));
    }

    /**
     * Remove uma categoria pelo seu identificador único.
     *
     * @param id Identificador da categoria a ser excluída.
     * @return Resposta HTTP 204 (No Content) após a remoção.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        categoriaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}