// Autor: Ian - Matricula: 202665043A
package org.example.Exceptions;

/** Lancada quando um cupom nao pode ser usado (vencido ou de outro restaurante). */
public class CupomInvalidoException extends IllegalArgumentException {
    public CupomInvalidoException(String motivo) {
        super("Cupom invalido: " + motivo);
    }
}
