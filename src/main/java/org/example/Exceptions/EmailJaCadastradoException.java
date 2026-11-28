package org.example.Exceptions;

public class EmailJaCadastradoException extends IllegalArgumentException {
    public EmailJaCadastradoException(String email) {
        super("E-mail ja cadastrado: " + email);
    }}
