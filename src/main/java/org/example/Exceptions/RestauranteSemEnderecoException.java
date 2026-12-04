package org.example.Exceptions;

public class RestauranteSemEnderecoException extends IllegalStateException {
    public RestauranteSemEnderecoException(String nomeRestaurante) {
        super("Restaurante sem endereco cadastrado: " + nomeRestaurante);
    }
}
