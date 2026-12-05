package br.ufjf.rufood.exceptions;

public class PersistenciaException extends RUFoodException {
    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
