package com.tamarcado.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tamarcado.daos.CompromissoDAO;
import com.tamarcado.daos.UsuarioDAO;
import com.tamarcado.daos.JDBCCompromissoDAO;
import com.tamarcado.daos.JDBCUsuarioDAO;
import com.tamarcado.errors.ApiExceptionHandler;
import com.tamarcado.config.JsonConfiguration;
import com.tamarcado.database.ConexaoBanco;
import com.tamarcado.model.Compromisso;
import com.tamarcado.repositories.CategoriaRepository;
import com.tamarcado.repositories.CompromissoRepository;
import com.tamarcado.repositories.UsuarioRepository;
import com.tamarcado.security.SessaoUsuario;
import com.tamarcado.service.CompromissoService;
import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import okhttp3.Response;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CompromissoHttpTest {

    @Test
    void rotaProtegidaSemSessaoRetornaErroJson401() {
        ConexaoBanco conexaoBanco = new ConexaoBanco();
        CompromissoService compromissoService = new CompromissoService(
                new CompromissoRepository(new JDBCCompromissoDAO(conexaoBanco)),
                new UsuarioRepository(new JDBCUsuarioDAO(conexaoBanco)),
                new CategoriaRepository(null)
        );
        // Javalin.create monta um servidor de teste e JavalinTest o executa sem iniciar a aplicação real.
        Javalin app = Javalin.create(config -> config.jsonMapper(JsonConfiguration.criarMapper()));
        new ApiExceptionHandler().registrar(app);
        new CompromissoController(compromissoService, new SessaoUsuario()).registrarRotas(app);

        JavalinTest.test(app, (server, client) -> {
            Response resposta = client.get("/api/compromissos");

            assertEquals(401, resposta.code());
            assertTrue(resposta.body().string().contains("Sessão ausente ou expirada"));
        });
    }

    @Test
    void jsonAceitaEDevolveDatasNoFormatoUsadoPeloFrontend() {
        // Métodos do Javalin usados para montar a rota e responder ao pedido de teste.
        Javalin app = Javalin.create(config -> config.jsonMapper(JsonConfiguration.criarMapper()));
        app.post("/api/teste-compromisso", contexto ->
                contexto.json(contexto.bodyAsClass(Compromisso.class))
        );

        JavalinTest.test(app, (server, client) -> {
            Response resposta = client.post("/api/teste-compromisso", Map.of(
                    "dataHoraInicio", "2026-12-03T10:00:00",
                    "dataHoraFim", "2026-12-03T11:00:00"
            ));

            assertEquals(200, resposta.code());
            assertTrue(resposta.body().string().contains("2026-12-03T10:00:00"));
        });
    }
}
