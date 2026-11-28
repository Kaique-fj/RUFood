package org.example.Exceptions;

public class EmailInvalidoException extends IllegalArgumentException {
    public EmailInvalidoException(String email) {
        super("E-mail invalido: " + email);
    }}
