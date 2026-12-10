package com.tamarcado.controller;

import com.tamarcado.model.Categoria;
import com.tamarcado.service.CategoriaService;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiResponse;

public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // Métodos do Javalin para registrar a rota e enviar a resposta JSON.
    public void registrarRotas(Javalin app) {
        app.get("/api/categorias", contexto -> listar(contexto));
    }

    @OpenApi(
            summary = "Lista categorias de compromissos",
            operationId = "listarCategorias",
            path = "/api/categorias",
            methods = HttpMethod.GET,
            tags = {"Categorias"},
            responses = {@OpenApiResponse(status = "200", content = {@OpenApiContent(from = Categoria[].class)})}
    )
    private void listar(Context contexto) throws Exception {
        contexto.json(categoriaService.listarTodas());
    }
}
