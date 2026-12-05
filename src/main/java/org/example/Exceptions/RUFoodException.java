package org.example.Exceptions;

public class RUFoodException extends Exception {
    private static final long serialVersionUID = 1L;

    public RUFoodException(String mensagem) {
        super(mensagem);
    }

    public RUFoodException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
