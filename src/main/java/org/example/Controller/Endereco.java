package org.example.Controller;

import java.util.*;
import org.example.Exceptions.CepInvalidoException;
import org.example.Exceptions.LogadouroInvalidoException;

public class Endereco {
    // attributtes
    private String logadouro;
    private String CEP;
    private Coordenadas coordenada;

    // methods
    public Endereco(String CEP, String logadouro) {
        this.CEP = CEPValido(CEP);
        if (logadouroValido(logadouro))
            this.logadouro = logadouro;
        else
            throw new LogadouroInvalidoException(logadouro);
        coordenada = new Coordenadas();
        coordenada.atualizarCoordenas(this);
    }

    public String getCEP() {
        return CEP;
    }

    public String getLogadouro() {
        return logadouro;
    }

    public double getX(){
        return coordenada.getCoordenadaX();
    }

    public double getY(){
        return coordenada.getCoordenadaY();
    }

    @Override
    public String toString(){
        return "CEP: " + getCEP() + "\nLogadouro: " + getLogadouro();
    }

    // Métodos auxiliares
    private String CEPValido(String CEP) {
        if (CEP == null)
            throw new CepInvalidoException(CEP);

        String cepLimpo = CEP.trim().replace("-", "");

        if (cepLimpo.length() != 8 || !apenasDigitos(cepLimpo))
            throw new CepInvalidoException(cepLimpo);

        return cepLimpo;
    }

    private boolean apenasDigitos(String CEP) {
        for (int i = 0; i < CEP.length(); i++) {
            if (!Character.isDigit(CEP.charAt(i)))
                return false;
        }
        return true;
    }

    private boolean logadouroValido(String logadouro) {
        return (logadouro != null && !logadouro.isBlank());
    }
}
