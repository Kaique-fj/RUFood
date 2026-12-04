package org.example.Controller;

import java.util.*;
import org.example.Model.Restaurante;

public class Item {
    // attributtes
    private int codigo;
    private String nome;
    private String descricao;
    private double valor;
    private Restaurante restaurante;
    private boolean disponivel;
    private String secao;
    private boolean pratoDia;

    // methods

    public Item(String nome, double valor, Restaurante restaurante){
        this(nome, "", valor, restaurante, true, "Geral", false);
    }

    public Item(String nome, String descricao, double valor, Restaurante restaurante, boolean disponivel, String secao, boolean pratoDia){
        if(nome == null || nome.isBlank())
            throw new IllegalArgumentException("Nome invalido.");
        if(valor < 0.0)
            throw new IllegalArgumentException("Valor do item invalido.");
        if(restaurante == null)
            throw new IllegalArgumentException("Restaurante invalido.");

        this.nome = nome.trim();
        this.descricao = (descricao == null) ? "" : descricao.trim();
        this.valor = valor;
        this.restaurante = restaurante;
        this.disponivel = disponivel;
        this.secao = (secao == null || secao.isBlank()) ? "Geral" : secao.trim();
        this.pratoDia = pratoDia;
        this.codigo = gerarCodigo(this.nome, this.restaurante, this.secao);
    }

    public int getCodigo(){
        return codigo;
    }

    public String getNome(){
        return nome;
    }

    public String getDescricao(){return descricao;}

    public double getValor(){
        return valor;
    }

    public Restaurante getRestaurante(){
        return restaurante;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public String getSecao() {return secao;}

    public boolean isPratoDia() {
        return pratoDia;
    }


    public void setNome(String nome){
        if(nome  == null || nome.isBlank())
            throw new IllegalArgumentException("Nome invalido.");
        this.nome = nome.trim();
    }

    public void setDescricao(String descricao){
        this.descricao = (descricao == null) ? "" : descricao.trim();
    }

    public void setValor(double valor){
        if(valor < 0.0)
            throw new IllegalArgumentException("Valor invalido.");
        this.valor = valor;
    }

    public void setDisponivel(boolean disponivel){this.disponivel = disponivel;}

    public void setSecao(String secao) {
        if(secao == null || secao.isBlank())
            throw new IllegalArgumentException("Secao invalido.");
        this.secao = secao.trim();
    }

    public void setPratoDia(boolean pratoDia) {
        this.pratoDia = pratoDia;
    }

    @Override
    public String toString(){
        String tagDia = pratoDia ? "[Prato do Dia]" : "";
        String statusDisp = disponivel ? "" : "(Indisponivel)";
        return "["+ getCodigo() + "] " + getNome() + tagDia + " - R$" + String.format("%.2f",getValor()) + statusDisp;
    }

    // metodos auxiliares
    private static int gerarCodigo(String nome, Restaurante restaurante, String secao){
        String chaveRestaurante = restaurante.getNome().trim().toLowerCase();
        String chaveNome = nome.trim().toLowerCase();
        String chaveSecao = secao.trim().toLowerCase();
        long hash = Integer.toUnsignedLong(Objects.hash(chaveNome, chaveSecao, chaveRestaurante));
        return (int) (hash % 9000) + 1000;
    }
}
