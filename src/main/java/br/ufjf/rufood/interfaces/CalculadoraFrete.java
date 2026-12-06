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

package br.ufjf.rufood.interfaces;

import java.math.BigDecimal;

/**
 * Estratégia de cálculo do valor do frete a partir da distância em km.
 * Permite trocar a regra de preço sem alterar o restante do sistema.
 */
public interface CalculadoraFrete {
    BigDecimal calcular(int distanciaKm);
}
