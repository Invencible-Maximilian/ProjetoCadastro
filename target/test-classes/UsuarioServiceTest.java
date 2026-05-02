package br.com.cadastro.service;

import br.com.cadastro.dto.UsuarioDTO;
import br.com.cadastro.exception.CadastroException;
import br.com.cadastro.model.Usuario;
import br.com.cadastro.repository.UsuarioRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitários do UsuarioService.
 *
 * Conceitos-chave:
 *
 * @ExtendWith(MockitoExtension.class)
 *   → Integra JUnit 5 com Mockito para injeção automática de mocks
 *
 * @Mock
 *   → Cria um "dublê" do UsuarioRepository.
 *     O mock não acessa banco nenhum — nós programamos o comportamento dele.
 *
 * @InjectMocks
 *   → Cria o UsuarioService e injeta os @Mock automaticamente.
 *
 * Por que mockar o repositório?
 *   → Queremos testar APENAS a lógica do Service, isolado do banco.
 *     Testes rápidos, sem dependência de infraestrutura.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do UsuarioService")
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    // Dados de teste reutilizáveis
    private UsuarioDTO dtoValido;
    private Usuario usuarioSalvo;

    @BeforeEach
    void setUp() {
        // Dados válidos para usar nos testes
        dtoValido = new UsuarioDTO(
            "Maria Silva",
            "maria@email.com",
            "12345678901",
            LocalDate.of(1990, 5, 15),
            "(11) 91234-5678"
        );

        // Simula o que viria do banco após o save (com id gerado)
        usuarioSalvo = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "12345678901",
            LocalDate.of(1990, 5, 15),
            "(11) 91234-5678"
        );
    }

    // ── Testes de CADASTRO ────────────────────────────────────────────────────

    @Test
    @DisplayName("Deve cadastrar usuário com dados válidos")
    void deveCadastrarUsuarioValido() {
        // ARRANGE — configuramos o comportamento do mock
        // "quando chamar existePorEmail com qualquer string → retorna false"
        when(usuarioRepository.existePorEmail(anyString())).thenReturn(false);
        when(usuarioRepository.existePorCpf(anyString())).thenReturn(false);
        // "quando chamar salvar com qualquer Usuario → retorna usuarioSalvo"
        when(usuarioRepository.salvar(any(Usuario.class))).thenReturn(usuarioSalvo);

        // ACT — executamos o método que queremos testar
        UsuarioDTO resultado = usuarioService.cadastrar(dtoValido);

        // ASSERT — verificamos se o resultado é o esperado
        assertNotNull(resultado, "O resultado não deve ser null");
        assertEquals("Maria Silva", resultado.getNome());
        assertEquals("maria@email.com", resultado.getEmail());

        // Verifica se o repositório foi chamado exatamente 1 vez
        verify(usuarioRepository, times(1)).salvar(any(Usuario.class));
    }

    @Test
    @DisplayName("Deve lançar exceção quando e-mail já estiver cadastrado")
    void deveLancarExcecaoQuandoEmailJaCadastrado() {
        // ARRANGE
        // Simulamos que o e-mail já existe no banco
        when(usuarioRepository.existePorEmail("maria@email.com")).thenReturn(true);

        // ACT + ASSERT
        // assertThrows verifica que o método lança a exceção esperada
        CadastroException excecao = assertThrows(
            CadastroException.class,
            () -> usuarioService.cadastrar(dtoValido),
            "Deve lançar CadastroException para e-mail duplicado"
        );

        // Verifica a mensagem da exceção
        assertTrue(excecao.getMessage().contains("E-mail já cadastrado"));

        // Verifica que o repositório NUNCA salvou nada (pois a validação falhou)
        verify(usuarioRepository, never()).salvar(any());
    }

    @Test
    @DisplayName("Deve lançar exceção quando CPF já estiver cadastrado")
    void deveLancarExcecaoQuandoCpfJaCadastrado() {
        // ARRANGE
        when(usuarioRepository.existePorEmail(anyString())).thenReturn(false);
        when(usuarioRepository.existePorCpf("12345678901")).thenReturn(true);

        // ACT + ASSERT
        CadastroException excecao = assertThrows(
            CadastroException.class,
            () -> usuarioService.cadastrar(dtoValido)
        );

        assertTrue(excecao.getMessage().contains("CPF já cadastrado"));
        verify(usuarioRepository, never()).salvar(any());
    }

    // ── Testes de BUSCA ───────────────────────────────────────────────────────

    @Test
    @DisplayName("Deve retornar usuário quando ID existir")
    void deveBuscarUsuarioPorIdExistente() {
        // ARRANGE
        when(usuarioRepository.buscarPorId(1L)).thenReturn(Optional.of(usuarioSalvo));

        // ACT
        UsuarioDTO resultado = usuarioService.buscarPorId(1L);

        // ASSERT
        assertNotNull(resultado);
        assertEquals("Maria Silva", resultado.getNome());
        verify(usuarioRepository).buscarPorId(1L);
    }

    @Test
    @DisplayName("Deve lançar exceção quando ID não existir")
    void deveLancarExcecaoQuandoIdNaoExistir() {
        // ARRANGE
        when(usuarioRepository.buscarPorId(99L)).thenReturn(Optional.empty());

        // ACT + ASSERT
        assertThrows(
            CadastroException.class,
            () -> usuarioService.buscarPorId(99L),
            "Deve lançar CadastroException para ID inexistente"
        );
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não houver usuários")
    void deveRetornarListaVazia() {
        // ARRANGE
        when(usuarioRepository.listarTodos()).thenReturn(List.of());

        // ACT
        List<UsuarioDTO> resultado = usuarioService.listarTodos();

        // ASSERT
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty(), "Lista deve estar vazia");
    }

    @Test
    @DisplayName("Deve listar todos os usuários cadastrados")
    void deveListarTodosOsUsuarios() {
        // ARRANGE
        Usuario usuario2 = new Usuario("João", "joao@email.com",
            "98765432100", LocalDate.of(1985, 3, 20), "(21) 99999-0000");

        when(usuarioRepository.listarTodos()).thenReturn(List.of(usuarioSalvo, usuario2));

        // ACT
        List<UsuarioDTO> resultado = usuarioService.listarTodos();

        // ASSERT
        assertEquals(2, resultado.size(), "Deve retornar 2 usuários");
    }

    // ── Testes de DELEÇÃO ─────────────────────────────────────────────────────

    @Test
    @DisplayName("Deve deletar usuário existente sem lançar exceção")
    void deveDeletarUsuarioExistente() {
        // ARRANGE
        when(usuarioRepository.buscarPorId(1L)).thenReturn(Optional.of(usuarioSalvo));

        // ACT — não deve lançar nenhuma exceção
        assertDoesNotThrow(() -> usuarioService.deletar(1L));

        // ASSERT — verifica que o repositório foi chamado para deletar
        verify(usuarioRepository, times(1)).deletar(1L);
    }

    @Test
    @DisplayName("Deve lançar exceção ao deletar ID inexistente")
    void deveLancarExcecaoAoDeletarIdInexistente() {
        // ARRANGE
        when(usuarioRepository.buscarPorId(99L)).thenReturn(Optional.empty());

        // ACT + ASSERT
        assertThrows(
            CadastroException.class,
            () -> usuarioService.deletar(99L)
        );

        // Garante que deletar() nunca foi chamado no repositório
        verify(usuarioRepository, never()).deletar(anyLong());
    }
}
