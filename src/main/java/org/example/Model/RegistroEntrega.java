// Autor: Ian - Matricula: 202665043A
package org.example.Model;

/**
 * Uma linha do extrato do Motoboy: frete e gorjeta de uma entrega realizada.
 * O frete e fixo; a gorjeta pode chegar depois (o Cliente so da a gorjeta
 * depois que a entrega termina), por isso ela pode ser acrescentada.
 */
public class RegistroEntrega {
    private final String codigoPedido; // mesmo codigo de entrega do Pedido
    private final double frete;
    private double gorjeta;

    public RegistroEntrega(String codigoPedido, double frete) {
        if (codigoPedido == null || codigoPedido.isBlank())
            throw new IllegalArgumentException("Codigo do pedido invalido.");
        if (frete < 0.0)
            throw new IllegalArgumentException("Frete invalido.");
        this.codigoPedido = codigoPedido;
        this.frete = frete;
        this.gorjeta = 0.0;
    }

    public String getCodigoPedido() { return codigoPedido; }
    public double getFrete() { return frete; }
    public double getGorjeta() { return gorjeta; }

    /** Acrescenta uma gorjeta (pode haver apenas uma por entrega). */
    public void adicionarGorjeta(double valor) {
        if (valor <= 0.0)
            throw new IllegalArgumentException("Gorjeta invalida.");
        if (gorjeta > 0.0)
            throw new IllegalStateException("Gorjeta ja registrada para esta entrega.");
        this.gorjeta = valor;
    }

    /** Ganho do motoboy nessa entrega. */
    public double getTotal() { return frete + gorjeta; }

    @Override
    public String toString() {
        return String.format("Pedido %s | frete R$%.2f | gorjeta R$%.2f | total R$%.2f",
                codigoPedido, frete, gorjeta, getTotal());
    }
}
