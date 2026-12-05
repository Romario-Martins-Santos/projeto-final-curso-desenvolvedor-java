package com.financa.financapessoal.service;

import com.financa.financapessoal.dto.TransacaoRequestDTO;
import com.financa.financapessoal.dto.TransacaoResponseDTO;
import com.financa.financapessoal.model.Categoria;
import com.financa.financapessoal.model.MeioPagamento;
import com.financa.financapessoal.model.Tag;
import com.financa.financapessoal.model.Tipo;
import com.financa.financapessoal.model.Transacao;
import com.financa.financapessoal.model.Usuario;
import com.financa.financapessoal.repository.TransacaoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Camada de serviço responsável pelas regras de negócio, validações financeiras,
 * cálculos de resumo e isolamento estrito por usuário nas operações da entidade {@link Transacao}.
 */
@Service
@RequiredArgsConstructor
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final UsuarioService usuarioService;
    private final CategoriaService categoriaService;
    private final MeioPagamentoService meioPagamentoService;
    private final TagService tagService;

    /**
     * Lista todas as transações pertencentes ao usuário autenticado, ordenadas
     * da mais recente para a mais antiga.
     *
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @return Lista de {@link TransacaoResponseDTO} do usuário.
     */
    @Transactional(readOnly = true)
    public List<TransacaoResponseDTO> listarPorUsuario(Long usuarioId) {
        return transacaoRepository.findByUsuarioIdOrderByDataTransacaoDesc(usuarioId)
                .stream()
                .map(TransacaoResponseDTO::new)
                .toList();
    }

    /**
     * Lista as transações do usuário autenticado filtradas pelo mês de competência
     * (formato {@code AAAA-MM}).
     *
     * @param usuarioId     Identificador único do {@link Usuario} proprietário.
     * @param mesReferencia Mês de referência no formato {@code AAAA-MM} (ex: "2026-12").
     * @return Lista de {@link TransacaoResponseDTO} do período informado.
     */
    @Transactional(readOnly = true)
    public List<TransacaoResponseDTO> listarPorMesReferencia(Long usuarioId, String mesReferencia) {
        return transacaoRepository.findByUsuarioIdAndMesReferenciaOrderByDataTransacaoDesc(usuarioId, mesReferencia.trim())
                .stream()
                .map(TransacaoResponseDTO::new)
                .toList();
    }

    /**
     * Lista as transações do usuário autenticado filtradas pela natureza da movimentação
     * ({@link Tipo#ENTRADA} ou {@link Tipo#SAIDA}).
     *
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @param tipo      Tipo da movimentação financeira.
     * @return Lista de {@link TransacaoResponseDTO} correspondente ao tipo informado.
     */
    @Transactional(readOnly = true)
    public List<TransacaoResponseDTO> listarPorTipo(Long usuarioId, Tipo tipo) {
        return transacaoRepository.findByUsuarioIdAndTipoOrderByDataTransacaoDesc(usuarioId, tipo)
                .stream()
                .map(TransacaoResponseDTO::new)
                .toList();
    }

    /**
     * Lista as transações do usuário autenticado associadas a uma {@link Categoria} específica.
     *
     * @param usuarioId   Identificador único do {@link Usuario} proprietário.
     * @param categoriaId Identificador único da {@link Categoria}.
     * @return Lista de {@link TransacaoResponseDTO} da categoria informada.
     */
    @Transactional(readOnly = true)
    public List<TransacaoResponseDTO> listarPorCategoria(Long usuarioId, Long categoriaId) {
        return transacaoRepository.findByUsuarioIdAndCategoriaIdOrderByDataTransacaoDesc(usuarioId, categoriaId)
                .stream()
                .map(TransacaoResponseDTO::new)
                .toList();
    }

    /**
     * Lista as transações do usuário autenticado vinculadas a uma {@link Tag} específica,
     * validando previamente se a tag pertence ao próprio usuário.
     *
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @param tagId     Identificador único da {@link Tag}.
     * @return Lista de {@link TransacaoResponseDTO} marcadas com a tag informada.
     * @throws EntityNotFoundException Caso a tag não exista ou pertença a outro usuário.
     */
    @Transactional(readOnly = true)
    public List<TransacaoResponseDTO> listarPorTag(Long usuarioId, Long tagId) {
        tagService.buscarEntidadePorIdEUsuario(tagId, usuarioId);
        return transacaoRepository.findByUsuarioIdAndTagsIdOrderByDataTransacaoDesc(usuarioId, tagId)
                .stream()
                .map(TransacaoResponseDTO::new)
                .toList();
    }

    /**
     * Busca uma transação específica pelo seu identificador, garantindo que ela
     * pertença ao usuário autenticado.
     *
     * @param id        Identificador único da transação.
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @return Objeto {@link TransacaoResponseDTO} correspondente.
     * @throws EntityNotFoundException Caso a transação não exista ou pertença a outro usuário.
     */
    @Transactional(readOnly = true)
    public TransacaoResponseDTO buscarPorIdEUsuario(Long id, Long usuarioId) {
        Transacao transacao = buscarEntidadePorIdEUsuario(id, usuarioId);
        return new TransacaoResponseDTO(transacao);
    }

    /**
     * Registra uma nova transação financeira vinculada ao usuário autenticado,
     * validando a compatibilidade entre o tipo do lançamento e a categoria,
     * a consistência de parcelas e a propriedade das tags selecionadas.
     *
     * @param dto       Dados de entrada validados da transação.
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @return Objeto {@link TransacaoResponseDTO} da transação recém-criada.
     */
    @Transactional
    public TransacaoResponseDTO criar(TransacaoRequestDTO dto, Long usuarioId) {
        Usuario usuario = usuarioService.buscarEntidadePorId(usuarioId);

        Transacao transacao = new Transacao();
        transacao.setUsuario(usuario);
        preencherEValidarDados(transacao, dto, usuarioId);

        Transacao transacaoSalva = transacaoRepository.save(transacao);
        return new TransacaoResponseDTO(transacaoSalva);
    }

    /**
     * Atualiza os dados de uma transação existente pertencente ao usuário autenticado.
     *
     * @param id        Identificador único da transação a ser atualizada.
     * @param dto       Novos dados da transação.
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @return Objeto {@link TransacaoResponseDTO} atualizado.
     * @throws EntityNotFoundException Caso a transação não exista ou pertença a outro usuário.
     */
    @Transactional
    public TransacaoResponseDTO atualizar(Long id, TransacaoRequestDTO dto, Long usuarioId) {
        Transacao transacao = buscarEntidadePorIdEUsuario(id, usuarioId);
        preencherEValidarDados(transacao, dto, usuarioId);

        Transacao transacaoAtualizada = transacaoRepository.save(transacao);
        return new TransacaoResponseDTO(transacaoAtualizada);
    }

    /**
     * Remove uma transação pertencente ao usuário autenticado.
     *
     * @param id        Identificador único da transação a ser excluída.
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @throws EntityNotFoundException Caso a transação não exista ou pertença a outro usuário.
     */
    @Transactional
    public void excluir(Long id, Long usuarioId) {
        Transacao transacao = buscarEntidadePorIdEUsuario(id, usuarioId);
        transacaoRepository.delete(transacao);
    }

    /**
     * Calcula o valor total de movimentações ({@link Tipo#ENTRADA} ou {@link Tipo#SAIDA})
     * de um usuário em determinado mês de referência.
     *
     * @param usuarioId     Identificador único do {@link Usuario} proprietário.
     * @param mesReferencia Mês de referência no formato {@code AAAA-MM}.
     * @param tipo          Natureza da movimentação financeira.
     * @return Soma dos valores encontrados, ou {@link BigDecimal#ZERO} caso não haja registros.
     */
    @Transactional(readOnly = true)
    public BigDecimal calcularTotalPorMesETipo(Long usuarioId, String mesReferencia, Tipo tipo) {
        BigDecimal total = transacaoRepository.somarValorPorUsuarioMesETipo(usuarioId, mesReferencia.trim(), tipo);
        return total != null ? total : BigDecimal.ZERO;
    }

    /**
     * Calcula o saldo líquido mensal do usuário (total de entradas menos total de saídas)
     * para o mês de referência informado.
     *
     * @param usuarioId     Identificador único do {@link Usuario} proprietário.
     * @param mesReferencia Mês de referência no formato {@code AAAA-MM}.
     * @return Saldo líquido do mês ({@code entradas - saídas}).
     */
    @Transactional(readOnly = true)
    public BigDecimal calcularSaldoMensal(Long usuarioId, String mesReferencia) {
        BigDecimal entradas = calcularTotalPorMesETipo(usuarioId, mesReferencia, Tipo.ENTRADA);
        BigDecimal saidas = calcularTotalPorMesETipo(usuarioId, mesReferencia, Tipo.SAIDA);
        return entradas.subtract(saidas);
    }

    /**
     * Método auxiliar interno para recuperar uma entidade {@link Transacao} garantindo
     * que ela pertence ao usuário informado.
     *
     * @param id        Identificador único da transação.
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @return Entidade {@link Transacao} gerida pelo JPA.
     * @throws EntityNotFoundException Caso a transação não exista ou pertença a outro usuário.
     */
    @Transactional(readOnly = true)
    public Transacao buscarEntidadePorIdEUsuario(Long id, Long usuarioId) {
        return transacaoRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new EntityNotFoundException("Transação não encontrada com o ID: " + id));
    }

    /**
     * Valida as regras de negócio da transação e preenche seus atributos e relacionamentos.
     */
    private void preencherEValidarDados(Transacao transacao, TransacaoRequestDTO dto, Long usuarioId) {
        validarParcelamento(dto.getParcelaAtual(), dto.getTotalParcelas());

        Categoria categoria = categoriaService.buscarEntidadePorId(dto.getCategoriaId());
        if (categoria.getTipo() != dto.getTipo()) {
            throw new IllegalArgumentException(
                    "A categoria '" + categoria.getNome() + "' é do tipo " + categoria.getTipo() +
                            " e não pode ser usada em uma transação de " + dto.getTipo() + "."
            );
        }

        MeioPagamento meioPagamento = meioPagamentoService.buscarEntidadePorId(dto.getMeioPagamentoId());
        Set<Tag> tags = tagService.buscarEntidadesPorIdsEUsuario(dto.getTagIds(), usuarioId);

        transacao.setDataTransacao(dto.getDataTransacao());
        transacao.setDescricao(dto.getDescricao() != null ? dto.getDescricao().trim() : null);
        transacao.setValor(dto.getValor());
        transacao.setTipo(dto.getTipo());
        transacao.setMesReferencia(dto.getMesReferencia().trim());
        transacao.setBandeira(dto.getBandeira() != null && !dto.getBandeira().isBlank() ? dto.getBandeira().trim() : null);
        transacao.setParcelaAtual(dto.getParcelaAtual());
        transacao.setTotalParcelas(dto.getTotalParcelas());
        transacao.setCategoria(categoria);
        transacao.setMeioPagamento(meioPagamento);
        transacao.setTags(tags);
    }

    /**
     * Garante que os campos de parcelamento sejam preenchidos em conjunto e de forma coerente.
     */
    private void validarParcelamento(Integer parcelaAtual, Integer totalParcelas) {
        if ((parcelaAtual != null && totalParcelas == null) || (parcelaAtual == null && totalParcelas != null)) {
            throw new IllegalArgumentException("Para compras parceladas, informe tanto a parcela atual quanto o total de parcelas.");
        }
        if (parcelaAtual != null && parcelaAtual > totalParcelas) {
            throw new IllegalArgumentException("A parcela atual não pode ser maior que o total de parcelas.");
        }
    }
}