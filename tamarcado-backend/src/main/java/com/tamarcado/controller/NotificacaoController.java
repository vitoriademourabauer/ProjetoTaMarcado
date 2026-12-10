package com.tamarcado.controller;

import com.tamarcado.model.NotificacaoLembrete;
import com.tamarcado.security.SessaoUsuario;
import com.tamarcado.service.NotificacaoService;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiParam;
import io.javalin.openapi.OpenApiResponse;

public class NotificacaoController {

    private final NotificacaoService notificacaoService;
    private final SessaoUsuario sessaoUsuario;

    public NotificacaoController(NotificacaoService notificacaoService, SessaoUsuario sessaoUsuario) {
        this.notificacaoService = notificacaoService;
        this.sessaoUsuario = sessaoUsuario;
    }

    // Métodos do Javalin para conectar endereços HTTP às ações do controller.
    public void registrarRotas(Javalin app) {
        app.get("/api/notificacoes", contexto -> listar(contexto));
        app.patch("/api/notificacoes/{id}/lida", contexto -> marcarComoLida(contexto));
        app.delete("/api/notificacoes/{id}", contexto -> remover(contexto));
    }

    // O Context do Javalin lê o pedido e monta a resposta HTTP.
    @OpenApi(
            summary = "Lista notificações do usuário autenticado",
            operationId = "listarNotificacoes",
            path = "/api/notificacoes",
            methods = HttpMethod.GET,
            tags = {"Notificações"},
            responses = {@OpenApiResponse(status = "200", content = {@OpenApiContent(from = NotificacaoLembrete[].class)})}
    )
    private void listar(Context contexto) throws Exception {
        Long usuarioId = sessaoUsuario.exigirUsuarioId(contexto);
        contexto.json(notificacaoService.listarDoUsuario(usuarioId));
    }

    @OpenApi(
            summary = "Marca uma notificação como lida",
            operationId = "marcarNotificacaoComoLida",
            path = "/api/notificacoes/{id}/lida",
            methods = HttpMethod.PATCH,
            tags = {"Notificações"},
            pathParams = {@OpenApiParam(name = "id", type = Long.class, description = "ID da notificação", required = true)},
            responses = {@OpenApiResponse(status = "204")}
    )
    private void marcarComoLida(Context contexto) throws Exception {
        Long usuarioId = sessaoUsuario.exigirUsuarioId(contexto);
        Long notificacaoId = contexto.pathParamAsClass("id", Long.class).get();
        notificacaoService.marcarComoLida(notificacaoId, usuarioId);
        contexto.status(204);
    }

    @OpenApi(
            summary = "Remove uma notificação",
            operationId = "removerNotificacao",
            path = "/api/notificacoes/{id}",
            methods = HttpMethod.DELETE,
            tags = {"Notificações"},
            pathParams = {@OpenApiParam(name = "id", type = Long.class, description = "ID da notificação", required = true)},
            responses = {@OpenApiResponse(status = "204")}
    )
    private void remover(Context contexto) throws Exception {
        Long usuarioId = sessaoUsuario.exigirUsuarioId(contexto);
        Long notificacaoId = contexto.pathParamAsClass("id", Long.class).get();
        notificacaoService.remover(notificacaoId, usuarioId);
        contexto.status(204);
    }
}
