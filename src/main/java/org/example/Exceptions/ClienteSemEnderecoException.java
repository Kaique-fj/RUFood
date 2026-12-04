package org.example.Exceptions;

public class ClienteSemEnderecoException extends IllegalStateException {
    public ClienteSemEnderecoException(String nomeCliente){
        super("Cliente sem endereco cadastrado: " + nomeCliente);
    }}
