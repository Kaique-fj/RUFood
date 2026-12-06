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

package br.ufjf.rufood.interfaces;

import java.math.BigDecimal;

/**
 * Contrato de qualquer benefício que reduz o valor dos itens de um pedido.
 * O serviço de pedidos depende apenas desta interface; hoje é implementada por
 * {@link br.ufjf.rufood.modelo.Cupom} (e suas subclasses), mas poderia ser por
 * promoções, cashback etc.
 */
public interface Desconto {

    /** Desconto em reais para o subtotal informado (nunca maior que o subtotal). */
    BigDecimal calcularDesconto(BigDecimal subtotal);

    /** Descrição legível do benefício, ex.: "10% de desconto". */
    String getDescricao();
}
