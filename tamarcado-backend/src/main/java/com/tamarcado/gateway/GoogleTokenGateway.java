package com.tamarcado.gateway;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.tamarcado.errors.ApplicationException;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;

public class GoogleTokenGateway {

    private final String clientId;
    private final GoogleIdTokenVerifier verificador;

    public GoogleTokenGateway(String clientId) {
        this.clientId = clientId == null ? "" : clientId.trim();
        this.verificador = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance()
        )
                .setAudience(Collections.singletonList(this.clientId))
                .build();
    }

    public IdentidadeGoogle verificar(String idToken) {
        if (clientId.isBlank()) {
            throw ApplicationException.internalServerError(
                    "GOOGLE_CLIENT_ID não configurado no servidor."
            );
        }
        if (idToken == null || idToken.isBlank()) {
            throw ApplicationException.badRequest(
                    "Token do Google (idToken) é obrigatório para autenticação com Google."
            );
        }

        try {
            GoogleIdToken tokenVerificado = verificador.verify(idToken.trim());
            if (tokenVerificado == null || tokenVerificado.getPayload() == null) {
                throw ApplicationException.unauthorized("Token do Google inválido ou expirado.");
            }

            GoogleIdToken.Payload dados = tokenVerificado.getPayload();
            Object nome = dados.get("name");
            return new IdentidadeGoogle(
                    dados.getEmail(),
                    dados.getSubject(),
                    nome == null ? null : nome.toString(),
                    Boolean.TRUE.equals(dados.getEmailVerified())
            );
        } catch (GeneralSecurityException | IOException erro) {
            throw ApplicationException.unauthorized(
                    "Não foi possível validar o token com o Google."
            );
        }
    }
}
