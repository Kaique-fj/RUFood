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
 * Exceção base (verificada) de todo o sistema RUFood. Todas as falhas previstas
 * pelas regras de negócio herdam desta classe, o que permite à interface gráfica
 * capturá-las de forma uniforme e exibir a mensagem ao usuário.
 */
public class RUFoodException extends Exception {
    private static final long serialVersionUID = 1L;

    public RUFoodException(String mensagem) {
        super(mensagem);
    }

    public RUFoodException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
