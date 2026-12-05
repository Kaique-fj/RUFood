package br.ufjf.rufood.model;

import br.ufjf.rufood.util.Texto;
import java.math.BigDecimal;
import java.util.List;

public class Orcamento {
    private final List<ItemPedido> itens;
    private final BigDecimal subtotal;
    private final BigDecimal desconto;
    private final BigDecimal frete;
    private final int distanciaKm;
    private final String codigoCupom;

    public Orcamento(List<ItemPedido> itens, BigDecimal desconto, BigDecimal frete, int distanciaKm,
                     String codigoCupom) {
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

    public List<ItemPedido> getItens() {
        return itens;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }

    public BigDecimal getFrete() {
        return frete;
    }

    public int getDistanciaKm() {
        return distanciaKm;
    }

    public String getCodigoCupom() {
        return codigoCupom;
    }

    public BigDecimal getTotal() {
        return subtotal.subtract(desconto).add(frete);
    }

    public String resumo() {
        return "Itens: " + Texto.moeda(subtotal)
                + "\nDesconto: -" + Texto.moeda(desconto)
                + "\nFrete (" + distanciaKm + " km): " + Texto.moeda(frete)
                + "\nTOTAL: " + Texto.moeda(getTotal());
    }
}
