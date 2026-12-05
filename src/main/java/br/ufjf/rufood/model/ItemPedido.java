package br.ufjf.rufood.model;

import java.io.Serializable;
import java.math.BigDecimal;


public class ItemPedido implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nome;
    private final BigDecimal precoUnitario;
    private final int quantidade;

    public ItemPedido(String nome, BigDecimal precoUnitario, int quantidade) {
        this.nome = nome;
        this.precoUnitario = precoUnitario;
        this.quantidade = quantidade;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }
}