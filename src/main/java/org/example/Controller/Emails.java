package org.example.Controller;

import java.util.*;
import org.example.Interfaces.GerenciadorEmail;
import org.example.Exceptions.EmailInvalidoException;
import org.example.Exceptions.EmailJaCadastradoException;

public class Emails implements GerenciadorEmail {
    // attributes
    private final Set<String> emails;

    // methods
    public Emails() {
        this.emails = new HashSet<>();
    }

    @Override
    public boolean emailValido(String email) {
        if(email == null || email.isBlank())
            return false;

        String e = normalizar(email);
        if(e.chars().anyMatch(Character::isWhitespace))
            return false; // se possuir um espaço no meio

        // verificação do arroba
        int arroba = e.indexOf('@'); // registra o indice em que possui o @
        if(arroba <= 0 || arroba != e.lastIndexOf('@'))
            return false; // arroba não pode ser o primeiro indice e só deve haver um

        // verificação do dominio
        String dominio = e.substring(arroba + 1); // substring depois do arroba
        if(!dominio.contains(".") || dominio.startsWith(".") || dominio.endsWith("."))
            return false; // não pode não conter um ponto, e não pode começar nem termminar

        return true;
    }

    @Override
    public boolean emailLivre(String email) {
        if(!emailValido(email))
            return false;
        return !emails.contains(normalizar(email)); // verifica se o email ja esta em uso
    }

    @Override
    public void registrar(String email) {
        if(!emailValido(email))
            throw new EmailInvalidoException(email);
        if(!emailLivre(email))
            throw new EmailJaCadastradoException(email);

        emails.add(normalizar(email));
    }

    @Override
    public void remover(String email) {
        if(email == null || email.isBlank())
            return;
        emails.remove(normalizar(email));
    }

    // metodos auxiliares
    private String normalizar(String email) {
        return email.trim().toLowerCase();
    }
}
