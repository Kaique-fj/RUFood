package org.example.Model;

public abstract class Usuario {
    // attributes
    private String email;
    private String identificacao; // CPF OU CNPJ
    private String nome;
    private String senha;

    // methods
    public Usuario(String nome, String email, String id, String senha) {
        exibirTexto(nome, "Nome invalido.");
        exibirTexto(email, "Email invalido.");
        exibirTexto(id, "Identificacao invalida.");
        exibirTexto(senha, "Senha invalida.");

        this.nome = nome.trim();
        this.email = email.trim().toLowerCase();
        this.identificacao = id;
        this.senha = senha;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getIdentificacao() {
        return identificacao;
    }

    public void setNome(String nome) {
        this.nome = nome.trim();
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public void setEmail(String email) {
        this.email = email.trim().toLowerCase();
    }

    private static void exibirTexto(String valor, String msg) {
        if (valor == null || valor.isBlank())
            throw new IllegalArgumentException(msg);
    }
}
