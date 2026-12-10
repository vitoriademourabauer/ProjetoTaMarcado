package com.tamarcado.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoBanco {

    private static final String DEFAULT_URL = "";
    private static final String DEFAULT_USUARIO = "";
    private static final String DEFAULT_SENHA = "";

    private final String url;
    private final String usuario;
    private final String senha;

    public ConexaoBanco() {
        this.url = resolverValor("DB_URL", DEFAULT_URL);
        this.usuario = resolverValor("DB_USER", DEFAULT_USUARIO);
        this.senha = resolverValor("DB_PASSWORD", DEFAULT_SENHA);
    }

    private static String resolverValor(String chave, String padrao) {
        String prop = System.getProperty(chave);
        if (prop != null && !prop.isBlank()) {
            return prop.trim();
        }
        String env = System.getenv(chave);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return padrao;
    }

    public Connection obterConexao() throws SQLException {
        if (url.isBlank() || usuario.isBlank()) {
            throw new SQLException("Variáveis DB_URL e DB_USER não configuradas. Verifique o arquivo .env na raiz do projeto.");
        }

        return DriverManager.getConnection(url, usuario, senha);
    }
}