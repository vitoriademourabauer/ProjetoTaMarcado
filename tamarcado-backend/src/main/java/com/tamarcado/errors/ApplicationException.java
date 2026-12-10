package com.tamarcado.errors;

public class ApplicationException extends RuntimeException {

    public enum Tipo {
        BAD_REQUEST(400),
        UNAUTHORIZED(401),
        NOT_FOUND(404),
        CONFLICT(409),
        INTERNAL_SERVER_ERROR(500);

        private final int codigoHttp;

        Tipo(int codigoHttp) {
            this.codigoHttp = codigoHttp;
        }

        public int getCodigoHttp() {
            return codigoHttp;
        }
    }

    private final Tipo tipo;

    public ApplicationException(Tipo tipo, String message) {
        super(message);
        this.tipo = tipo;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public static ApplicationException badRequest(String message) {
        return new ApplicationException(Tipo.BAD_REQUEST, message);
    }

    public static ApplicationException unauthorized(String message) {
        return new ApplicationException(Tipo.UNAUTHORIZED, message);
    }

    public static ApplicationException notFound(String message) {
        return new ApplicationException(Tipo.NOT_FOUND, message);
    }

    public static ApplicationException conflict(String message) {
        return new ApplicationException(Tipo.CONFLICT, message);
    }

    public static ApplicationException internalServerError(String message) {
        return new ApplicationException(Tipo.INTERNAL_SERVER_ERROR, message);
    }

}
