package org.example.Exceptions;

public class SaldoInsuficienteException extends RuntimeException {
    public SaldoInsuficienteException(double saldo, double valor) {
        super("Saldo insuficiente. Saldo: R$" + String.format("%.2f", saldo)
                + " | Valor: R$" + String.format("%.2f", valor));
    }}
