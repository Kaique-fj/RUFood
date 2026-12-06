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
import java.time.LocalDateTime;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.util.Validador;

/** Avaliação de 1 a 5 estrelas feita pelo Cliente após a entrega. Apenas criada e consultada. */
public class Avaliacao implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int pedidoId;
    private final int nota;
    private final LocalDateTime data;

    public Avaliacao(int pedidoId, int nota) throws ValidacaoException {
        this.pedidoId = pedidoId;
        this.nota = Validador.nota(nota);
        this.data = LocalDateTime.now();
    }

    public int getPedidoId() {
        return pedidoId;
    }

    public int getNota() {
        return nota;
    }

    public LocalDateTime getData() {
        return data;
    }
}
