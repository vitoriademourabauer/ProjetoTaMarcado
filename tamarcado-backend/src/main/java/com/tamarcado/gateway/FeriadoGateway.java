package com.tamarcado.gateway;

import com.tamarcado.errors.ApplicationException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FeriadoGateway {

    private static final Logger LOGGER = Logger.getLogger(FeriadoGateway.class.getName());
    private final HttpClient clienteHttp;

    public FeriadoGateway() {
        this(HttpClient.newHttpClient());
    }

    FeriadoGateway(HttpClient clienteHttp) {
        this.clienteHttp = clienteHttp;
    }

    public List<String> consultarFeriadosNaData(LocalDate data) {
        List<String> feriadosNaData = new ArrayList<>();
        if (data == null) {
            return feriadosNaData;
        }

        String url = "https://brasilapi.com.br/api/feriados/v1/" + data.getYear();
        try {
            HttpRequest requisicao = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> resposta = clienteHttp.send(requisicao, HttpResponse.BodyHandlers.ofString());
            if (resposta.statusCode() < 200 || resposta.statusCode() >= 300) {
                LOGGER.warning("A BrasilAPI respondeu com HTTP " + resposta.statusCode() + ".");
                throw ApplicationException.internalServerError(
                        "Não foi possível consultar os feriados no momento."
                );
            }

            Pattern padraoFeriado = Pattern.compile(
                    "\\{[^{}]*\"date\"\\s*:\\s*\"(\\d{4}-\\d{2}-\\d{2})\""
                    + "[^{}]*\"name\"\\s*:\\s*\"([^\"]+)\"[^{}]*\\}"
            );
            Matcher matcher = padraoFeriado.matcher(resposta.body());
            String dataAlvo = data.toString();

            while (matcher.find()) {
                String dataFeriado = matcher.group(1);
                String nomeFeriado = matcher.group(2);
                if (dataAlvo.equals(dataFeriado)) {
                    feriadosNaData.add(nomeFeriado);
                }
            }
        } catch (java.io.IOException erro) {
            LOGGER.log(Level.WARNING, "Falha ao consultar feriados na BrasilAPI.", erro);
            throw ApplicationException.internalServerError(
                    "Não foi possível consultar os feriados no momento."
            );
        } catch (InterruptedException erro) {
            Thread.currentThread().interrupt();
            LOGGER.log(Level.WARNING, "A consulta de feriados foi interrompida.", erro);
            throw ApplicationException.internalServerError(
                    "Não foi possível consultar os feriados no momento."
            );
        }
        return feriadosNaData;
    }
}