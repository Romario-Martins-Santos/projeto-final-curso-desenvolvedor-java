package com.financa.financapessoal.controller;

import com.financa.financapessoal.dto.MeioPagamentoRequestDTO;
import com.financa.financapessoal.dto.MeioPagamentoResponseDTO;
import com.financa.financapessoal.service.MeioPagamentoService;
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
 * da entidade {@link com.financa.financapessoal.model.MeioPagamento}.
 */
@RestController
@RequestMapping("/api/meios-pagamento")
@RequiredArgsConstructor
public class MeioPagamentoController {

    private final MeioPagamentoService meioPagamentoService;

    /**
     * Lista todos os meios de pagamento cadastrados em ordem alfabética pelo nome.
     *
     * @return Resposta HTTP 200 (OK) com a lista ordenada de meios de pagamento.
     */
    @GetMapping
    public ResponseEntity<List<MeioPagamentoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(meioPagamentoService.listarTodos());
    }

    /**
     * Busca um meio de pagamento específico pelo seu identificador único.
     *
     * @param id Identificador do meio de pagamento.
     * @return Resposta HTTP 200 (OK) com os dados do meio de pagamento encontrado.
     */
    @GetMapping("/{id}")
    public ResponseEntity<MeioPagamentoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(meioPagamentoService.buscarPorId(id));
    }

    /**
     * Cadastra um novo meio de pagamento após validar os dados enviados.
     *
     * @param dto Dados do novo meio de pagamento.
     * @return Resposta HTTP 201 (Created) com o registo recém-criado.
     */
    @PostMapping
    public ResponseEntity<MeioPagamentoResponseDTO> criar(@Valid @RequestBody MeioPagamentoRequestDTO dto) {
        MeioPagamentoResponseDTO meioPagamentoCriado = meioPagamentoService.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(meioPagamentoCriado);
    }

    /**
     * Atualiza o nome de um meio de pagamento existente.
     *
     * @param id  Identificador do meio de pagamento a ser atualizado.
     * @param dto Novos dados do meio de pagamento.
     * @return Resposta HTTP 200 (OK) com o registo atualizado.
     */
    @PutMapping("/{id}")
    public ResponseEntity<MeioPagamentoResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody MeioPagamentoRequestDTO dto) {

        return ResponseEntity.ok(meioPagamentoService.atualizar(id, dto));
    }

    /**
     * Remove um meio de pagamento pelo seu identificador único.
     *
     * @param id Identificador do meio de pagamento a ser excluído.
     * @return Resposta HTTP 204 (No Content) após a remoção.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        meioPagamentoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}