package dev.matheus.exception;

public class ServicoExternoException extends RuntimeException {
    public ServicoExternoException(String message, Throwable cause) {
        super(message, cause);
    }
}
