package br.com.raizesdonordeste.exception;

public class ConflitoException extends RuntimeException {

    private final String error;

    public ConflitoException(String error, String message) {
        super(message);
        this.error = error;
    }

    public String getError() {
        return error;
    }
}