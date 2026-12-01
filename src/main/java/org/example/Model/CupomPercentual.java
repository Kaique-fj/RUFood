// Autor: Ian - Matricula: 202665043A
package org.example.Model;

import java.time.LocalDate;

/** Cupom de percentual sobre o valor dos itens (ex.: 15%). */
public class CupomPercentual extends CupomBase {
    private final double percentual; // entre 0 (exclusivo) e 100

    public CupomPercentual(String codigo, LocalDate dataValidade, Restaurante restaurante, double percentual) {
        super(codigo, dataValidade, restaurante);
        if (percentual <= 0.0 || percentual > 100.0)
            throw new IllegalArgumentException("Percentual deve estar entre 0 e 100.");
        this.percentual = percentual;
    }

    @Override
    protected double calcularBruto(double valorItens) {
        return valorItens * percentual / 100.0;
    }

    public double getPercentual() {
        return percentual;
    }

    @Override
    public String toString() {
        return String.format("%s: %.0f%% de desconto (valido ate %s)",
                getCodigo(), percentual, getDataValidade());
    }
}
