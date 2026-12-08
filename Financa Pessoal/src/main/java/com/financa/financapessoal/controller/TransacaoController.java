package com.financa.financapessoal.controller;

import com.financa.financapessoal.dto.ImportacaoPlanilhaResponseDTO;
import com.financa.financapessoal.dto.TransacaoRequestDTO;
import com.financa.financapessoal.dto.TransacaoResponseDTO;
import com.financa.financapessoal.model.Tipo;
import com.financa.financapessoal.security.UsuarioAutenticadoService;
import com.financa.financapessoal.service.TransacaoPlanilhaService;
import com.financa.financapessoal.service.TransacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Controlador REST responsável por expor os endpoints de consulta, registo,
 * atualização, exclusão, resumo financeiro e integração com planilhas Excel ({@code .xlsx})
 * da entidade {@link com.financa.financapessoal.model.Transacao}, garantindo o isolamento
 * estrito dos dados por utilizador autenticado.
 */
@RestController
@RequestMapping("/api/transacoes")
@RequiredArgsConstructor
public class TransacaoController {

    private static final MediaType MEDIA_TYPE_XLSX =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final TransacaoService transacaoService;
    private final TransacaoPlanilhaService transacaoPlanilhaService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    /**
     * Lista as transações do utilizador autenticado, permitindo aplicar filtros opcionais
     * por mês de referência ({@code AAAA-MM}), tipo ({@link Tipo#ENTRADA} ou {@link Tipo#SAIDA}),
     * categoria ou tag.
     *
     * @param mesReferencia Filtro opcional pelo mês de competência (ex: "2026-12").
     * @param tipo          Filtro opcional pela natureza da movimentação.
     * @param categoriaId   Filtro opcional pelo identificador da categoria.
     * @param tagId         Filtro opcional pelo identificador da tag.
     * @return Resposta HTTP 200 (OK) com a lista de transações correspondente.
     */
    @GetMapping
    public ResponseEntity<List<TransacaoResponseDTO>> listar(
            @RequestParam(required = false) String mesReferencia,
            @RequestParam(required = false) Tipo tipo,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long tagId) {

        Long usuarioId = usuarioAutenticadoService.obterUsuarioAtual().getId();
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
     * ao utilizador autenticado.
     *
     * @param id Identificador único da transação.
     * @return Resposta HTTP 200 (OK) com os dados da transação encontrada.
     */
    @GetMapping("/{id}")
    public ResponseEntity<TransacaoResponseDTO> buscarPorId(@PathVariable Long id) {
        Long usuarioId = usuarioAutenticadoService.obterUsuarioAtual().getId();
        return ResponseEntity.ok(transacaoService.buscarPorIdEUsuario(id, usuarioId));
    }

    /**
     * Calcula o resumo financeiro mensal do utilizador autenticado (total de entradas,
     * total de saídas e saldo líquido) para o mês de referência especificado.
     *
     * @param mesReferencia Mês de referência no formato {@code AAAA-MM} (ex: "2026-12").
     * @return Resposta HTTP 200 (OK) com os totais consolidados do período.
     */
    @GetMapping("/resumo")
    public ResponseEntity<ResumoMensalDTO> obterResumoMensal(@RequestParam String mesReferencia) {
        Long usuarioId = usuarioAutenticadoService.obterUsuarioAtual().getId();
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
     * Gera e disponibiliza para download uma planilha Excel ({@code .xlsx}) modelo
     * contendo exemplos de preenchimento e os catálogos cadastrados do utilizador.
     *
     * @return Resposta HTTP 200 (OK) com o arquivo {@code .xlsx} em anexo.
     */
    @GetMapping("/planilha/modelo")
    public ResponseEntity<byte[]> baixarPlanilhaModelo() {
        Long usuarioId = usuarioAutenticadoService.obterUsuarioAtual().getId();
        byte[] arquivo = transacaoPlanilhaService.gerarPlanilhaModelo(usuarioId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MEDIA_TYPE_XLSX);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename("modelo_importacao_transacoes.xlsx", StandardCharsets.UTF_8)
                        .build()
        );

        return new ResponseEntity<>(arquivo, headers, HttpStatus.OK);
    }

    /**
     * Exporta as movimentações financeiras do utilizador autenticado para uma planilha
     * Excel ({@code .xlsx}), aplicando os mesmos filtros opcionais da listagem.
     *
     * @param mesReferencia Filtro opcional pelo mês de competência ({@code AAAA-MM}).
     * @param tipo          Filtro opcional pela natureza da movimentação.
     * @param categoriaId   Filtro opcional pelo identificador da categoria.
     * @param tagId         Filtro opcional pelo identificador da tag.
     * @return Resposta HTTP 200 (OK) com o arquivo {@code .xlsx} gerado.
     */
    @GetMapping("/planilha/exportar")
    public ResponseEntity<byte[]> exportarPlanilha(
            @RequestParam(required = false) String mesReferencia,
            @RequestParam(required = false) Tipo tipo,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long tagId) {

        Long usuarioId = usuarioAutenticadoService.obterUsuarioAtual().getId();
        byte[] arquivo = transacaoPlanilhaService.exportarTransacoes(
                usuarioId, mesReferencia, tipo, categoriaId, tagId
        );

        String sufixo = (mesReferencia != null && !mesReferencia.isBlank())
                ? "_" + mesReferencia.trim().replaceAll("[^0-9\\-]", "")
                : "";
        String nomeArquivo = "movimentacoes" + sufixo + ".xlsx";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MEDIA_TYPE_XLSX);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(nomeArquivo, StandardCharsets.UTF_8)
                        .build()
        );

