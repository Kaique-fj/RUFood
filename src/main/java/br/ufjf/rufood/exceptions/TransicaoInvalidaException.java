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
