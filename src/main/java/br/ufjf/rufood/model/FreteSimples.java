/*
 * RUFood - Trabalho Prático de Orientação a Objetos (DCC/UFJF)
 *
 * Autores (nome - matrícula):
 *   Arthur Von-Held - 202565006AB
 *   Gabriel Paixão Troccoli - 202565143AB
 *   Guilherme Chicarelli Rodrigues - 202565037AB
 *   Ian Dolabela Mendonça - 202665237A
 *   Kaique Silveira da Silva - 202665043A
 *   Rodrigo Mendonça Rizzo - 202665078A
 */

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
