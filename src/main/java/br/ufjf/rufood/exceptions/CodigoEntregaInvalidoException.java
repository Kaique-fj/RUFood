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
 * O código de entrega informado pelo Motoboy não confere com o do pedido.
 */

public class CodigoEntregaInvalidoException extends RUFoodException {
    private static final long serialVersionUID = 1L;

    public CodigoEntregaInvalidoException(String mensagem) {
        super(mensagem);
    }
}
