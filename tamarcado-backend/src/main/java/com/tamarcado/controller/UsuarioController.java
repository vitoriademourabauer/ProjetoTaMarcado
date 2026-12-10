package com.tamarcado.controller;

import com.tamarcado.model.Usuario;
import com.tamarcado.errors.ApplicationException;
import com.tamarcado.security.SessaoUsuario;
import com.tamarcado.service.UsuarioService;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiRequestBody;
import io.javalin.openapi.OpenApiResponse;

public class UsuarioController {

    private final UsuarioService usuarioService;
    private final SessaoUsuario sessaoUsuario;

    public UsuarioController(UsuarioService usuarioService, SessaoUsuario sessaoUsuario) {
        this.usuarioService = usuarioService;
        this.sessaoUsuario = sessaoUsuario;
    }

    // Métodos do Javalin para conectar endereços HTTP às ações do controller.
    public void registrarRotas(Javalin app) {
        app.post("/api/usuarios/cadastro", contexto -> cadastrar(contexto));
        app.post("/api/usuarios/cadastro/google", contexto -> cadastrarComGoogle(contexto));
        app.post("/api/usuarios/login", contexto -> login(contexto));
        app.post("/api/usuarios/logout", contexto -> logout(contexto));
        app.get("/api/usuarios/sessao", contexto -> obterSessao(contexto));
    }

    // O Context do Javalin lê o pedido e monta a resposta HTTP.
    @OpenApi(
            summary = "Cadastra uma conta local",
            operationId = "cadastrarUsuario",
            path = "/api/usuarios/cadastro",
            methods = HttpMethod.POST,
            tags = {"Usuários"},
            requestBody = @OpenApiRequestBody(content = {@OpenApiContent(from = UsuarioCadastroSchema.class)}, required = true),
            responses = {@OpenApiResponse(status = "201", content = {@OpenApiContent(from = UsuarioPublicoSchema.class)})}
    )
    private void cadastrar(Context contexto) throws Exception {
        Usuario novoUsuario = contexto.bodyAsClass(Usuario.class);
        Usuario usuarioCadastrado = usuarioService.cadastrar(novoUsuario);
        contexto.status(201);
        contexto.json(usuarioCadastrado);
    }

    @OpenApi(
            summary = "Cadastra uma conta usando Google",
            operationId = "cadastrarUsuarioGoogle",
            path = "/api/usuarios/cadastro/google",
            methods = HttpMethod.POST,
            tags = {"Usuários"},
            requestBody = @OpenApiRequestBody(content = {@OpenApiContent(from = GoogleCadastroRequest.class)}, required = true),
            responses = {@OpenApiResponse(status = "201", content = {@OpenApiContent(from = UsuarioPublicoSchema.class)})}
    )
    private void cadastrarComGoogle(Context contexto) throws Exception {
        GoogleCadastroRequest pedido = contexto.bodyAsClass(GoogleCadastroRequest.class);
        if (pedido == null) {
            throw ApplicationException.badRequest("Dados do cadastro são obrigatórios.");
        }

        int antecedenciaMinutos = pedido.antecedenciaMinutos() == null
                || pedido.antecedenciaMinutos() <= 0
                ? 30
                : pedido.antecedenciaMinutos();

        Usuario usuarioCadastrado = usuarioService.cadastrarGoogle(
                pedido.idToken(),
                antecedenciaMinutos
        );
        contexto.status(201);
        contexto.json(usuarioCadastrado);
    }

    @OpenApi(
            summary = "Inicia sessão",
            operationId = "loginUsuario",
            path = "/api/usuarios/login",
            methods = HttpMethod.POST,
            tags = {"Usuários"},
            requestBody = @OpenApiRequestBody(content = {@OpenApiContent(from = LoginRequest.class)}, required = true),
            responses = {@OpenApiResponse(status = "200", content = {@OpenApiContent(from = UsuarioPublicoSchema.class)})}
    )
    private void login(Context contexto) throws Exception {
        LoginRequest pedido = contexto.bodyAsClass(LoginRequest.class);
        if (pedido == null) {
            throw ApplicationException.badRequest("Dados de login são obrigatórios.");
        }

        String tokenOuSub = pedido.idToken() != null && !pedido.idToken().isBlank()
                ? pedido.idToken()
                : pedido.googleSub();

        Usuario usuarioAutenticado = usuarioService.autenticar(
                pedido.email(),
                pedido.senha(),
                pedido.provedorLogin(),
                tokenOuSub
        );

        sessaoUsuario.iniciar(contexto, usuarioAutenticado.getId());
        contexto.json(usuarioAutenticado);
    }

    @OpenApi(
            summary = "Encerra a sessão",
            operationId = "logoutUsuario",
            path = "/api/usuarios/logout",
            methods = HttpMethod.POST,
            tags = {"Usuários"},
            responses = {@OpenApiResponse(status = "204")}
    )
    private void logout(Context contexto) {
        sessaoUsuario.encerrar(contexto);
        contexto.status(204);
    }

    @OpenApi(
            summary = "Retorna o usuário autenticado",
            operationId = "obterSessaoUsuario",
            path = "/api/usuarios/sessao",
            methods = HttpMethod.GET,
            tags = {"Usuários"},
            responses = {@OpenApiResponse(status = "200", content = {@OpenApiContent(from = UsuarioPublicoSchema.class)})}
    )
    private void obterSessao(Context contexto) throws Exception {
        Long usuarioId = sessaoUsuario.exigirUsuarioId(contexto);
        Usuario usuario = usuarioService.buscarPorId(usuarioId);
        if (usuario == null) {
            sessaoUsuario.encerrar(contexto);
            throw com.tamarcado.errors.ApplicationException.unauthorized(
                    "Sessão inválida. Entre novamente."
            );
        }
        contexto.json(usuario);
    }

    public record LoginRequest(
            String email,
            String senha,
            String provedorLogin,
            String idToken,
            String googleSub
    ) {
    }

    public record GoogleCadastroRequest(String idToken, Integer antecedenciaMinutos) {
    }

    public record UsuarioCadastroSchema(
            String nome,
            String email,
            String senha,
            Integer antecedenciaMinutos,
            String provedorLogin
    ) {
    }

    public record UsuarioPublicoSchema(
            Long id,
            String nome,
            String email,
            int antecedenciaMinutos,
            String provedorLogin
    ) {
    }
}
