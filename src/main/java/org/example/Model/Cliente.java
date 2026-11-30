package org.example.Model;

import java.util.*;
import org.example.Controller.*;
import org.example.Validacao.ValidadorCpfCnpj;
import org.example.Interfaces.OperacoesSaldo;
import org.example.Exceptions.SaldoInsuficienteException;


public class Cliente extends UsuarioComEndereco implements OperacoesSaldo {
    // attributes
    private double saldo;
    private List<Pedido> pedidos;

    // methods
    public Cliente(String nome, String email, String id, String senha, ValidadorCpfCnpj validadorId) {
        super(nome, email, id, senha, validadorId);
        this.saldo = 0.0;
        this.pedidos = new ArrayList<>();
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

    public void registrarPedido(Pedido p){
        if(p == null)
            throw new IllegalArgumentException("Pedidio invalido.");

        pedidos.add(p);
    }

    public List<Pedido> getPedidos(){
        return Collections.unmodifiableList(pedidos);
    }

    public void avaliarEntrega(Pedido p, int estrelasRestaurante, Motoboy m, int estrelasMotoboy, double gorjeta){
        if(p == null || !pedidos.contains(p))
            throw new IllegalArgumentException("Pedido não pertence ao cliente.");
        if(p.getStatus() != StatusPedido.Entregue)
            throw new IllegalArgumentException("So e possivel avaliar pedidos entregues.");
        if(gorjeta < 0.0)
            throw new IllegalArgumentException("Gorjeta invalida.");
        if(gorjeta > 0.0)
            debitar(gorjeta);

        p.getRestaurante().adicionarAvaliacao(estrelasRestaurante);
        if(m != null)
            m.adicionarAvaliacao(estrelasMotoboy);
            if(gorjeta > 0.0) m.registrarGorjeta(p.getCodigoEntrega(), gorjeta);

    }

    private static void exigirPositivo(double val, String msg) {
        if (val <= 0.0)
            throw new IllegalArgumentException(msg);
    }
}
