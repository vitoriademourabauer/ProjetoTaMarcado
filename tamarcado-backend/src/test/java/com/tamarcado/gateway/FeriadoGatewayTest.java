package com.tamarcado.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tamarcado.config.JsonConfiguration;
import com.tamarcado.controller.FeriadoController;
import com.tamarcado.errors.ApiExceptionHandler;
import com.tamarcado.service.FeriadoService;
import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import okhttp3.Response;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ProxySelector;
import java.net.ServerSocket;
import java.net.http.HttpClient;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class FeriadoGatewayTest {

    @Test
    void indisponibilidadeDaBrasilApiRetornaErroHttp500() throws Exception {
        int portaProxy;
        try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            portaProxy = socket.getLocalPort();
        }

        HttpClient clienteHttp = HttpClient.newBuilder()
                .proxy(ProxySelector.of(new InetSocketAddress(InetAddress.getLoopbackAddress(), portaProxy)))
                .connectTimeout(Duration.ofSeconds(1))
                .build();
        FeriadoGateway gateway = new FeriadoGateway(clienteHttp);
        Javalin app = Javalin.create(config ->
                config.jsonMapper(JsonConfiguration.criarMapper())
        );
        new ApiExceptionHandler().registrar(app);
        new FeriadoController(new FeriadoService(gateway)).registrarRotas(app);

        JavalinTest.test(app, (server, client) -> {
            Response resposta = client.get("/api/compromissos/feriados?data=2026-01-01");

            assertEquals(500, resposta.code());
            assertTrue(resposta.body().string().contains(
                    "Não foi possível consultar os feriados no momento."
            ));
        });
    }
}
