package com.tamarcado;

import com.tamarcado.controller.*;
import com.tamarcado.config.JsonConfiguration;
import com.tamarcado.daos.*;
import com.tamarcado.database.ConexaoBanco;
import com.tamarcado.errors.ApiExceptionHandler;
import com.tamarcado.gateway.*;
import com.tamarcado.repositories.*;
import com.tamarcado.security.*;
import com.tamarcado.service.*;
import io.javalin.Javalin;
import io.javalin.openapi.plugin.OpenApiPlugin;
import io.javalin.openapi.plugin.swagger.SwaggerPlugin;

public class App {

    private static final String ORIGEM_FRONTEND = "http://localhost:5173";

    public static void main(String[] args) {
        ConexaoBanco conexaoBanco = new ConexaoBanco();

        // Liga as implementações JDBC aos contratos usados pelos repositórios e serviços.
        UsuarioDAO usuarioDAO = new JDBCUsuarioDAO(conexaoBanco);
        CompromissoDAO compromissoDAO = new JDBCCompromissoDAO(conexaoBanco);
        NotificacaoLembreteDAO notificacaoDAO = new JDBCNotificacaoLembreteDAO(conexaoBanco);
        CategoriaDAO categoriaDAO = new JDBCCategoriaDAO(conexaoBanco);

        UsuarioRepository usuarioRepository = new UsuarioRepository(usuarioDAO);
        CompromissoRepository compromissoRepository = new CompromissoRepository(compromissoDAO);
        NotificacaoRepository notificacaoRepository = new NotificacaoRepository(notificacaoDAO);
        CategoriaRepository categoriaRepository = new CategoriaRepository(categoriaDAO);

        UsuarioService usuarioService = new UsuarioService(
                usuarioRepository,
                new GoogleTokenGateway(lerConfig("GOOGLE_CLIENT_ID", "")),
                new PasswordHasher()
        );
        CompromissoService compromissoService = new CompromissoService(
                compromissoRepository,
                usuarioRepository,
                categoriaRepository
        );
        NotificacaoService notificacaoService = new NotificacaoService(notificacaoRepository);
        CategoriaService categoriaService = new CategoriaService(categoriaRepository);
        FeriadoService feriadoService = new FeriadoService(new FeriadoGateway());
        SessaoUsuario sessaoUsuario = new SessaoUsuario();

        Javalin app = criarAplicacao(
                new UsuarioController(usuarioService, sessaoUsuario),
                new CompromissoController(compromissoService, sessaoUsuario),
                new NotificacaoController(notificacaoService, sessaoUsuario),
                new CategoriaController(categoriaService),
                new FeriadoController(feriadoService)
        );

        LembreteScheduler scheduler = new LembreteScheduler(notificacaoService);
        int porta = Integer.parseInt(lerConfig("SERVER_PORT", "8080"));
        // Método do Javalin que inicia o servidor HTTP.
        app.start(porta);
        scheduler.iniciar();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            scheduler.parar();
            // Método do Javalin que encerra o servidor HTTP.
            app.stop();
        }));
    }

    static Javalin criarAplicacao(
            UsuarioController usuarioController,
            CompromissoController compromissoController,
            NotificacaoController notificacaoController,
            CategoriaController categoriaController,
            FeriadoController feriadoController
    ) {
        // Javalin.create configura o servidor; os métodos seguintes habilitam JSON e CORS.
        Javalin app = Javalin.create(config -> {
            config.jsonMapper(JsonConfiguration.criarMapper());
            config.bundledPlugins.enableCors(cors -> cors.addRule(regra -> {
                regra.allowHost(ORIGEM_FRONTEND);
                regra.allowCredentials = true;
            }));
            config.registerPlugin(new OpenApiPlugin(openApiConfig -> {
                openApiConfig.withDefinitionConfiguration((version, definition) ->
                        definition.withInfo(info -> {
                            info.setTitle("TáMarcado API");
                            info.setVersion("1.0.0");
                            info.setDescription("API do sistema TáMarcado.");
                        })
                );
            }));
            config.registerPlugin(new SwaggerPlugin());
        });

        new ApiExceptionHandler().registrar(app);
        usuarioController.registrarRotas(app);
        compromissoController.registrarRotas(app);
        notificacaoController.registrarRotas(app);
        categoriaController.registrarRotas(app);
        feriadoController.registrarRotas(app);

        return app;
    }

    static String lerConfig(String chave, String padrao) {
        String propriedade = System.getProperty(chave);
        if (propriedade != null && !propriedade.isBlank()) {
            return propriedade.trim();
        }

        String variavelAmbiente = System.getenv(chave);
        if (variavelAmbiente != null && !variavelAmbiente.isBlank()) {
            return variavelAmbiente.trim();
        }

        return padrao;
    }
}
