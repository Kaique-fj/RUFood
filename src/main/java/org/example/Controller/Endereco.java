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
        if (!logadouroValido(logadouro))
            throw new LogadouroInvalidoException(logadouro);

        this.logadouro = logadouro.trim();
        this.coordenada = new Coordenadas();
        this.coordenada.atualizarCoordenadas(this);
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

    @Override
    public boolean equals(Object o){
        if(this == o) return true; // mesma referencia de memoria
        if(!(o instanceof Endereco that)) return false; // objeto de um tipo diferente
        return Objects.equals(CEP, that.CEP) && Objects.equals(logadouro, that.logadouro);
    }

    @Override
    public int hashCode(){
        return Objects.hash(CEP, logadouro); // gerar o hashCode levando em conta o dados internos do object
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
