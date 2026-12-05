package br.ufjf.rufood.model;

import java.math.BigDecimal;

import br.ufjf.rufood.interfaces.CalculadoraFrete;

// Regra do Frete (enunciado): R$ 5,00 + R$ 1,50 por km de distância.

public class FreteSimples implements CalculadoraFrete{
    private static final BigDecimal BASE = new BigDecimal("5.00");
    private static final BigDecimal POR_KM = new BigDecimal("1.50");

    @Override
    public BigDecimal calcular(int distanciaKm) {
        return BASE.add(POR_KM.multiply(BigDecimal.valueOf(distanciaKm)));
    }
}
