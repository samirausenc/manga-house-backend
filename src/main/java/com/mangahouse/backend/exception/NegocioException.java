package com.mangahouse.backend.exception;

// Se lanza cuando se rompe una regla de negocio (stock insuficiente, email repetido, etc.)
public class NegocioException extends RuntimeException {
    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
