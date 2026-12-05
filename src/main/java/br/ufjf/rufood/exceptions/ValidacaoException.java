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
 * Dado de entrada inválido (nome curto, CPF/CNPJ inválido, preço não positivo, campo vazio etc.).
 */
public class ValidacaoException extends RUFoodException {
    private static final long serialVersionUID = 1L;

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
