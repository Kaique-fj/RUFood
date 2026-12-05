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
package br.ufjf.rufood.exceptions;

/**
 * Violação de uma regra de negócio (restaurante fechado, limite de pedidos, pedido já assumido etc.).
 */
public class RegraNegocioException extends RUFoodException {
    private static final long serialVersionUID = 1L;

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
