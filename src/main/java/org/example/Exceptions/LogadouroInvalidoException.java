package org.example.Exceptions;

public class LogadouroInvalidoException extends EnderecoInvalidoException {
    public LogadouroInvalidoException(String logadouro){
        super("Logadouro invalido: " + logadouro);
    }
}
