package org.example.Controller;

import java.util.Locale;

public class Coordenadas {
    // attributes
    private double x;
    private double y;

    // methods
    public void atualizarCoordenas(Endereco endereco){
        if(endereco == null)
            throw new IllegalArgumentException("Endereço não existe.");
        gerarCoordenadas(endereco);
    }

    public double getCoordenadaX(){
        return x;
    }

    public double getCoordenadaY(){
        return y;
    }

    // metodos auxiliares
    private void gerarCoordenadas(Endereco endereco){
        String CEP = endereco.getCEP();
        if(CEP == null || CEP.length() != 8)
            throw new IllegalArgumentException("CEP invalido para gerar as coordenadas.");

        String baseLogadouro = (endereco.getLogadouro() == null) ? "" : endereco.getLogadouro().trim().toLowerCase();

        // a base usando o cep
        this.x = Double.parseDouble(CEP.substring(0,4)) / 100.0;
        this.y = Double.parseDouble(CEP.substring(4,8)) / 100.0;

        // considerar o logadouro
        long hash = Integer.toUnsignedLong(baseLogadouro.hashCode());

        double deslocamentox = (hash % 50) / 100.0;
        double deslocamentoy = ((hash / 50) % 50) / 100.0;

        // juntar tudo
        this.x += deslocamentox;
        this.y += deslocamentoy;
    }
}
