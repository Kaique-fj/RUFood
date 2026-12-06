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

import java.io.Serializable;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.util.Validador;

public final class Endereco implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String logradouro;
    private final int x;
    private final int y;

    public Endereco(String logradouro, int x, int y) throws ValidacaoException {
        this.logradouro = Validador.obrigatorio("Logradouro", logradouro);
        this.x = x;
        this.y = y;
    }

    public String getLogradouro() {
        return logradouro;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    /** Distância de Manhattan: |x1 - x2| + |y1 - y2|, em km. */
    public int distanciaPara(Endereco outro) {
        return Math.abs(x - outro.x) + Math.abs(y - outro.y);
    }

    @Override
    public String toString() {
        return logradouro + " (" + x + "," + y + ")";
    }
}
