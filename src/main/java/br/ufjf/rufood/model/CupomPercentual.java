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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.util.Validador;

/** Cupom que abate um percentual (0 &lt; p ≤ 100) do subtotal dos itens. */
public class CupomPercentual extends Cupom {
    private static final long serialVersionUID = 1L;

    private final BigDecimal percentual;

    public CupomPercentual(String codigo, BigDecimal percentual, LocalDate validade) throws ValidacaoException {
        super(codigo, validade);
        Validador.positivo("Percentual", percentual);
        if (percentual.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new ValidacaoException("O percentual não pode passar de 100%.");
        }
        this.percentual = percentual.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calcularDesconto(BigDecimal subtotal) {
        return subtotal.multiply(percentual).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    @Override
    public String getDescricao() {
        return percentual.stripTrailingZeros().toPlainString().replace('.', ',') + "% de desconto";
    }
}