// Autor: Ian - Matricula: 202665043A
package org.example.Model;

import java.time.LocalDate;

/** Cupom de valor fixo em reais (ex.: R$ 10,00 de desconto). */
public class CupomFixo extends CupomBase {
    private final double valor;

    public CupomFixo(String codigo, LocalDate dataValidade, Restaurante restaurante, double valor) {
        super(codigo, dataValidade, restaurante);
        if (valor <= 0.0)
            throw new IllegalArgumentException("Valor do desconto deve ser positivo.");
        this.valor = valor;
    }

    @Override
    protected double calcularBruto(double valorItens) {
        return valor;
    }

    public double getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return String.format("%s: R$%.2f de desconto (valido ate %s)",
                getCodigo(), valor, getDataValidade());
    }
}
