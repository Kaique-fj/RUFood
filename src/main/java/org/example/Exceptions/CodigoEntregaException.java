package org.example.Exceptions;

public class CodigoEntregaException extends IllegalArgumentException {
    public CodigoEntregaException(String codigo) {
        super("Codigo de entrega invalido:" + codigo);
    }
}
