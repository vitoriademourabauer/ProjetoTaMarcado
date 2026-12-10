package com.tamarcado.errors;

import io.javalin.Javalin;
import io.javalin.http.HttpResponseException;
import io.javalin.validation.ValidationException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ApiExceptionHandler {

    private static final Logger LOGGER = Logger.getLogger(ApiExceptionHandler.class.getName());

    // Método do Javalin para associar tipos de erro às respostas HTTP.
    public void registrar(Javalin app) {
        app.exception(ApplicationException.class, (erro, contexto) -> {
            contexto.status(erro.getTipo().getCodigoHttp());
            contexto.json(new ApiErrorResponse(erro.getMessage()));
        });

        app.exception(HttpResponseException.class, (erro, contexto) -> {
            Integer codigoHttp = erro.getStatus();
            contexto.status(codigoHttp == null ? 500 : codigoHttp);
            contexto.json(new ApiErrorResponse(erro.getMessage()));
        });

        app.exception(ValidationException.class, (erro, contexto) -> {
            contexto.status(400);
            contexto.json(new ApiErrorResponse("Um dos parâmetros da requisição é inválido."));
        });

        app.exception(Exception.class, (erro, contexto) -> {
            LOGGER.log(Level.SEVERE, "Erro inesperado ao processar uma requisição.", erro);
            contexto.status(500);
            contexto.json(new ApiErrorResponse("Ocorreu um erro interno. Tente novamente."));
        });
    }
}
