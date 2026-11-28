package org.example.Controller;

public class Coordenadas {
    // attributes
    private double x;
    private double y;

    // methods
    public void atualizarCoordenas(Endereco endereco){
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
        // a base usando o cep
        this.x = Double.parseDouble(endereco.getCEP().substring(0,4)) / 100.0;
        this.y = Double.parseDouble(endereco.getCEP().substring(4,8)) / 100.0;

        // considerar o logadouro
        long hash = Integer.toUnsignedLong(endereco.getLogadouro().toLowerCase().hashCode());

        double deslocamentox = (hash % 50) / 100.0;
        double deslocamentoy = ((hash / 50) % 50) / 100.0;

        // juntar tudo
        this.x += deslocamentox;
        this.y += deslocamentoy;
    }
}
