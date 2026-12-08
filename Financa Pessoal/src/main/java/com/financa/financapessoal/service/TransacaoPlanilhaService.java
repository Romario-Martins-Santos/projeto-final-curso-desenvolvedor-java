package com.financa.financapessoal.service;

import com.financa.financapessoal.dto.ImportacaoPlanilhaResponseDTO;
import com.financa.financapessoal.dto.TransacaoRequestDTO;
import com.financa.financapessoal.model.Categoria;
import com.financa.financapessoal.model.MeioPagamento;
import com.financa.financapessoal.model.Tag;
import com.financa.financapessoal.model.Tipo;
import com.financa.financapessoal.model.Transacao;
import com.financa.financapessoal.model.Usuario;
import com.financa.financapessoal.repository.CategoriaRepository;
import com.financa.financapessoal.repository.MeioPagamentoRepository;
import com.financa.financapessoal.repository.TagRepository;
import com.financa.financapessoal.repository.TransacaoRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Camada de serviço responsável pela geração de planilha modelo, exportação
 * de movimentações financeiras e importação em lote via arquivos Excel ({@code .xlsx})
 * utilizando Apache POI.
 */
@Service
@RequiredArgsConstructor
public class TransacaoPlanilhaService {

    private static final String[] CABECALHOS = {
            "Data *",
            "Tipo *",
            "Mês Competência *",
            "Valor *",
            "Categoria *",
            "Meio de Pagamento *",
            "Descrição",
            "Bandeira",
            "Parcela Atual",
            "Total Parcelas",
            "Tags"
    };

    private static final DateTimeFormatter FORMATO_DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_DATA_ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private final TransacaoService transacaoService;
    private final TransacaoRepository transacaoRepository;
    private final CategoriaRepository categoriaRepository;
    private final MeioPagamentoRepository meioPagamentoRepository;
    private final TagRepository tagRepository;
    private final UsuarioService usuarioService;

