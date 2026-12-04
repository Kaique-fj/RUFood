package org.example.Model;

import org.example.Interfaces.OperacoesSaldo;
import org.example.Exceptions.SaldoInsuficienteException;


public class Cliente extends UsuarioComEndereco implements OperacoesSaldo {
    // attributes
    private double saldo;

    // methods
    public Cliente(String nome, String email, String id, String senha) {
        super(nome, email, id, senha);
        this.saldo = 0.0;
    }

    @Override
    public double getSaldo() {
        return saldo;
    }

    @Override
    public void adicionarCredito(double val) {
        exigirPositivo(val, "Valor de credito invalido.");
        saldo += val;
    }

    @Override
    public void debitar(double val) {
        exigirPositivo(val, "Valor de debito invalido.");
        if (saldo < val)
            throw new SaldoInsuficienteException(saldo, val);
        saldo -= val;
    }

    @Override
    public void estornar(double val) {
        adicionarCredito(val);
    }

    private static void exigirPositivo(double val, String msg) {
        if (val <= 0.0)
            throw new IllegalArgumentException(msg);
    }
}
