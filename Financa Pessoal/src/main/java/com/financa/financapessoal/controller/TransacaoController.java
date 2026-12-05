package com.financa.financapessoal.controller;

import com.financa.financapessoal.dto.TransacaoRequestDTO;
import com.financa.financapessoal.dto.TransacaoResponseDTO;
import com.financa.financapessoal.model.Tipo;
import com.financa.financapessoal.service.TransacaoService;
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

import java.math.BigDecimal;
import java.util.List;

/**
 * Controlador REST responsável por expor os endpoints de consulta, registo,
 * atualização, exclusão e resumo financeiro da entidade {@link com.financa.financapessoal.model.Transacao},
 * garantindo o isolamento estrito dos dados por utilizador.
 */
@RestController
@RequestMapping("/api/transacoes")
@RequiredArgsConstructor
public class TransacaoController {

    private final TransacaoService transacaoService;

    /**
     * Lista as transações do utilizador informado, permitindo aplicar filtros opcionais
     * por mês de referência ({@code AAAA-MM}), tipo ({@link Tipo#ENTRADA} ou {@link Tipo#SAIDA}),
     * categoria ou tag.
     *
     * @param usuarioId     Identificador único do utilizador proprietário.
     * @param mesReferencia Filtro opcional pelo mês de competência (ex: "2026-12").
     * @param tipo          Filtro opcional pela natureza da movimentação.
     * @param categoriaId   Filtro opcional pelo identificador da categoria.
     * @param tagId         Filtro opcional pelo identificador da tag.
     * @return Resposta HTTP 200 (OK) com a lista de transações correspondente.
     */
    @GetMapping
    public ResponseEntity<List<TransacaoResponseDTO>> listar(
            @RequestParam Long usuarioId,
            @RequestParam(required = false) String mesReferencia,
            @RequestParam(required = false) Tipo tipo,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long tagId) {

        List<TransacaoResponseDTO> transacoes;

        if (mesReferencia != null && !mesReferencia.isBlank()) {
            transacoes = transacaoService.listarPorMesReferencia(usuarioId, mesReferencia);
        } else if (tipo != null) {
            transacoes = transacaoService.listarPorTipo(usuarioId, tipo);
        } else if (categoriaId != null) {
            transacoes = transacaoService.listarPorCategoria(usuarioId, categoriaId);
        } else if (tagId != null) {
            transacoes = transacaoService.listarPorTag(usuarioId, tagId);
        } else {
            transacoes = transacaoService.listarPorUsuario(usuarioId);
        }

        return ResponseEntity.ok(transacoes);
    }

    /**
     * Busca uma transação específica pelo seu identificador, validando se pertence
     * ao utilizador informado.
     *
     * @param id        Identificador único da transação.
     * @param usuarioId Identificador único do utilizador proprietário.
     * @return Resposta HTTP 200 (OK) com os dados da transação encontrada.
     */
    @GetMapping("/{id}")
    public ResponseEntity<TransacaoResponseDTO> buscarPorId(
            @PathVariable Long id,
            @RequestParam Long usuarioId) {

        return ResponseEntity.ok(transacaoService.buscarPorIdEUsuario(id, usuarioId));
    }

    /**
     * Calcula o resumo financeiro mensal do utilizador informado (total de entradas,
     * total de saídas e saldo líquido) para o mês de referência especificado.
     *
     * @param usuarioId     Identificador único do utilizador proprietário.
     * @param mesReferencia Mês de referência no formato {@code AAAA-MM} (ex: "2026-12").
     * @return Resposta HTTP 200 (OK) com os totais consolidados do período.
     */
    @GetMapping("/resumo")
    public ResponseEntity<ResumoMensalDTO> obterResumoMensal(
            @RequestParam Long usuarioId,
            @RequestParam String mesReferencia) {

        String mesNormalizado = mesReferencia.trim();
        BigDecimal totalEntradas = transacaoService.calcularTotalPorMesETipo(usuarioId, mesNormalizado, Tipo.ENTRADA);
        BigDecimal totalSaidas = transacaoService.calcularTotalPorMesETipo(usuarioId, mesNormalizado, Tipo.SAIDA);
        BigDecimal saldoMensal = transacaoService.calcularSaldoMensal(usuarioId, mesNormalizado);

        ResumoMensalDTO resumo = new ResumoMensalDTO(
                mesNormalizado,
                totalEntradas,
                totalSaidas,
                saldoMensal
        );

        return ResponseEntity.ok(resumo);
    }

    /**
     * Regista uma nova transação financeira vinculada ao utilizador informado
     * após validar os dados e regras de negócio.
     *
     * @param usuarioId Identificador único do utilizador proprietário.
     * @param dto       Dados da nova transação.
     * @return Resposta HTTP 201 (Created) com a transação recém-criada.
     */
    @PostMapping
    public ResponseEntity<TransacaoResponseDTO> criar(
            @RequestParam Long usuarioId,
            @Valid @RequestBody TransacaoRequestDTO dto) {

        TransacaoResponseDTO transacaoCriada = transacaoService.criar(dto, usuarioId);
        return ResponseEntity.status(HttpStatus.CREATED).body(transacaoCriada);
    }

    /**
     * Atualiza os dados de uma transação existente pertencente ao utilizador informado.
     *
     * @param id        Identificador único da transação a ser atualizada.
     * @param usuarioId Identificador único do utilizador proprietário.
     * @param dto       Novos dados da transação.
     * @return Resposta HTTP 200 (OK) com a transação atualizada.
     */
    @PutMapping("/{id}")
    public ResponseEntity<TransacaoResponseDTO> atualizar(
            @PathVariable Long id,
            @RequestParam Long usuarioId,
            @Valid @RequestBody TransacaoRequestDTO dto) {

        return ResponseEntity.ok(transacaoService.atualizar(id, dto, usuarioId));
    }

    /**
     * Remove uma transação pertencente ao utilizador informado.
     *
     * @param id        Identificador único da transação a ser excluída.
     * @param usuarioId Identificador único do utilizador proprietário.
     * @return Resposta HTTP 204 (No Content) após a remoção.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Long id,
            @RequestParam Long usuarioId) {

        transacaoService.excluir(id, usuarioId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Estrutura de resposta consolidada para o balanço financeiro mensal do utilizador.
     */
    public record ResumoMensalDTO(
            String mesReferencia,
            BigDecimal totalEntradas,
            BigDecimal totalSaidas,
            BigDecimal saldoMensal
    ) {
    }
}