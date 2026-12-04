package org.example.Interfaces;

public interface OperacoesSaldo {
    public double getSaldo();
    public void adicionarCredito(double val); // adicionar valor ao saldo
    public void debitar(double val); // fazer uma compra
    public void estornar(double val); // pedido recusado ou cancelado
}
