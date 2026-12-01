// Autor: Ian - Matricula: 202665043A
package org.example.Interfaces;

import java.time.LocalDate;

import org.example.Model.Restaurante;

/**
 * Contrato de um cupom de desconto. Quem usa um cupom (ex.: o Pedido) so
 * conhece esta interface e nao precisa saber se o desconto e fixo ou
 * percentual (polimorfismo).
 */
public interface Cupom {
    String getCodigo();

    LocalDate getDataValidade();

    /** true se o cupom ainda nao venceu na data informada. */
    boolean estaValido(LocalDate data);

    /** true se o cupom foi criado por este restaurante. */
    boolean valeParaRestaurante(Restaurante restaurante);

    /** Valor (em R$) a descontar de um pedido cujos itens somam valorItens. */
    double calcularDesconto(double valorItens);
}
