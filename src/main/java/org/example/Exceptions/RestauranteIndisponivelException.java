package org.example.Exceptions;

public class RestauranteIndisponivelException extends IllegalStateException {
    public RestauranteIndisponivelException(String nomeRestaurante, String motivo) {
        super("Restaurante " + nomeRestaurante + " indisponivel. Motivo: " + motivo );
    }
}
