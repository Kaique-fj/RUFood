package org.example.Interfaces;

public interface GerenciadorEmail {
    boolean emailValido(String email);
    boolean emailLivre(String email);
    void registrar(String email);
    void remover(String email);
}
