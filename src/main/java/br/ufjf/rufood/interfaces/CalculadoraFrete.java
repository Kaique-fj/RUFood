/*
 * RUFood - Trabalho Prático de Orientação a Objetos (DCC/UFJF)
 *
 * Autores (nome - matrícula):
 *   Rodrigo Mendonça Rizzo - 202665078A
 *   Ian Dolabela Mendonça - 202665237A
 *   Kaique Silveira da Silva - 202665043A
 *   Gabriel Paixão Troccoli - 202565143AB
 *   Arthur Von-Held - 202565006AB
 *   Guilherme Chicarelli Rodrigues - 202565037AB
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
