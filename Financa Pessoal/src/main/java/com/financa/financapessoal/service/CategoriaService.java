package com.financa.financapessoal.service;

import com.financa.financapessoal.dto.CategoriaRequestDTO;
import com.financa.financapessoal.dto.CategoriaResponseDTO;
import com.financa.financapessoal.model.Categoria;
import com.financa.financapessoal.model.Tipo;
import com.financa.financapessoal.repository.CategoriaRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Camada de serviço responsável pelas regras de negócio e operações
 * referentes à entidade {@link Categoria}.
 */
@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    /**
     * Lista todas as categorias cadastradas no sistema.
     *
     * @return Lista de {@link CategoriaResponseDTO}.
     */
    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> listarTodas() {
        return categoriaRepository.findAll()
                .stream()
                .map(CategoriaResponseDTO::new)
                .toList();
    }

    /**
     * Lista as categorias filtradas pela natureza financeira ({@link Tipo#ENTRADA} ou {@link Tipo#SAIDA}).
     *
     * @param tipo Tipo da movimentação financeira.
     * @return Lista de {@link CategoriaResponseDTO} correspondentes ao tipo informado.
     */
    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> listarPorTipo(Tipo tipo) {
        return categoriaRepository.findByTipo(tipo)
                .stream()
                .map(CategoriaResponseDTO::new)
                .toList();
    }

    /**
     * Busca uma categoria específica pelo seu identificador.
     *
     * @param id Identificador único da categoria.
     * @return Objeto {@link CategoriaResponseDTO} correspondente.
     * @throws EntityNotFoundException Caso nenhuma categoria seja encontrada com o ID informado.
     */
    @Transactional(readOnly = true)
    public CategoriaResponseDTO buscarPorId(Long id) {
        Categoria categoria = buscarEntidadePorId(id);
        return new CategoriaResponseDTO(categoria);
    }

    /**
     * Cadastra uma nova categoria após validar que não existe outra com o mesmo nome.
     *
     * @param dto Dados de entrada validados da categoria.
     * @return Objeto {@link CategoriaResponseDTO} da categoria recém-criada.
     * @throws IllegalArgumentException Caso já exista uma categoria com o mesmo nome.
     */
    @Transactional
    public CategoriaResponseDTO criar(CategoriaRequestDTO dto) {
        String nomeNormalizado = dto.getNome().trim();

        if (categoriaRepository.existsByNomeIgnoreCase(nomeNormalizado)) {
            throw new IllegalArgumentException("Já existe uma categoria cadastrada com o nome: " + nomeNormalizado);
        }

        Categoria categoria = new Categoria();
        categoria.setNome(nomeNormalizado);
        categoria.setTipo(dto.getTipo());

        Categoria categoriaSalva = categoriaRepository.save(categoria);
        return new CategoriaResponseDTO(categoriaSalva);
    }

    /**
     * Atualiza os dados de uma categoria existente, garantindo que o novo nome
     * não entre em conflito com outra categoria já cadastrada.
     *
     * @param id  Identificador da categoria a ser atualizada.
     * @param dto Novos dados da categoria.
     * @return Objeto {@link CategoriaResponseDTO} atualizado.
     * @throws EntityNotFoundException  Caso a categoria não exista.
     * @throws IllegalArgumentException Caso o novo nome já esteja em uso por outra categoria.
     */
    @Transactional
    public CategoriaResponseDTO atualizar(Long id, CategoriaRequestDTO dto) {
        Categoria categoria = buscarEntidadePorId(id);
        String nomeNormalizado = dto.getNome().trim();

        boolean nomeAlterado = !categoria.getNome().equalsIgnoreCase(nomeNormalizado);
        if (nomeAlterado && categoriaRepository.existsByNomeIgnoreCase(nomeNormalizado)) {
            throw new IllegalArgumentException("Já existe outra categoria cadastrada com o nome: " + nomeNormalizado);
        }

        categoria.setNome(nomeNormalizado);
        categoria.setTipo(dto.getTipo());

        Categoria categoriaAtualizada = categoriaRepository.save(categoria);
        return new CategoriaResponseDTO(categoriaAtualizada);
    }

    /**
     * Remove uma categoria pelo seu identificador.
     *
     * @param id Identificador da categoria a ser excluída.
     * @throws EntityNotFoundException Caso a categoria não exista.
     */
    @Transactional
    public void excluir(Long id) {
        if (!categoriaRepository.existsById(id)) {
            throw new EntityNotFoundException("Categoria não encontrada com o ID: " + id);
        }
        categoriaRepository.deleteById(id);
    }

    /**
     * Método auxiliar interno para recuperar a entidade {@link Categoria} gerida pelo JPA,
     * útil tanto para operações internas quanto para associação em outros serviços (ex: transações).
     *
     * @param id Identificador único da categoria.
     * @return Entidade {@link Categoria}.
     * @throws EntityNotFoundException Caso a categoria não seja encontrada.
     */
    @Transactional(readOnly = true)
    public Categoria buscarEntidadePorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Categoria não encontrada com o ID: " + id));
    }
}