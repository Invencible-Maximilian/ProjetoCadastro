package br.com.cadastro.service;

import br.com.cadastro.dto.UsuarioDTO;
import br.com.cadastro.exception.CadastroException;
import br.com.cadastro.model.Usuario;
import br.com.cadastro.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service — camada de regras de negócio.
 *
 * Responsabilidades:
 * - Validar duplicidade (email/CPF únicos)
 * - Converter DTO → Entidade → DTO
 * - Coordenar chamadas ao repositório
 *
 * O Controller NÃO conhece o banco — só chama o Service.
 * O Repository NÃO conhece regras de negócio — só faz SQL.
 */
@ApplicationScoped
public class UsuarioService {

    // Injeção de dependência via CDI (@Inject)
    // O container injeta a implementação UsuarioRepositoryImpl automaticamente
    @Inject
    private UsuarioRepository usuarioRepository;

    // Construtor para testes (permite injetar mock manualmente)
    public UsuarioService() { }

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // ── Operações CRUD ────────────────────────────────────────────────────────

    /**
     * Cadastra um novo usuário.
     * Lança CadastroException se e-mail ou CPF já existirem.
     */
    public UsuarioDTO cadastrar(UsuarioDTO dto) {
        // Regra de negócio: e-mail deve ser único
        if (usuarioRepository.existePorEmail(dto.getEmail())) {
            throw new CadastroException("E-mail já cadastrado: " + dto.getEmail());
        }
        // Regra de negócio: CPF deve ser único
        if (usuarioRepository.existePorCpf(dto.getCpf())) {
            throw new CadastroException("CPF já cadastrado: " + dto.getCpf());
        }

        // Converte DTO → Entidade (a entidade tem os callbacks @PrePersist)
        Usuario usuario = toEntidade(dto);

        // Delega ao repositório para persistir no banco
        Usuario salvo = usuarioRepository.salvar(usuario);

        // Retorna DTO (nunca retornamos a entidade direto para o cliente)
        return toDTO(salvo);
    }

    /**
     * Busca usuário pelo ID.
     * Lança CadastroException (404) se não encontrar.
     */
    public UsuarioDTO buscarPorId(Long id) {
        return usuarioRepository.buscarPorId(id)
            .map(this::toDTO)
            .orElseThrow(() -> new CadastroException("Usuário não encontrado: id=" + id));
    }

    /**
     * Lista todos os usuários cadastrados.
     */
    public List<UsuarioDTO> listarTodos() {
        return usuarioRepository.listarTodos()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Atualiza dados de um usuário existente.
     */
    public UsuarioDTO atualizar(Long id, UsuarioDTO dto) {
        Usuario existente = usuarioRepository.buscarPorId(id)
            .orElseThrow(() -> new CadastroException("Usuário não encontrado: id=" + id));

        // Verifica se o novo e-mail pertence a OUTRO usuário
        usuarioRepository.buscarPorEmail(dto.getEmail()).ifPresent(u -> {
            if (!u.getId().equals(id)) {
                throw new CadastroException("E-mail já pertence a outro usuário");
            }
        });

        // Atualiza os campos
        existente.setNome(dto.getNome());
        existente.setEmail(dto.getEmail());
        existente.setCpf(dto.getCpf());
        existente.setDataNascimento(dto.getDataNascimento());
        existente.setTelefone(dto.getTelefone());

        Usuario atualizado = usuarioRepository.salvar(existente);
        return toDTO(atualizado);
    }

    /**
     * Remove um usuário pelo ID.
     */
    public void deletar(Long id) {
        if (usuarioRepository.buscarPorId(id).isEmpty()) {
            throw new CadastroException("Usuário não encontrado: id=" + id);
        }
        usuarioRepository.deletar(id);
    }

    // ── Métodos auxiliares de conversão (Mapper manual) ───────────────────────

    /**
     * DTO → Entidade JPA.
     * Note que NÃO copiamos "id" do DTO ao criar (evita override acidental).
     */
    private Usuario toEntidade(UsuarioDTO dto) {
        return new Usuario(
            dto.getNome(),
            dto.getEmail(),
            dto.getCpf(),
            dto.getDataNascimento(),
            dto.getTelefone()
        );
    }

    /**
     * Entidade JPA → DTO de resposta.
     * Aqui podemos incluir o id (o cliente precisa saber o id após criar).
     */
    private UsuarioDTO toDTO(Usuario u) {
        UsuarioDTO dto = new UsuarioDTO(
            u.getNome(),
            u.getEmail(),
            u.getCpf(),
            u.getDataNascimento(),
            u.getTelefone()
        );
        dto.setId(u.getId());
        return dto;
    }
}
