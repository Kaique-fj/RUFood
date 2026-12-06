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

package br.ufjf.rufood.exceptions;

/**
 * Mudança de situação de pedido que viola a ordem permitida (ex.: entregar pedido que não saiu do restaurante).
 */
public class TransicaoInvalidaException extends RUFoodException {
    private static final long serialVersionUID = 1L;

    public TransicaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
