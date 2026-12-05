package com.financa.financapessoal.service;

import com.financa.financapessoal.dto.TagRequestDTO;
import com.financa.financapessoal.dto.TagResponseDTO;
import com.financa.financapessoal.model.Tag;
import com.financa.financapessoal.model.Usuario;
import com.financa.financapessoal.repository.TagRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Camada de serviço responsável pelas regras de negócio e pelo isolamento
 * por usuário nas operações referentes à entidade {@link Tag}.
 */
@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepository;
    private final UsuarioService usuarioService;

    /**
     * Lista todas as tags pertencentes ao usuário autenticado, ordenadas
     * alfabeticamente pelo nome.
     *
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @return Lista de {@link TagResponseDTO} do usuário.
     */
    @Transactional(readOnly = true)
    public List<TagResponseDTO> listarPorUsuario(Long usuarioId) {
        return tagRepository.findByUsuarioIdOrderByNomeAsc(usuarioId)
                .stream()
                .map(TagResponseDTO::new)
                .toList();
    }

    /**
     * Busca uma tag específica pelo seu identificador, validando se ela pertence
     * ao usuário autenticado.
     *
     * @param id        Identificador único da tag.
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @return Objeto {@link TagResponseDTO} correspondente.
     * @throws EntityNotFoundException Caso a tag não exista ou pertença a outro usuário.
     */
    @Transactional(readOnly = true)
    public TagResponseDTO buscarPorIdEUsuario(Long id, Long usuarioId) {
        Tag tag = buscarEntidadePorIdEUsuario(id, usuarioId);
        return new TagResponseDTO(tag);
    }

    /**
     * Cadastra uma nova tag vinculada ao usuário autenticado após verificar
     * que ele ainda não possui outra tag com o mesmo nome.
     *
     * @param dto       Dados de entrada validados da tag.
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @return Objeto {@link TagResponseDTO} da tag recém-criada.
     * @throws EntityNotFoundException  Caso o usuário não seja encontrado.
     * @throws IllegalArgumentException Caso o usuário já possua uma tag com o mesmo nome.
     */
    @Transactional
    public TagResponseDTO criar(TagRequestDTO dto, Long usuarioId) {
        String nomeNormalizado = dto.getNome().trim();

        if (tagRepository.existsByNomeIgnoreCaseAndUsuarioId(nomeNormalizado, usuarioId)) {
            throw new IllegalArgumentException("Você já possui uma tag cadastrada com o nome: " + nomeNormalizado);
        }

        Usuario usuario = usuarioService.buscarEntidadePorId(usuarioId);

        Tag tag = new Tag();
        tag.setNome(nomeNormalizado);
        tag.setUsuario(usuario);

        Tag tagSalva = tagRepository.save(tag);
        return new TagResponseDTO(tagSalva);
    }

    /**
     * Atualiza o nome de uma tag existente pertencente ao usuário autenticado,
     * evitando duplicidade entre as tags da mesma conta.
     *
     * @param id        Identificador da tag a ser atualizada.
     * @param dto       Novos dados da tag.
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @return Objeto {@link TagResponseDTO} atualizado.
     * @throws EntityNotFoundException  Caso a tag não exista ou pertença a outro usuário.
     * @throws IllegalArgumentException Caso o usuário já possua outra tag com o mesmo nome.
     */
    @Transactional
    public TagResponseDTO atualizar(Long id, TagRequestDTO dto, Long usuarioId) {
        Tag tag = buscarEntidadePorIdEUsuario(id, usuarioId);
        String nomeNormalizado = dto.getNome().trim();

        boolean nomeAlterado = !tag.getNome().equalsIgnoreCase(nomeNormalizado);
        if (nomeAlterado && tagRepository.existsByNomeIgnoreCaseAndUsuarioId(nomeNormalizado, usuarioId)) {
            throw new IllegalArgumentException("Você já possui outra tag cadastrada com o nome: " + nomeNormalizado);
        }

        tag.setNome(nomeNormalizado);

        Tag tagAtualizada = tagRepository.save(tag);
        return new TagResponseDTO(tagAtualizada);
    }

    /**
     * Remove uma tag pertencente ao usuário autenticado.
     *
     * @param id        Identificador da tag a ser excluída.
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @throws EntityNotFoundException Caso a tag não exista ou pertença a outro usuário.
     */
    @Transactional
    public void excluir(Long id, Long usuarioId) {
        Tag tag = buscarEntidadePorIdEUsuario(id, usuarioId);
        tagRepository.delete(tag);
    }

    /**
     * Método auxiliar interno para recuperar uma entidade {@link Tag} garantindo
     * que ela pertence ao usuário informado.
     *
     * @param id        Identificador único da tag.
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @return Entidade {@link Tag} gerida pelo JPA.
     * @throws EntityNotFoundException Caso a tag não exista ou pertença a outro usuário.
     */
    @Transactional(readOnly = true)
    public Tag buscarEntidadePorIdEUsuario(Long id, Long usuarioId) {
        return tagRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new EntityNotFoundException("Tag não encontrada com o ID: " + id));
    }

    /**
     * Método auxiliar interno para recuperar um conjunto de entidades {@link Tag}
     * a partir dos seus identificadores, validando que todas pertencem ao usuário
     * autenticado antes de associá-las a uma transação.
     *
     * @param tagIds    Conjunto de identificadores das tags selecionadas.
     * @param usuarioId Identificador único do {@link Usuario} proprietário.
     * @return Conjunto de entidades {@link Tag} pertencentes ao usuário.
     * @throws EntityNotFoundException Caso alguma das tags não exista ou pertença a outro usuário.
     */
    @Transactional(readOnly = true)
    public Set<Tag> buscarEntidadesPorIdsEUsuario(Set<Long> tagIds, Long usuarioId) {
        if (tagIds == null || tagIds.isEmpty()) {
            return new HashSet<>();
        }

        return tagIds.stream()
                .map(tagId -> buscarEntidadePorIdEUsuario(tagId, usuarioId))
                .collect(Collectors.toSet());
    }
}