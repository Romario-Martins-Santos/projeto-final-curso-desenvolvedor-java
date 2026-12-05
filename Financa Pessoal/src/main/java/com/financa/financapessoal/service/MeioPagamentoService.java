package com.financa.financapessoal.service;

import com.financa.financapessoal.dto.MeioPagamentoRequestDTO;
import com.financa.financapessoal.dto.MeioPagamentoResponseDTO;
import com.financa.financapessoal.model.MeioPagamento;
import com.financa.financapessoal.repository.MeioPagamentoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Camada de serviço responsável pelas regras de negócio e operações
 * referentes à entidade {@link MeioPagamento}.
 */
@Service
@RequiredArgsConstructor
public class MeioPagamentoService {

    private final MeioPagamentoRepository meioPagamentoRepository;

    /**
     * Lista todos os meios de pagamento cadastrados em ordem alfabética pelo nome.
     *
     * @return Lista de {@link MeioPagamentoResponseDTO} ordenada de forma crescente.
     */
    @Transactional(readOnly = true)
    public List<MeioPagamentoResponseDTO> listarTodos() {
        return meioPagamentoRepository.findAllByOrderByNomeAsc()
                .stream()
                .map(MeioPagamentoResponseDTO::new)
                .toList();
    }

    /**
     * Busca um meio de pagamento específico pelo seu identificador.
     *
     * @param id Identificador único do meio de pagamento.
     * @return Objeto {@link MeioPagamentoResponseDTO} correspondente.
     * @throws EntityNotFoundException Caso nenhum meio de pagamento seja encontrado com o ID informado.
     */
    @Transactional(readOnly = true)
    public MeioPagamentoResponseDTO buscarPorId(Long id) {
        MeioPagamento meioPagamento = buscarEntidadePorId(id);
        return new MeioPagamentoResponseDTO(meioPagamento);
    }

    /**
     * Cadastra um novo meio de pagamento após garantir que o nome ainda não está em uso.
     *
     * @param dto Dados de entrada validados do meio de pagamento.
     * @return Objeto {@link MeioPagamentoResponseDTO} do registo recém-criado.
     * @throws IllegalArgumentException Caso já exista um meio de pagamento com o mesmo nome.
     */
    @Transactional
    public MeioPagamentoResponseDTO criar(MeioPagamentoRequestDTO dto) {
        String nomeNormalizado = dto.getNome().trim();

        if (meioPagamentoRepository.existsByNomeIgnoreCase(nomeNormalizado)) {
            throw new IllegalArgumentException("Já existe um meio de pagamento cadastrado com o nome: " + nomeNormalizado);
        }

        MeioPagamento meioPagamento = new MeioPagamento();
        meioPagamento.setNome(nomeNormalizado);

        MeioPagamento meioPagamentoSalvo = meioPagamentoRepository.save(meioPagamento);
        return new MeioPagamentoResponseDTO(meioPagamentoSalvo);
    }

    /**
     * Atualiza o nome de um meio de pagamento existente, evitando conflito com outros registos.
     *
     * @param id  Identificador do meio de pagamento a ser atualizado.
     * @param dto Novos dados do meio de pagamento.
     * @return Objeto {@link MeioPagamentoResponseDTO} atualizado.
     * @throws EntityNotFoundException  Caso o meio de pagamento não exista.
     * @throws IllegalArgumentException Caso o novo nome já esteja em uso por outro registo.
     */
    @Transactional
    public MeioPagamentoResponseDTO atualizar(Long id, MeioPagamentoRequestDTO dto) {
        MeioPagamento meioPagamento = buscarEntidadePorId(id);
        String nomeNormalizado = dto.getNome().trim();

        boolean nomeAlterado = !meioPagamento.getNome().equalsIgnoreCase(nomeNormalizado);
        if (nomeAlterado && meioPagamentoRepository.existsByNomeIgnoreCase(nomeNormalizado)) {
            throw new IllegalArgumentException("Já existe outro meio de pagamento cadastrado com o nome: " + nomeNormalizado);
        }

        meioPagamento.setNome(nomeNormalizado);

        MeioPagamento meioPagamentoAtualizado = meioPagamentoRepository.save(meioPagamento);
        return new MeioPagamentoResponseDTO(meioPagamentoAtualizado);
    }

    /**
     * Remove um meio de pagamento pelo seu identificador.
     *
     * @param id Identificador do meio de pagamento a ser excluído.
     * @throws EntityNotFoundException Caso o meio de pagamento não exista.
     */
    @Transactional
    public void excluir(Long id) {
        if (!meioPagamentoRepository.existsById(id)) {
            throw new EntityNotFoundException("Meio de pagamento não encontrado com o ID: " + id);
        }
        meioPagamentoRepository.deleteById(id);
    }

    /**
     * Método auxiliar interno para recuperar a entidade {@link MeioPagamento} gerida pelo JPA,
     * utilizado nas associações criadas pelo serviço de transações.
     *
     * @param id Identificador único do meio de pagamento.
     * @return Entidade {@link MeioPagamento}.
     * @throws EntityNotFoundException Caso o meio de pagamento não seja encontrado.
     */
    @Transactional(readOnly = true)
    public MeioPagamento buscarEntidadePorId(Long id) {
        return meioPagamentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Meio de pagamento não encontrado com o ID: " + id));
    }
}