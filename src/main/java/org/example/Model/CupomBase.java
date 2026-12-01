// Autor: Ian - Matricula: 202665043A
package org.example.Model;

import java.time.LocalDate;

import org.example.Exceptions.CupomInvalidoException;
import org.example.Interfaces.Cupom;

/**
 * Parte comum a todo cupom: codigo, validade e restaurante dono.
 * E abstrata porque "um cupom generico" nao existe: so faz sentido um cupom
 * fixo ou percentual. Cada subclasse decide COMO o desconto e calculado
 * (metodo abstrato calcularBruto).
 */
public abstract class CupomBase implements Cupom {
    // attributes
    private final String codigo;
    private final LocalDate dataValidade;
    private final Restaurante restaurante;

    // methods
    protected CupomBase(String codigo, LocalDate dataValidade, Restaurante restaurante) {
        if (codigo == null || codigo.isBlank())
            throw new IllegalArgumentException("Codigo do cupom invalido.");
        if (dataValidade == null)
            throw new IllegalArgumentException("Data de validade invalida.");
        if (restaurante == null)
            throw new IllegalArgumentException("Restaurante do cupom invalido.");
        this.codigo = codigo.trim().toUpperCase();
        this.dataValidade = dataValidade;
        this.restaurante = restaurante;
    }

    /** Cada tipo de cupom calcula o desconto do seu jeito. */
    protected abstract double calcularBruto(double valorItens);

    /**
     * Template method: a regra comum (valor valido, desconto nunca maior que o
     * valor dos itens, arredondamento em centavos) fica aqui; a parte que
     * varia fica nas subclasses.
     */
    @Override
    public final double calcularDesconto(double valorItens) {
        if (valorItens <= 0.0)
            throw new IllegalArgumentException("Valor dos itens deve ser positivo.");
        double desconto = Math.min(calcularBruto(valorItens), valorItens);
        return Math.round(desconto * 100.0) / 100.0;
    }

    /**
     * Confere as regras do enunciado (restaurante certo e dentro da validade)
     * e devolve o desconto. Lanca CupomInvalidoException se nao puder usar.
     */
    public double aplicar(Restaurante restauranteDoPedido, double valorItens, LocalDate hoje) {
        if (!valeParaRestaurante(restauranteDoPedido))
            throw new CupomInvalidoException("pertence a outro restaurante.");
        if (!estaValido(hoje))
            throw new CupomInvalidoException("vencido em " + dataValidade + ".");
        return calcularDesconto(valorItens);
    }

    @Override
    public boolean estaValido(LocalDate data) {
        return data != null && !data.isAfter(dataValidade);
    }

    /** Compara pelo e-mail, que e unico por usuario (Emails garante isso). */
    @Override
    public boolean valeParaRestaurante(Restaurante outro) {
        return outro != null && restaurante.getEmail().equals(outro.getEmail());
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    @Override
    public LocalDate getDataValidade() {
        return dataValidade;
    }

    public Restaurante getRestaurante() {
        return restaurante;
    }
}
