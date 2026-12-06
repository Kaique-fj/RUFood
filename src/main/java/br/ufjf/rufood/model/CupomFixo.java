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
import java.time.LocalDate;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.util.Texto;
import br.ufjf.rufood.util.Validador;

/** Cupom que abate um valor fixo em reais. */
public class CupomFixo extends Cupom {
    private static final long serialVersionUID = 1L;

    private final BigDecimal valor;

    public CupomFixo(String codigo, BigDecimal valor, LocalDate validade) throws ValidacaoException {
        super(codigo, validade);
        this.valor = Validador.positivo("Valor do desconto", valor);
    }

    @Override
    public BigDecimal calcularDesconto(BigDecimal subtotal) {
        return valor.min(subtotal);
    }

    @Override
    public String getDescricao() {
        return Texto.moeda(valor) + " de desconto";
    }
}