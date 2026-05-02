package br.com.cadastro.controller;

import br.com.cadastro.dto.UsuarioDTO;
import br.com.cadastro.exception.CadastroException;
import br.com.cadastro.service.UsuarioService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.net.URI;
import java.util.List;

/**
 * Controller REST — ponto de entrada HTTP da API.
 *
 * @Path("/usuarios")     → mapeia a URL base
 * @Consumes(JSON)        → espera receber JSON no body
 * @Produces(JSON)        → responde sempre com JSON
 *
 * Endpoints disponíveis:
 *   POST   /api/usuarios          → cadastrar
 *   GET    /api/usuarios          → listar todos
 *   GET    /api/usuarios/{id}     → buscar por id
 *   PUT    /api/usuarios/{id}     → atualizar
 *   DELETE /api/usuarios/{id}     → deletar
 */
@Path("/usuarios")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class UsuarioController {

    @Inject
    private UsuarioService usuarioService;

    // ── POST /api/usuarios ────────────────────────────────────────────────────

    /**
     * Cria um novo usuário.
     * Retorna 201 Created com o header Location apontando para o novo recurso.
     *
     * @Valid dispara as validações do Bean Validation no DTO antes de entrar no método.
     */
    @POST
    public Response cadastrar(@Valid UsuarioDTO dto, @Context UriInfo uriInfo) {
        try {
            UsuarioDTO criado = usuarioService.cadastrar(dto);

            // Boa prática REST: Location header aponta para o recurso criado
            URI location = uriInfo.getAbsolutePathBuilder()
                                  .path(String.valueOf(criado.getId()))
                                  .build();

            return Response.created(location).entity(criado).build();

        } catch (CadastroException e) {
            return Response.status(e.getStatusCode())
                           .entity(new ErroDTO(e.getMessage()))
                           .build();
        }
    }

    // ── GET /api/usuarios ─────────────────────────────────────────────────────

    @GET
    public Response listarTodos() {
        List<UsuarioDTO> usuarios = usuarioService.listarTodos();
        return Response.ok(usuarios).build();
    }

    // ── GET /api/usuarios/{id} ────────────────────────────────────────────────

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        try {
            UsuarioDTO dto = usuarioService.buscarPorId(id);
            return Response.ok(dto).build();
        } catch (CadastroException e) {
            return Response.status(Response.Status.NOT_FOUND)
                           .entity(new ErroDTO(e.getMessage()))
                           .build();
        }
    }

    // ── PUT /api/usuarios/{id} ────────────────────────────────────────────────

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid UsuarioDTO dto) {
        try {
            UsuarioDTO atualizado = usuarioService.atualizar(id, dto);
            return Response.ok(atualizado).build();
        } catch (CadastroException e) {
            return Response.status(e.getStatusCode())
                           .entity(new ErroDTO(e.getMessage()))
                           .build();
        }
    }

    // ── DELETE /api/usuarios/{id} ─────────────────────────────────────────────

    @DELETE
    @Path("/{id}")
    public Response deletar(@PathParam("id") Long id) {
        try {
            usuarioService.deletar(id);
            return Response.noContent().build(); // 204 No Content
        } catch (CadastroException e) {
            return Response.status(Response.Status.NOT_FOUND)
                           .entity(new ErroDTO(e.getMessage()))
                           .build();
        }
    }

    // ── DTO auxiliar de erro ──────────────────────────────────────────────────

    /**
     * Classe interna simples para serializar erros em JSON:
     * { "erro": "mensagem aqui" }
     */
    public static class ErroDTO {
        private String erro;
        public ErroDTO(String erro) { this.erro = erro; }
        public String getErro() { return erro; }
    }
}
