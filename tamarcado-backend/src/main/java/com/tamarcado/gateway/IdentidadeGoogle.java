package com.tamarcado.gateway;

public record IdentidadeGoogle(
        String email,
        String identificador,
        String nome,
        boolean emailVerificado
) {
}
