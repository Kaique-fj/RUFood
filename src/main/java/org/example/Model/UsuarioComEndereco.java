package org.example.Model;

import org.example.Controller.Endereco;
import org.example.Interfaces.PossuiEndereco;
import org.example.Validacao.ValidadorCpfCnpj;

public abstract class UsuarioComEndereco extends Usuario implements PossuiEndereco {
    // Attributes
    private Endereco endereco;

    // methods
    public UsuarioComEndereco(String nome, String email, String id, String senha, ValidadorCpfCnpj validadorId) {
        super(nome, email, id, senha, validadorId);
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
