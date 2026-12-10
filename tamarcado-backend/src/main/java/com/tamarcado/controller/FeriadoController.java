package com.tamarcado.controller;

import com.tamarcado.errors.ApplicationException;
import com.tamarcado.service.FeriadoService;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiParam;
import io.javalin.openapi.OpenApiResponse;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class FeriadoController {

    private final FeriadoService feriadoService;

    public FeriadoController(FeriadoService feriadoService) {
        this.feriadoService = feriadoService;
    }

    // Métodos do Javalin para registrar a rota, ler parâmetros e enviar a resposta.
    public void registrarRotas(Javalin app) {
        app.get("/api/compromissos/feriados", contexto -> listar(contexto));
    }

    @OpenApi(
            summary = "Consulta feriados para uma data",
            operationId = "consultarFeriados",
            path = "/api/compromissos/feriados",
            methods = HttpMethod.GET,
            tags = {"Compromissos"},
            queryParams = {@OpenApiParam(name = "data", type = String.class, description = "Data no formato AAAA-MM-DD", required = true)},
            responses = {@OpenApiResponse(status = "200", content = {@OpenApiContent(from = String[].class)})}
    )
    private void listar(Context contexto) {
        String dataInformada = contexto.queryParam("data");
        if (dataInformada == null || dataInformada.isBlank()) {
            throw ApplicationException.badRequest(
                    "Informe o parâmetro 'data' no formato AAAA-MM-DD."
            );
        }

        try {
            LocalDate data = LocalDate.parse(dataInformada);
            contexto.json(feriadoService.buscarFeriadosNaData(data));
        } catch (DateTimeParseException erro) {
            throw ApplicationException.badRequest("Data inválida. Use o formato AAAA-MM-DD.");
        }
    }
}
