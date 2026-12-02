package org.example.Exceptions;

public class CepInvalidoException extends EnderecoInvalidoException {
  public CepInvalidoException(String cep){
    super("CEP Invalido: " + cep);
  }
}
