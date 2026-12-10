package com.tamarcado.controller;

import com.tamarcado.model.Compromisso;
import com.tamarcado.security.SessaoUsuario;
import com.tamarcado.service.CompromissoService;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiParam;
import io.javalin.openapi.OpenApiRequestBody;
import io.javalin.openapi.OpenApiResponse;

public class CompromissoController {

    private final CompromissoService compromissoService;
    private final SessaoUsuario sessaoUsuario;

    public CompromissoController(CompromissoService compromissoService, SessaoUsuario sessaoUsuario) {
        this.compromissoService = compromissoService;
        this.sessaoUsuario = sessaoUsuario;
    }

    // Métodos do Javalin para conectar endereços HTTP às ações do controller.
    public void registrarRotas(Javalin app) {
        app.get("/api/compromissos", contexto -> listar(contexto));
        app.post("/api/compromissos", contexto -> criar(contexto));
        app.put("/api/compromissos/{id}", contexto -> atualizar(contexto));
        app.post("/api/compromissos/{id}/cancelar", contexto -> cancelar(contexto));
        app.post("/api/compromissos/{id}/concluir", contexto -> concluir(contexto));
        app.delete("/api/compromissos/{id}", contexto -> excluir(contexto));
    }

    // O Context do Javalin lê o pedido e monta a resposta HTTP.
    @OpenApi(
            summary = "Lista compromissos do usuário autenticado",
            operationId = "listarCompromissos",
            path = "/api/compromissos",
            methods = HttpMethod.GET,
            tags = {"Compromissos"},
            responses = {@OpenApiResponse(status = "200", content = {@OpenApiContent(from = Compromisso[].class)})}
    )
    private void listar(Context contexto) throws Exception {
        Long usuarioId = sessaoUsuario.exigirUsuarioId(contexto);
        contexto.json(compromissoService.listarDoUsuario(usuarioId));
    }

    @OpenApi(
            summary = "Cria um compromisso",
            operationId = "criarCompromisso",
            path = "/api/compromissos",
            methods = HttpMethod.POST,
            tags = {"Compromissos"},
            requestBody = @OpenApiRequestBody(content = {@OpenApiContent(from = Compromisso.class)}, required = true),
            responses = {@OpenApiResponse(status = "201", content = {@OpenApiContent(from = Compromisso.class)})}
    )
    private void criar(Context contexto) throws Exception {
        Long usuarioId = sessaoUsuario.exigirUsuarioId(contexto);
        Compromisso pedido = contexto.bodyAsClass(Compromisso.class);
        Compromisso compromissoCriado = compromissoService.criar(usuarioId, pedido);
        contexto.status(201);
        contexto.json(compromissoCriado);
    }

    @OpenApi(
            summary = "Atualiza um compromisso",
            operationId = "atualizarCompromisso",
            path = "/api/compromissos/{id}",
            methods = HttpMethod.PUT,
            tags = {"Compromissos"},
            pathParams = {@OpenApiParam(name = "id", type = Long.class, description = "ID do compromisso", required = true)},
            requestBody = @OpenApiRequestBody(content = {@OpenApiContent(from = Compromisso.class)}, required = true),
            responses = {@OpenApiResponse(status = "200", content = {@OpenApiContent(from = Compromisso.class)})}
    )
    private void atualizar(Context contexto) throws Exception {
        Long usuarioId = sessaoUsuario.exigirUsuarioId(contexto);
        Long compromissoId = contexto.pathParamAsClass("id", Long.class).get();
        Compromisso pedido = contexto.bodyAsClass(Compromisso.class);
        contexto.json(compromissoService.atualizar(compromissoId, usuarioId, pedido));
    }

    @OpenApi(
            summary = "Cancela um compromisso",
            operationId = "cancelarCompromisso",
            path = "/api/compromissos/{id}/cancelar",
            methods = HttpMethod.POST,
            tags = {"Compromissos"},
            pathParams = {@OpenApiParam(name = "id", type = Long.class, description = "ID do compromisso", required = true)},
            responses = {@OpenApiResponse(status = "204")}
    )
    private void cancelar(Context contexto) throws Exception {
        Long usuarioId = sessaoUsuario.exigirUsuarioId(contexto);
        Long compromissoId = contexto.pathParamAsClass("id", Long.class).get();
        compromissoService.cancelar(compromissoId, usuarioId);
        contexto.status(204);
    }

    @OpenApi(
            summary = "Marca um compromisso como concluído",
            operationId = "concluirCompromisso",
            path = "/api/compromissos/{id}/concluir",
            methods = HttpMethod.POST,
            tags = {"Compromissos"},
            pathParams = {@OpenApiParam(name = "id", type = Long.class, description = "ID do compromisso", required = true)},
            responses = {@OpenApiResponse(status = "204")}
    )
    private void concluir(Context contexto) throws Exception {
        Long usuarioId = sessaoUsuario.exigirUsuarioId(contexto);
        Long compromissoId = contexto.pathParamAsClass("id", Long.class).get();
        compromissoService.concluir(compromissoId, usuarioId);
        contexto.status(204);
    }

    @OpenApi(
            summary = "Exclui um compromisso",
            operationId = "excluirCompromisso",
            path = "/api/compromissos/{id}",
            methods = HttpMethod.DELETE,
            tags = {"Compromissos"},
            pathParams = {@OpenApiParam(name = "id", type = Long.class, description = "ID do compromisso", required = true)},
            responses = {@OpenApiResponse(status = "204")}
    )
    private void excluir(Context contexto) throws Exception {
        Long usuarioId = sessaoUsuario.exigirUsuarioId(contexto);
        Long compromissoId = contexto.pathParamAsClass("id", Long.class).get();
        compromissoService.excluir(compromissoId, usuarioId);
        contexto.status(204);
    }
}
