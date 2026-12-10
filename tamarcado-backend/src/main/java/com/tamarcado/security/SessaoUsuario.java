package com.tamarcado.security;

import com.tamarcado.errors.ApplicationException;
import io.javalin.http.Context;
import jakarta.servlet.http.HttpSession;

public class SessaoUsuario {

    private static final String ATRIBUTO_USUARIO_ID = "usuarioId";

    // Context e seus métodos de sessão/requisição são fornecidos pelo Javalin.
    public Long exigirUsuarioId(Context contexto) {
        Object valor = contexto.sessionAttribute(ATRIBUTO_USUARIO_ID);
        if (valor instanceof Long usuarioId) {
            return usuarioId;
        }
        throw ApplicationException.unauthorized("Sessão ausente ou expirada. Entre novamente.");
    }

    public void iniciar(Context contexto, Long usuarioId) {
        HttpSession sessaoAnterior = contexto.req().getSession(false);
        if (sessaoAnterior != null) {
            // Descarta a sessão anterior antes de associar o novo usuário autenticado.
            sessaoAnterior.invalidate();
        }
        contexto.sessionAttribute(ATRIBUTO_USUARIO_ID, usuarioId);
    }

    public void encerrar(Context contexto) {
        HttpSession sessao = contexto.req().getSession(false);
        if (sessao != null) {
            sessao.invalidate();
        }
    }
}
