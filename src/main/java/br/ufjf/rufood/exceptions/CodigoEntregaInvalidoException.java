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
