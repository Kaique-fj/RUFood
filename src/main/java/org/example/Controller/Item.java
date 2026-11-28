package org.example.Controller;

import java.util.*;
import org.example.Model.Restaurante;

public class Item {
    // attributtes
    private int codigo;
    private String nome;
    private double valor;
    private Restaurante restaurante;

    // methods
    public Item(String nome, double valor, Restaurante restaurante){
        if(nome == null || nome.isBlank())
            throw new IllegalArgumentException("Nome invalido.");
        if(valor < 0.0)
            throw new IllegalArgumentException("Valor do item invalido.");
        if(restaurante == null)
            throw new IllegalArgumentException("Restaurante invalido.");

        this.nome = nome.trim();
        this.valor = valor;
        this.restaurante = restaurante;
        this.codigo = gerarCodigo(this.nome, this.restaurante);
    }

    public String getNome(){
        return nome;
    }

    public int getCodigo(){
        return codigo;
    }

    public double getValor(){
        return valor;
    }

    public Restaurante getRestaurante(){
        return restaurante;
    }

    public void setValor(double valor){
        if(valor < 0.0)
            throw new IllegalArgumentException("Valor invalido.");
        this.valor = valor;
    }

    @Override
    public String toString(){
        return "["+ getCodigo() + "] " + getNome() + ": R$" + String.format("%.2f",getValor());
    }

    // metodos auxiliares
    private static int gerarCodigo(String nome, Restaurante restaurante){
        String chaveRestaurante = restaurante.getNome().toLowerCase();
        String chaveNome = nome.toLowerCase();
        long hash = Integer.toUnsignedLong(Objects.hash(chaveNome, chaveRestaurante));
        return (int) (hash % 10000) + 1000;
    }
}
