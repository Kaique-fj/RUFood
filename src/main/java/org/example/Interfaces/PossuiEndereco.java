package org.example.Interfaces;

import org.example.Controller.Endereco;

public interface PossuiEndereco {
    public void setEndereco(String logadouro, String cep);
    public Endereco getEndereco();
}
