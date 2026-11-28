// Autor: Ian - Matricula: XXXXXXXX
package org.example.Model;

/**
 * Uma linha do extrato do Motoboy: frete e gorjeta de uma entrega realizada.
 * Imutavel: depois de criado, nao muda (o extrato e um historico).
 */
public class RegistroEntrega {
    private final int codigoPedido;
    private final double frete;
    private final double gorjeta;

    public RegistroEntrega(int codigoPedido, double frete, double gorjeta) {
        if (frete < 0.0)
            throw new IllegalArgumentException("Frete invalido.");
        if (gorjeta < 0.0)
            throw new IllegalArgumentException("Gorjeta invalida.");
        this.codigoPedido = codigoPedido;
        this.frete = frete;
        this.gorjeta = gorjeta;
    }

    public int getCodigoPedido() { return codigoPedido; }
    public double getFrete() { return frete; }
    public double getGorjeta() { return gorjeta; }

    /** Ganho do motoboy nessa entrega. */
    public double getTotal() { return frete + gorjeta; }

    @Override
    public String toString() {
        return String.format("Pedido %d | frete R$%.2f | gorjeta R$%.2f | total R$%.2f",
                codigoPedido, frete, gorjeta, getTotal());
    }
}
