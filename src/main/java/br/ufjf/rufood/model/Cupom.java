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
import java.math.BigDecimal;
import java.time.LocalDate;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.interfaces.Desconto;
import br.ufjf.rufood.util.Validador;

/**
 * Cupom de desconto de um restaurante. Classe abstrata: a forma de calcular o
 * desconto (valor fixo ou percentual) é definida pelas subclasses.
 * Só é aceito em pedidos do restaurante que o criou (guardado na lista dele)
 * e dentro da validade (um cupom vencido continua cadastrado, mas é recusado no pedido).
 */
public abstract class Cupom implements Desconto, Serializable {
    private static final long serialVersionUID = 1L;

    private final String codigo;
    private final LocalDate validade;

    protected Cupom(String codigo, LocalDate validade) throws ValidacaoException {
        String c = Validador.obrigatorio("Código do cupom", codigo).toUpperCase();
        if (c.contains(" ")) {
            throw new ValidacaoException("O código do cupom não pode conter espaços.");
        }
        if (validade == null) {
            throw new ValidacaoException("A data de validade é obrigatória.");
        }
        this.codigo = c;
        this.validade = validade;
    }

    @Override
    public abstract BigDecimal calcularDesconto(BigDecimal subtotal);

    @Override
    public abstract String getDescricao();

    public boolean estaValido(LocalDate hoje) {
        return !hoje.isAfter(validade);
    }

    public String getCodigo() {
        return codigo;
    }

    public LocalDate getValidade() {
        return validade;
    }
}