package com.financa.financapessoal.service;

import com.financa.financapessoal.dto.CadastroPublicoRequestDTO;
import com.financa.financapessoal.dto.UsuarioRequestDTO;
import com.financa.financapessoal.dto.UsuarioResponseDTO;
import com.financa.financapessoal.model.Perfil;
import com.financa.financapessoal.model.Usuario;
import com.financa.financapessoal.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Camada de serviço responsável pelas regras de negócio, gestão cadastral
 * e suporte à autenticação e controle de acesso da entidade {@link Usuario}.
 */
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Lista todos os usuários cadastrados na plataforma.
     *
     * @return Lista de {@link UsuarioResponseDTO}.
     */
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findAll()
                .stream()
                .map(UsuarioResponseDTO::new)
                .toList();
    }

    /**
     * Busca um usuário específico pelo seu identificador único.
     *
     * @param id Identificador único do usuário.
     * @return Objeto {@link UsuarioResponseDTO} correspondente.
     * @throws EntityNotFoundException Caso nenhum usuário seja encontrado com o ID informado.
     */
    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorId(Long id) {
        Usuario usuario = buscarEntidadePorId(id);
        return new UsuarioResponseDTO(usuario);
    }

    /**
     * Busca um usuário cadastrado a partir do seu endereço de e-mail.
     *
     * @param email Endereço de e-mail do usuário.
     * @return Objeto {@link UsuarioResponseDTO} correspondente.
     * @throws EntityNotFoundException Caso nenhum usuário seja encontrado com o e-mail informado.
     */
    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorEmail(String email) {
        Usuario usuario = buscarEntidadePorEmail(email);
        return new UsuarioResponseDTO(usuario);
    }

    /**
     * Cadastra um novo usuário após validar a unicidade do e-mail e atribuir
     * o perfil padrão de acesso.
     *
     * @param dto Dados de entrada validados do usuário.
     * @return Objeto {@link UsuarioResponseDTO} do usuário recém-criado.
     * @throws IllegalArgumentException Caso já exista um usuário cadastrado com o e-mail informado.
     */
    @Transactional
    public UsuarioResponseDTO criar(UsuarioRequestDTO dto) {
        String nomeNormalizado = dto.getNome().trim();
        String emailNormalizado = dto.getEmail().trim().toLowerCase();

        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new IllegalArgumentException("Já existe um usuário cadastrado com o e-mail: " + emailNormalizado);
        }

        Usuario usuario = new Usuario();
        usuario.setNome(nomeNormalizado);
        usuario.setEmail(emailNormalizado);
        usuario.setPerfil(Perfil.CLIENTE);

        Usuario usuarioSalvo = usuarioRepository.save(usuario);
        return new UsuarioResponseDTO(usuarioSalvo);
    }

    /**
     * Realiza o auto-cadastro de um novo usuário local com senha criptografada via BCrypt
     * e dados complementares de perfil e endereço.
     *
     * @param dto Dados cadastrais enviados pelo formulário público.
     * @return Objeto {@link UsuarioResponseDTO} do usuário recém-criado.
     * @throws IllegalArgumentException Caso já exista uma conta com o e-mail ou CPF informado.
     */
    @Transactional
    public UsuarioResponseDTO registrarLocal(CadastroPublicoRequestDTO dto) {
        String nomeNormalizado = dto.getNome().trim();
        String emailNormalizado = dto.getEmail().trim().toLowerCase();
        String cpfNormalizado = dto.getCpf().trim();

        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new IllegalArgumentException("Já existe uma conta cadastrada com o e-mail: " + emailNormalizado);
        }

        if (usuarioRepository.existsByCpf(cpfNormalizado)) {
            throw new IllegalArgumentException("Já existe uma conta cadastrada com o CPF: " + cpfNormalizado);
        }

        Usuario usuario = new Usuario();
        usuario.setNome(nomeNormalizado);
        usuario.setEmail(emailNormalizado);
        usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        usuario.setPerfil(Perfil.CLIENTE);
        usuario.setCpf(cpfNormalizado);
        usuario.setTelefone(dto.getTelefone().trim());
        usuario.setDataNascimento(dto.getDataNascimento());
        usuario.setCep(dto.getCep() != null && !dto.getCep().isBlank() ? dto.getCep().trim() : null);
        usuario.setEndereco(dto.getEndereco().trim());
        usuario.setCidade(dto.getCidade().trim());
        usuario.setEstado(dto.getEstado().trim().toUpperCase());

        Usuario usuarioSalvo = usuarioRepository.save(usuario);
        return new UsuarioResponseDTO(usuarioSalvo);
    }

    /**
     * Recupera um usuário existente pelo e-mail autenticado via OAuth2 (Google) ou
     * realiza seu primeiro cadastro automaticamente caso ainda não exista na base.
     *
     * @param nome  Nome obtido do provedor de autenticação.
     * @param email E-mail verificado obtido do provedor de autenticação.
     * @return Entidade {@link Usuario} persistida e gerida pelo JPA.
     */
    @Transactional
    public Usuario obterOuCadastrarPorOAuth2(String nome, String email) {
        String emailNormalizado = email.trim().toLowerCase();

        return usuarioRepository.findByEmail(emailNormalizado)
                .orElseGet(() -> {
                    Usuario novoUsuario = new Usuario();
                    novoUsuario.setNome(nome != null && !nome.isBlank() ? nome.trim() : emailNormalizado);
                    novoUsuario.setEmail(emailNormalizado);
                    novoUsuario.setPerfil(Perfil.CLIENTE);
                    return usuarioRepository.save(novoUsuario);
                });
    }

    /**
     * Atualiza os dados cadastrais (nome e e-mail) de um usuário existente,
     * garantindo que o novo e-mail não esteja em uso por outra conta.
     *
     * @param id  Identificador do usuário a ser atualizado.
     * @param dto Novos dados cadastrais do usuário.
     * @return Objeto {@link UsuarioResponseDTO} atualizado.
     * @throws EntityNotFoundException  Caso o usuário não exista.
     * @throws IllegalArgumentException Caso o novo e-mail já pertença a outro usuário.
     */
    @Transactional
    public UsuarioResponseDTO atualizar(Long id, UsuarioRequestDTO dto) {
        Usuario usuario = buscarEntidadePorId(id);
        String nomeNormalizado = dto.getNome().trim();
        String emailNormalizado = dto.getEmail().trim().toLowerCase();

        boolean emailAlterado = !usuario.getEmail().equalsIgnoreCase(emailNormalizado);
        if (emailAlterado && usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new IllegalArgumentException("Já existe outro usuário cadastrado com o e-mail: " + emailNormalizado);
        }

        usuario.setNome(nomeNormalizado);
        usuario.setEmail(emailNormalizado);

        Usuario usuarioAtualizado = usuarioRepository.save(usuario);
        return new UsuarioResponseDTO(usuarioAtualizado);
    }

    /**
     * Atualiza o perfil de permissão de um usuário existente (operação restrita a administradores).
     *
     * @param id         Identificador do usuário.
     * @param novoPerfil Novo {@link Perfil} a ser atribuído.
     * @return Objeto {@link UsuarioResponseDTO} atualizado.
     * @throws EntityNotFoundException Caso o usuário não exista.
     */
    @Transactional
    public UsuarioResponseDTO alterarPerfil(Long id, Perfil novoPerfil) {
        Usuario usuario = buscarEntidadePorId(id);
        usuario.setPerfil(novoPerfil);

        Usuario usuarioAtualizado = usuarioRepository.save(usuario);
        return new UsuarioResponseDTO(usuarioAtualizado);
    }

    /**
     * Remove um usuário pelo seu identificador.
     *
     * @param id Identificador do usuário a ser excluído.
     * @throws EntityNotFoundException Caso o usuário não exista.
     */
    @Transactional
    public void excluir(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new EntityNotFoundException("Usuário não encontrado com o ID: " + id);
        }
        usuarioRepository.deleteById(id);
    }

    /**
     * Método auxiliar interno para recuperar a entidade {@link Usuario} pelo ID,
     * utilizado nos serviços de tags e transações para vincular o proprietário dos dados.
     *
     * @param id Identificador único do usuário.
     * @return Entidade {@link Usuario}.
     * @throws EntityNotFoundException Caso o usuário não seja encontrado.
     */
    @Transactional(readOnly = true)
    public Usuario buscarEntidadePorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado com o ID: " + id));
    }

    /**
     * Método auxiliar interno para recuperar a entidade {@link Usuario} pelo e-mail
     * do utilizador autenticado na sessão atual.
     *
     * @param email Endereço de e-mail do usuário autenticado.
     * @return Entidade {@link Usuario}.
     * @throws EntityNotFoundException Caso o usuário não seja encontrado.
     */
    @Transactional(readOnly = true)
    public Usuario buscarEntidadePorEmail(String email) {
        return usuarioRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado com o e-mail: " + email));
    }
}