    /**
     * Gera um arquivo Excel ({@code .xlsx}) modelo pronto para preenchimento,
     * contendo uma aba principal com linhas de exemplo e uma segunda aba com
     * instruções e os catálogos reais (categorias, meios de pagamento e tags) do usuário.
     *
     * @param usuarioId Identificador único do {@link Usuario} autenticado.
     * @return Array de bytes do arquivo {@code .xlsx} gerado.
     */
    public byte[] gerarPlanilhaModelo(Long usuarioId) {
        List<Categoria> categorias = categoriaRepository.findAll();
        List<MeioPagamento> meios = meioPagamentoRepository.findAllByOrderByNomeAsc();
        List<Tag> tags = tagRepository.findByUsuarioIdOrderByNomeAsc(usuarioId);

        String catSaidaExemplo = categorias.stream()
                .filter(c -> c.getTipo() == Tipo.SAIDA)
                .map(Categoria::getNome)
                .findFirst()
                .orElse("Alimentação");

        String catEntradaExemplo = categorias.stream()
                .filter(c -> c.getTipo() == Tipo.ENTRADA)
                .map(Categoria::getNome)
                .findFirst()
                .orElse("Salário");

        String meioExemplo = meios.stream()
                .map(MeioPagamento::getNome)
                .findFirst()
                .orElse("PIX");

        String tagExemplo = tags.isEmpty() ? "Fixo" : tags.get(0).getNome();

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            CellStyle headerStyle = criarEstiloCabecalho(workbook);
            CellStyle dateStyle = criarEstiloData(workbook);
            CellStyle currencyStyle = criarEstiloMoeda(workbook);

            // ABA 1: Lançamentos
            Sheet sheetLancamentos = workbook.createSheet("Lançamentos");
            criarLinhaCabecalho(sheetLancamentos, headerStyle);

            LocalDate hoje = LocalDate.now();
            String mesAtual = hoje.format(DateTimeFormatter.ofPattern("yyyy-MM"));

            // Linha de exemplo 1 (Saída)
            Row ex1 = sheetLancamentos.createRow(1);
            preencherCelulaData(ex1, 0, hoje, dateStyle);
            ex1.createCell(1).setCellValue("SAIDA");
            ex1.createCell(2).setCellValue(mesAtual);
            preencherCelulaMoeda(ex1, 3, new BigDecimal("125.90"), currencyStyle);
            ex1.createCell(4).setCellValue(catSaidaExemplo);
            ex1.createCell(5).setCellValue(meioExemplo);
            ex1.createCell(6).setCellValue("Exemplo: Supermercado da semana");
            ex1.createCell(7).setCellValue("");
            ex1.createCell(8).setCellValue("");
            ex1.createCell(9).setCellValue("");
            ex1.createCell(10).setCellValue(tagExemplo);

            // Linha de exemplo 2 (Entrada)
            Row ex2 = sheetLancamentos.createRow(2);
            preencherCelulaData(ex2, 0, hoje, dateStyle);
            ex2.createCell(1).setCellValue("ENTRADA");
            ex2.createCell(2).setCellValue(mesAtual);
            preencherCelulaMoeda(ex2, 3, new BigDecimal("3500.00"), currencyStyle);
            ex2.createCell(4).setCellValue(catEntradaExemplo);
            ex2.createCell(5).setCellValue(meioExemplo);
            ex2.createCell(6).setCellValue("Exemplo: Salário mensal");
            ex2.createCell(7).setCellValue("");
            ex2.createCell(8).setCellValue("");
            ex2.createCell(9).setCellValue("");
            ex2.createCell(10).setCellValue("");

            ajustarLarguraColunas(sheetLancamentos, CABECALHOS.length);

            // ABA 2: Instruções e Catálogos Disponíveis
            criarAbaCatalogos(workbook, headerStyle, categorias, meios, tags);

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao gerar a planilha modelo Excel.", e);
        }
    }

    /**
     * Exporta as transações do usuário autenticado para um arquivo Excel ({@code .xlsx}),
     * respeitando os filtros opcionais aplicados na consulta.
     *
     * @param usuarioId     Identificador único do {@link Usuario} autenticado.
     * @param mesReferencia Filtro opcional por mês de competência ({@code AAAA-MM}).
     * @param tipo          Filtro opcional pela natureza ({@link Tipo#ENTRADA} ou {@link Tipo#SAIDA}).
     * @param categoriaId   Filtro opcional por identificador da categoria.
     * @param tagId         Filtro opcional por identificador da tag.
     * @return Array de bytes do arquivo {@code .xlsx} gerado.
     */
    public byte[] exportarTransacoes(Long usuarioId, String mesReferencia, Tipo tipo, Long categoriaId, Long tagId) {
        List<Transacao> transacoes = buscarTransacoesFiltradas(usuarioId, mesReferencia, tipo, categoriaId, tagId);

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            CellStyle headerStyle = criarEstiloCabecalho(workbook);
            CellStyle dateStyle = criarEstiloData(workbook);
            CellStyle currencyStyle = criarEstiloMoeda(workbook);
            CellStyle totalStyle = criarEstiloTotal(workbook);

            Sheet sheet = workbook.createSheet("Movimentações");
            criarLinhaCabecalho(sheet, headerStyle);

            BigDecimal totalEntradas = BigDecimal.ZERO;
            BigDecimal totalSaidas = BigDecimal.ZERO;

            int rowIdx = 1;
            for (Transacao t : transacoes) {
                Row row = sheet.createRow(rowIdx++);
                preencherCelulaData(row, 0, t.getDataTransacao(), dateStyle);
                row.createCell(1).setCellValue(t.getTipo().name());
                row.createCell(2).setCellValue(t.getMesReferencia());
                preencherCelulaMoeda(row, 3, t.getValor(), currencyStyle);
                row.createCell(4).setCellValue(t.getCategoria() != null ? t.getCategoria().getNome() : "");
                row.createCell(5).setCellValue(t.getMeioPagamento() != null ? t.getMeioPagamento().getNome() : "");
                row.createCell(6).setCellValue(t.getDescricao() != null ? t.getDescricao() : "");
                row.createCell(7).setCellValue(t.getBandeira() != null ? t.getBandeira() : "");

                if (t.getParcelaAtual() != null) {
                    row.createCell(8).setCellValue(t.getParcelaAtual());
                } else {
                    row.createCell(8).setCellValue("");
                }

                if (t.getTotalParcelas() != null) {
                    row.createCell(9).setCellValue(t.getTotalParcelas());
                } else {
                    row.createCell(9).setCellValue("");
                }

                String tagsTexto = (t.getTags() == null || t.getTags().isEmpty())
                        ? ""
                        : t.getTags().stream()
                        .map(Tag::getNome)
                        .sorted()
                        .collect(Collectors.joining(", "));
                row.createCell(10).setCellValue(tagsTexto);

                if (t.getTipo() == Tipo.ENTRADA) {
                    totalEntradas = totalEntradas.add(t.getValor());
                } else {
                    totalSaidas = totalSaidas.add(t.getValor());
                }
            }

            // Linhas de resumo consolidado ao final da tabela
            rowIdx++;
            Row rowEntradas = sheet.createRow(rowIdx++);
            Cell lblEntradas = rowEntradas.createCell(2);
            lblEntradas.setCellValue("Total Entradas:");
            lblEntradas.setCellStyle(totalStyle);
            preencherCelulaMoeda(rowEntradas, 3, totalEntradas, totalStyle);

            Row rowSaidas = sheet.createRow(rowIdx++);
            Cell lblSaidas = rowSaidas.createCell(2);
            lblSaidas.setCellValue("Total Saídas:");
            lblSaidas.setCellStyle(totalStyle);
            preencherCelulaMoeda(rowSaidas, 3, totalSaidas, totalStyle);

            Row rowSaldo = sheet.createRow(rowIdx);
            Cell lblSaldo = rowSaldo.createCell(2);
            lblSaldo.setCellValue("Saldo Líquido:");
            lblSaldo.setCellStyle(totalStyle);
            preencherCelulaMoeda(rowSaldo, 3, totalEntradas.subtract(totalSaidas), totalStyle);

            ajustarLarguraColunas(sheet, CABECALHOS.length);

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao exportar transações para Excel.", e);
        }
    }

    /**
     * Lê um arquivo Excel ({@code .xlsx}) enviado pelo usuário, valida cada linha
     * de acordo com as regras de negócio e registra os lançamentos válidos no banco de dados.
     *
     * @param arquivo   Arquivo {@code .xlsx} recebido via multipart upload.
     * @param usuarioId Identificador único do {@link Usuario} autenticado.
     * @return Resumo da importação com contadores e eventual lista de erros por linha.
     */
    public ImportacaoPlanilhaResponseDTO importarPlanilha(MultipartFile arquivo, Long usuarioId) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new IllegalArgumentException("Selecione um arquivo Excel (.xlsx) válido para importar.");
        }

        String nomeArquivo = arquivo.getOriginalFilename();
        if (nomeArquivo == null || !nomeArquivo.toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            throw new IllegalArgumentException("Formato inválido. Envie apenas planilhas no formato .xlsx.");
        }

        Usuario usuario = usuarioService.buscarEntidadePorId(usuarioId);

        Map<String, Categoria> mapaCategorias = new HashMap<>();
        for (Categoria c : categoriaRepository.findAll()) {
            mapaCategorias.put(normalizarChave(c.getNome()), c);
        }

        Map<String, MeioPagamento> mapaMeios = new HashMap<>();
        for (MeioPagamento m : meioPagamentoRepository.findAllByOrderByNomeAsc()) {
            mapaMeios.put(normalizarChave(m.getNome()), m);
        }

        Map<String, Tag> mapaTagsUsuario = new HashMap<>();
        for (Tag t : tagRepository.findByUsuarioIdOrderByNomeAsc(usuarioId)) {
            mapaTagsUsuario.put(normalizarChave(t.getNome()), t);
        }

        DataFormatter formatter = new DataFormatter(new Locale("pt", "BR"));
        List<String> erros = new ArrayList<>();
        int totalLinhasLidas = 0;
        int totalImportadas = 0;

        try (InputStream is = arquivo.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            int ultimaLinha = sheet.getLastRowNum();

            for (int i = 1; i <= ultimaLinha; i++) {
                Row row = sheet.getRow(i);
                if (isLinhaVazia(row, formatter)) {
                    continue;
                }

                totalLinhasLidas++;
                int numeroLinhaExcel = i + 1;

                try {
                    TransacaoRequestDTO dto = converterLinhaParaDTO(
                            row,
                            formatter,
                            mapaCategorias,
                            mapaMeios,
                            mapaTagsUsuario,
                            usuario
                    );
                    transacaoService.criar(dto, usuarioId);
                    totalImportadas++;
                } catch (Exception e) {
                    erros.add("Linha " + numeroLinhaExcel + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Não foi possível ler o arquivo Excel enviado. Verifique se o arquivo não está corrompido.");
        }

        if (totalLinhasLidas == 0) {
            throw new IllegalArgumentException("A planilha não possui linhas de lançamentos preenchidas.");
        }

        String mensagem;
        if (erros.isEmpty()) {
            mensagem = totalImportadas + " lançamento(s) importado(s) com sucesso!";
        } else if (totalImportadas > 0) {
            mensagem = totalImportadas + " de " + totalLinhasLidas + " lançamento(s) importado(s). Verifique os avisos abaixo.";
        } else {
            mensagem = "Nenhum lançamento foi importado. Corrija os erros apontados e tente novamente.";
        }

        return new ImportacaoPlanilhaResponseDTO(totalLinhasLidas, totalImportadas, erros, mensagem);
    }

    private TransacaoRequestDTO converterLinhaParaDTO(
            Row row,
            DataFormatter formatter,
            Map<String, Categoria> mapaCategorias,
            Map<String, MeioPagamento> mapaMeios,
            Map<String, Tag> mapaTagsUsuario,
            Usuario usuario) {

        LocalDate dataTransacao = lerData(row.getCell(0), formatter);
        Tipo tipo = lerTipo(row.getCell(1), formatter);
        String mesReferencia = lerMesReferencia(row.getCell(2), formatter, dataTransacao);
        BigDecimal valor = lerValor(row.getCell(3), formatter);

        String nomeCategoria = lerTexto(row.getCell(4), formatter);
        if (nomeCategoria.isBlank()) {
            throw new IllegalArgumentException("A coluna 'Categoria' é obrigatória.");
        }
        Categoria categoria = mapaCategorias.get(normalizarChave(nomeCategoria));
        if (categoria == null) {
            throw new IllegalArgumentException("Categoria '" + nomeCategoria + "' não encontrada no sistema.");
        }

        String nomeMeio = lerTexto(row.getCell(5), formatter);
        if (nomeMeio.isBlank()) {
            throw new IllegalArgumentException("A coluna 'Meio de Pagamento' é obrigatória.");
        }
        MeioPagamento meioPagamento = mapaMeios.get(normalizarChave(nomeMeio));
        if (meioPagamento == null) {
            throw new IllegalArgumentException("Meio de pagamento '" + nomeMeio + "' não encontrado no sistema.");
        }

        String descricao = lerTexto(row.getCell(6), formatter);
        String bandeira = lerTexto(row.getCell(7), formatter);
        Integer parcelaAtual = lerInteiroOpcional(row.getCell(8), formatter, "Parcela Atual");
        Integer totalParcelas = lerInteiroOpcional(row.getCell(9), formatter, "Total Parcelas");
        String tagsTexto = lerTexto(row.getCell(10), formatter);

        Set<Long> tagIds = resolverOuCriarTags(tagsTexto, mapaTagsUsuario, usuario);

        TransacaoRequestDTO dto = new TransacaoRequestDTO();
        dto.setDataTransacao(dataTransacao);
        dto.setTipo(tipo);
        dto.setMesReferencia(mesReferencia);
        dto.setValor(valor);
        dto.setCategoriaId(categoria.getId());
        dto.setMeioPagamentoId(meioPagamento.getId());
        dto.setDescricao(descricao.isBlank() ? null : descricao);
        dto.setBandeira(bandeira.isBlank() ? null : bandeira);
        dto.setParcelaAtual(parcelaAtual);
        dto.setTotalParcelas(totalParcelas);
        dto.setTagIds(tagIds);
        return dto;
    }

    private Set<Long> resolverOuCriarTags(String tagsTexto, Map<String, Tag> mapaTagsUsuario, Usuario usuario) {
        Set<Long> ids = new HashSet<>();
        if (tagsTexto == null || tagsTexto.isBlank()) {
            return ids;
        }

        String[] partes = tagsTexto.split("[,;]");
        for (String parte : partes) {
            String nomeTag = parte.trim();
            if (nomeTag.isEmpty()) {
                continue;
            }
            if (nomeTag.length() > 50) {
                throw new IllegalArgumentException("O nome da tag '" + nomeTag + "' excede 50 caracteres.");
            }

            String chave = normalizarChave(nomeTag);
            Tag tag = mapaTagsUsuario.get(chave);
            if (tag == null) {
                Tag novaTag = new Tag();
                novaTag.setNome(nomeTag);
                novaTag.setUsuario(usuario);
                tag = tagRepository.save(novaTag);
                mapaTagsUsuario.put(chave, tag);
            }
            ids.add(tag.getId());
        }
        return ids;
    }

    private LocalDate lerData(Cell cell, DataFormatter formatter) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            throw new IllegalArgumentException("A coluna 'Data' é obrigatória.");
        }

        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().toLocalDate();
        }

        String texto = formatter.formatCellValue(cell).trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("A coluna 'Data' é obrigatória.");
        }

        try {
            if (texto.contains("/")) {
                return LocalDate.parse(texto, FORMATO_DATA_BR);
            }
            return LocalDate.parse(texto, FORMATO_DATA_ISO);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data inválida ('" + texto + "'). Use o formato DD/MM/AAAA ou AAAA-MM-DD.");
        }
    }

    private Tipo lerTipo(Cell cell, DataFormatter formatter) {
        String texto = lerTexto(cell, formatter);
        if (texto.isBlank()) {
            throw new IllegalArgumentException("A coluna 'Tipo' é obrigatória (informe ENTRADA ou SAIDA).");
        }

        String chave = normalizarChave(texto);
        if ("entrada".equals(chave) || "receita".equals(chave)) {
            return Tipo.ENTRADA;
        }
        if ("saida".equals(chave) || "despesa".equals(chave)) {
            return Tipo.SAIDA;
        }
        throw new IllegalArgumentException("Tipo inválido ('" + texto + "'). Informe ENTRADA ou SAIDA.");
    }

    private String lerMesReferencia(Cell cell, DataFormatter formatter, LocalDate dataFallback) {
        String texto = lerTexto(cell, formatter);
        if (texto.isBlank()) {
            return dataFallback.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        }

        // Aceita MM/AAAA e converte para AAAA-MM
        if (texto.matches("^(0[1-9]|1[0-2])/\\d{4}$")) {
            String[] partes = texto.split("/");
            return partes[1] + "-" + partes[0];
        }

        if (texto.matches("^\\d{4}-(0[1-9]|1[0-2])$")) {
            return texto;
        }

        throw new IllegalArgumentException("Mês de competência inválido ('" + texto + "'). Use AAAA-MM (ex: 2026-12) ou MM/AAAA.");
    }

    private BigDecimal lerValor(Cell cell, DataFormatter formatter) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            throw new IllegalArgumentException("A coluna 'Valor' é obrigatória.");
        }

        BigDecimal valor;
        if (cell.getCellType() == CellType.NUMERIC) {
            valor = BigDecimal.valueOf(cell.getNumericCellValue());
        } else {
            String texto = formatter.formatCellValue(cell)
                    .replace("R$", "")
                    .replace(" ", "")
                    .trim();

            if (texto.isEmpty()) {
                throw new IllegalArgumentException("A coluna 'Valor' é obrigatória.");
            }

            // Trata separadores brasileiros (ex: 1.250,90) e americanos (ex: 1250.90)
            if (texto.contains(",") && texto.contains(".")) {
                texto = texto.replace(".", "").replace(",", ".");
            } else if (texto.contains(",")) {
                texto = texto.replace(",", ".");
            }

            try {
                valor = new BigDecimal(texto);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Valor monetário inválido ('" + formatter.formatCellValue(cell) + "').");
            }
        }

        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor da transação deve ser maior que zero.");
        }
        return valor;
    }

    private Integer lerInteiroOpcional(Cell cell, DataFormatter formatter, String nomeColuna) {
        String texto = lerTexto(cell, formatter);
        if (texto.isBlank()) {
            return null;
        }
        try {
            int numero = Integer.parseInt(texto.replace(".0", "").trim());
            if (numero <= 0) {
                throw new IllegalArgumentException("A coluna '" + nomeColuna + "' deve ser maior que zero.");
            }
            return numero;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Número inválido na coluna '" + nomeColuna + "': '" + texto + "'.");
        }
    }

    private String lerTexto(Cell cell, DataFormatter formatter) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return "";
        }
        return formatter.formatCellValue(cell).trim();
    }

    private boolean isLinhaVazia(Row row, DataFormatter formatter) {
        if (row == null) {
            return true;
        }
        for (int c = 0; c < CABECALHOS.length; c++) {
            if (!lerTexto(row.getCell(c), formatter).isBlank()) {
                return false;
            }
        }
        return true;
    }

    private String normalizarChave(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private List<Transacao> buscarTransacoesFiltradas(
            Long usuarioId,
            String mesReferencia,
            Tipo tipo,
            Long categoriaId,
            Long tagId) {

        if (mesReferencia != null && !mesReferencia.isBlank()) {
            return transacaoRepository.findByUsuarioIdAndMesReferenciaOrderByDataTransacaoDesc(usuarioId, mesReferencia.trim());
        }
        if (tipo != null) {
            return transacaoRepository.findByUsuarioIdAndTipoOrderByDataTransacaoDesc(usuarioId, tipo);
        }
        if (categoriaId != null) {
            return transacaoRepository.findByUsuarioIdAndCategoriaIdOrderByDataTransacaoDesc(usuarioId, categoriaId);
        }
        if (tagId != null) {
            return transacaoRepository.findByUsuarioIdAndTagsIdOrderByDataTransacaoDesc(usuarioId, tagId);
        }
        return transacaoRepository.findByUsuarioIdOrderByDataTransacaoDesc(usuarioId);
    }

    private void criarLinhaCabecalho(Sheet sheet, CellStyle headerStyle) {
        Row headerRow = sheet.createRow(0);
        headerRow.setHeightInPoints(24);
        for (int i = 0; i < CABECALHOS.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(CABECALHOS[i]);
            cell.setCellStyle(headerStyle);
        }
    }

    private void criarAbaCatalogos(
            Workbook workbook,
            CellStyle headerStyle,
            List<Categoria> categorias,
            List<MeioPagamento> meios,
            List<Tag> tags) {

        Sheet sheetInfo = workbook.createSheet("Catálogos Disponíveis");
        Row header = sheetInfo.createRow(0);
        header.setHeightInPoints(22);

        String[] titulos = {"Categoria Cadastrada", "Tipo da Categoria", "Meio de Pagamento", "Suas Tags"};
        for (int i = 0; i < titulos.length; i++) {
            Cell c = header.createCell(i);
            c.setCellValue(titulos[i]);
            c.setCellStyle(headerStyle);
        }

        int maxLinhas = Math.max(categorias.size(), Math.max(meios.size(), tags.size()));
        for (int i = 0; i < maxLinhas; i++) {
            Row r = sheetInfo.createRow(i + 1);
            if (i < categorias.size()) {
                r.createCell(0).setCellValue(categorias.get(i).getNome());
                r.createCell(1).setCellValue(categorias.get(i).getTipo().name());
            }
            if (i < meios.size()) {
                r.createCell(2).setCellValue(meios.get(i).getNome());
            }
            if (i < tags.size()) {
                r.createCell(3).setCellValue(tags.get(i).getNome());
            }
        }

        ajustarLarguraColunas(sheetInfo, titulos.length);
    }

    private void preencherCelulaData(Row row, int col, LocalDate data, CellStyle style) {
        Cell cell = row.createCell(col);
        if (data != null) {
            cell.setCellValue(data);
            cell.setCellStyle(style);
        }
    }

    private void preencherCelulaMoeda(Row row, int col, BigDecimal valor, CellStyle style) {
        Cell cell = row.createCell(col);
        if (valor != null) {
            cell.setCellValue(valor.doubleValue());
            cell.setCellStyle(style);
        }
    }

    private void ajustarLarguraColunas(Sheet sheet, int totalColunas) {
        for (int i = 0; i < totalColunas; i++) {
            sheet.autoSizeColumn(i);
            int larguraAtual = sheet.getColumnWidth(i);
            sheet.setColumnWidth(i, Math.min(larguraAtual + 900, 12000));
        }
    }

    private CellStyle criarEstiloCabecalho(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);

        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        return style;
    }

    private CellStyle criarEstiloData(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        CreationHelper helper = workbook.getCreationHelper();
        style.setDataFormat(helper.createDataFormat().getFormat("dd/MM/yyyy"));
        return style;
    }

    private CellStyle criarEstiloMoeda(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        CreationHelper helper = workbook.getCreationHelper();
        style.setDataFormat(helper.createDataFormat().getFormat("R$ #,##0.00"));
        return style;
    }

    private CellStyle criarEstiloTotal(Workbook workbook) {
        CellStyle style = criarEstiloMoeda(workbook);
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }
}