        return new ResponseEntity<>(arquivo, headers, HttpStatus.OK);
    }

    /**
     * Recebe uma planilha Excel ({@code .xlsx}) via upload e importa em lote
     * os lançamentos financeiros válidos para a conta do utilizador autenticado.
     *
     * @param arquivo Arquivo Excel ({@code .xlsx}) enviado no formulário multipart.
     * @return Resposta HTTP 200 (OK) com o resumo da importação e eventuais avisos por linha.
     */
    @PostMapping(value = "/planilha/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportacaoPlanilhaResponseDTO> importarPlanilha(
            @RequestParam("arquivo") MultipartFile arquivo) {

        Long usuarioId = usuarioAutenticadoService.obterUsuarioAtual().getId();
        ImportacaoPlanilhaResponseDTO resultado = transacaoPlanilhaService.importarPlanilha(arquivo, usuarioId);
        return ResponseEntity.ok(resultado);
    }

    /**
     * Regista uma nova transação financeira vinculada ao utilizador autenticado
     * após validar os dados e regras de negócio.
     *
     * @param dto Dados da nova transação.
     * @return Resposta HTTP 201 (Created) com a transação recém-criada.
     */
    @PostMapping
    public ResponseEntity<TransacaoResponseDTO> criar(@Valid @RequestBody TransacaoRequestDTO dto) {
        Long usuarioId = usuarioAutenticadoService.obterUsuarioAtual().getId();
        TransacaoResponseDTO transacaoCriada = transacaoService.criar(dto, usuarioId);
        return ResponseEntity.status(HttpStatus.CREATED).body(transacaoCriada);
    }

    /**
     * Atualiza os dados de uma transação existente pertencente ao utilizador autenticado.
     *
     * @param id  Identificador único da transação a ser atualizada.
     * @param dto Novos dados da transação.
     * @return Resposta HTTP 200 (OK) com a transação atualizada.
     */
    @PutMapping("/{id}")
    public ResponseEntity<TransacaoResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody TransacaoRequestDTO dto) {

        Long usuarioId = usuarioAutenticadoService.obterUsuarioAtual().getId();
        return ResponseEntity.ok(transacaoService.atualizar(id, dto, usuarioId));
    }

    /**
     * Remove uma transação pertencente ao utilizador autenticado.
     *
     * @param id Identificador único da transação a ser excluída.
     * @return Resposta HTTP 204 (No Content) após a remoção.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        Long usuarioId = usuarioAutenticadoService.obterUsuarioAtual().getId();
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