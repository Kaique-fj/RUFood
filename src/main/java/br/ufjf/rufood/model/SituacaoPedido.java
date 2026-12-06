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

public enum SituacaoPedido {
    AGUARDANDO_ACEITE("Aguardando aceite"),
    EM_PREPARO("Em preparo"),
    EM_ENTREGA("Em entrega"),
    ENTREGUE("Entregue"),
    RECUSADO("Recusado");

    private final String rotulo;

    SituacaoPedido(String rotulo) {
        this.rotulo = rotulo;
    }

    /** Indica se a mudança da situação atual para {@code destino} é válida. */
    public boolean podeIrPara(SituacaoPedido destino) {
        switch (this) {
            case AGUARDANDO_ACEITE:
                return destino == EM_PREPARO || destino == RECUSADO;
            case EM_PREPARO:
                return destino == EM_ENTREGA;
            case EM_ENTREGA:
                return destino == ENTREGUE;
            default:
                return false; // ENTREGUE e RECUSADO são estados finais
        }
    }

    /** Pedido em andamento = ainda não terminou (conta para o limite do restaurante). */
    public boolean isEmAndamento() {
        return this != ENTREGUE && this != RECUSADO;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}

