package br.com.cadastro.repository;

import br.com.cadastro.model.Usuario;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

/**
 * Implementação concreta do UsuarioRepository usando JPA.
 *
 * @ApplicationScoped — CDI cria uma única instância para toda a aplicação
 * EntityManager      — interface JPA que "conversa" com o banco via Hibernate
 */
@ApplicationScoped
public class UsuarioRepositoryImpl implements UsuarioRepository {

    /**
     * @PersistenceContext injeta o EntityManager configurado no persistence.xml.
     * O Hibernate é o "provider" (implementação) do JPA que faz o trabalho real.
     */
    @PersistenceContext(unitName = "cadastroPU")
    private EntityManager em;

    // ── CRUD básico ───────────────────────────────────────────────────────────

    @Override
    @Transactional
    public Usuario salvar(Usuario usuario) {
        if (usuario.getId() == null) {
            // persist(): insere um novo registro no banco (INSERT)
            em.persist(usuario);
            return usuario;
        } else {
            // merge(): atualiza um registro existente (UPDATE)
            return em.merge(usuario);
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        // find(): busca pela chave primária — retorna null se não achar
        Usuario usuario = em.find(Usuario.class, id);
        return Optional.ofNullable(usuario);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        // JPQL: parecido com SQL, mas usa nomes de CLASSE e CAMPOS Java
        // (não nomes de tabela/coluna do banco)
        try {
            Usuario usuario = em.createQuery(
                "SELECT u FROM Usuario u WHERE u.email = :email", Usuario.class)
                .setParameter("email", email)
                .getSingleResult();
            return Optional.of(usuario);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Usuario> buscarPorCpf(String cpf) {
        try {
            Usuario usuario = em.createQuery(
                "SELECT u FROM Usuario u WHERE u.cpf = :cpf", Usuario.class)
                .setParameter("cpf", cpf)
                .getSingleResult();
            return Optional.of(usuario);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Usuario> listarTodos() {
        // getResultList(): retorna uma lista (pode ser vazia)
        return em.createQuery("SELECT u FROM Usuario u ORDER BY u.nome", Usuario.class)
                 .getResultList();
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        Usuario usuario = em.find(Usuario.class, id);
        if (usuario != null) {
            // remove(): gera DELETE no banco
            em.remove(usuario);
        }
    }

    @Override
    public boolean existePorEmail(String email) {
        Long count = em.createQuery(
            "SELECT COUNT(u) FROM Usuario u WHERE u.email = :email", Long.class)
            .setParameter("email", email)
            .getSingleResult();
        return count > 0;
    }

    @Override
    public boolean existePorCpf(String cpf) {
        Long count = em.createQuery(
            "SELECT COUNT(u) FROM Usuario u WHERE u.cpf = :cpf", Long.class)
            .setParameter("cpf", cpf)
            .getSingleResult();
        return count > 0;
    }
}
