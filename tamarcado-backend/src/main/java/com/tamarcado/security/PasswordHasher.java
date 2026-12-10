package com.tamarcado.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordHasher {

    public String gerarHash(String senhaPura) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt);
            byte[] hash = digest.digest(senhaPura.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(salt)
                    + ":"
                    + Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException erro) {
            throw new IllegalStateException("Erro ao gerar hash da senha.", erro);
        }
    }

    public boolean confere(String senhaPura, String hashArmazenado) {
        if (senhaPura == null || hashArmazenado == null || !hashArmazenado.contains(":")) {
            return false;
        }

        try {
            String[] partes = hashArmazenado.split(":", 2);
            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] hashEsperado = Base64.getDecoder().decode(partes[1]);

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt);
            byte[] hashCalculado = digest.digest(senhaPura.getBytes(StandardCharsets.UTF_8));
            return MessageDigest.isEqual(hashEsperado, hashCalculado);
        } catch (IllegalArgumentException | NoSuchAlgorithmException erro) {
            return false;
        }
    }
}
