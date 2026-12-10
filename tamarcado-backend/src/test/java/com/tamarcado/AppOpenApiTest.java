package com.tamarcado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tamarcado.controller.CategoriaController;
import com.tamarcado.controller.CompromissoController;
import com.tamarcado.controller.FeriadoController;
import com.tamarcado.controller.NotificacaoController;
import com.tamarcado.controller.UsuarioController;
import com.tamarcado.security.SessaoUsuario;
import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import okhttp3.Response;
import org.junit.jupiter.api.Test;

class AppOpenApiTest {

    @Test
    void openApiAndSwaggerUiAreAvailable() {
        SessaoUsuario sessaoUsuario = new SessaoUsuario();
        Javalin app = App.criarAplicacao(
                new UsuarioController(null, sessaoUsuario),
                new CompromissoController(null, sessaoUsuario),
                new NotificacaoController(null, sessaoUsuario),
                new CategoriaController(null),
                new FeriadoController(null)
        );

        JavalinTest.test(app, (server, client) -> {
            Response specResponse = client.get("/openapi");
            String spec = specResponse.body().string();
            assertEquals(200, specResponse.code());
            assertTrue(spec.contains("TáMarcado API"));
            assertTrue(spec.contains("loginUsuario"));

            Response swaggerResponse = client.get("/swagger");
            assertEquals(200, swaggerResponse.code());
            assertTrue(swaggerResponse.header("Content-Type").contains("text/html"));

        });
    }
}
