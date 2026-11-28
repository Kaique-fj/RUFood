package org.example.Model;

public class UsuarioComEndereco extends Usuario {
    // Attributes
    private Endereco endereco;

    // methods
    public UsuarioComEndereco(String nome, String email, String id, String senha) {
        super(nome, email, id, senha);
    }

    @Override
    public void setEndereco(String logadouro, String cep) {
        this.endereco = new Endereco(cep, logadouro);
    }

    @Override
    public Endereco getEndereco() {
        return endereco;
    }
}
