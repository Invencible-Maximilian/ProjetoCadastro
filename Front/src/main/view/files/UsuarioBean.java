package br.com.cadastro.bean;

import br.com.cadastro.dto.UsuarioDTO;
import br.com.cadastro.service.UsuarioService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * ManagedBean JSF — ponte entre o XHTML (PrimeFaces) e o Service Java.
 *
 * @Named        → registra o bean como "usuarioBean" no EL (Expression Language)
 *                 #{usuarioBean.salvar} no XHTML chama o método salvar() aqui
 * @ViewScoped   → o bean vive enquanto o usuário estiver na mesma página
 * Serializable  → necessário para @ViewScoped funcionar corretamente
 */
@Named("usuarioBean")
@ViewScoped
public class UsuarioBean implements Serializable {

    @Inject
    private UsuarioService usuarioService;

    // Objeto que recebe os dados digitados no formulário
    private UsuarioDTO usuario;

    // Lista exibida na tabela
    private List<UsuarioDTO> usuarios;

    /**
     * @PostConstruct — executado automaticamente após o CDI criar o bean.
     * Inicializa o formulário vazio e carrega a lista da tabela.
     */
    @PostConstruct
    public void init() {
        usuario = new UsuarioDTO();
        carregarUsuarios();
    }

    // ── Ações dos botões ──────────────────────────────────────────────────────

    /**
     * Chamado pelo botão "Salvar" no XHTML.
     * Após salvar, limpa o formulário e recarrega a tabela.
     */
    public void salvar() {
        try {
            usuarioService.cadastrar(usuario);

            // Exibe mensagem de sucesso (aparece no p:growl da página)
            addMensagem(FacesMessage.SEVERITY_INFO,
                "Sucesso!", "Usuário " + usuario.getNome() + " cadastrado com sucesso.");

            limpar();
            carregarUsuarios();

        } catch (Exception e) {
            // Exibe mensagem de erro sem quebrar a aplicação
            addMensagem(FacesMessage.SEVERITY_ERROR, "Erro ao cadastrar", e.getMessage());
        }
    }

    /**
     * Chamado pelo botão "Limpar" — reseta o formulário.
     */
    public void limpar() {
        usuario = new UsuarioDTO();
    }

    /**
     * Chamado pelo botão de exclusão na tabela.
     *
     * @param id ID do usuário a ser removido
     */
    public void deletar(Long id) {
        try {
            usuarioService.deletar(id);
            addMensagem(FacesMessage.SEVERITY_INFO, "Sucesso!", "Usuário removido.");
            carregarUsuarios();
        } catch (Exception e) {
            addMensagem(FacesMessage.SEVERITY_ERROR, "Erro ao deletar", e.getMessage());
        }
    }

    // ── Métodos auxiliares ────────────────────────────────────────────────────

    private void carregarUsuarios() {
        usuarios = usuarioService.listarTodos();
    }

    private void addMensagem(FacesMessage.Severity severidade, String titulo, String detalhe) {
        FacesContext.getCurrentInstance()
            .addMessage(null, new FacesMessage(severidade, titulo, detalhe));
    }

    /**
     * Data máxima para o datePicker (não pode cadastrar nascimento futuro).
     */
    public LocalDate getDataMaxima() {
        return LocalDate.now().minusYears(1);
    }

    // ── Getters e Setters ─────────────────────────────────────────────────────

    public UsuarioDTO getUsuario() { return usuario; }
    public void setUsuario(UsuarioDTO usuario) { this.usuario = usuario; }

    public List<UsuarioDTO> getUsuarios() { return usuarios; }
}
