package org.example.Model;


import java.math.BigDecimal;
import java.util.List;

public class Orcamento {
    private final List<ItemPedido> itens;
    private final BigDecimal subtotal;
    private final BigDecimal desconto;
    private final BigDecimal frete;
    private final int distanciaKm;
    private final String codigoCupom;

    public Orcamento(List<ItemPedido> itens, BigDecimal desconto, BigDecimal frete, int distanciaKm, String codigoCupom) {
        this.itens = itens;
        BigDecimal soma = BigDecimal.ZERO;
        for (ItemPedido i : itens) {
            soma = soma.add(i.getSubtotal());
        }
        this.subtotal = soma;
        this.desconto = desconto;
        this.frete = frete;
        this.distanciaKm = distanciaKm;
        this.codigoCupom = codigoCupom;
    }
}
