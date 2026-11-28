package org.example.Controller;

import java.util.*;
import org.example.Model.Cliente;
import org.example.Exceptions.ClienteSemEnderecoException;

public class Pedido {
    // attributes
    private Cliente cliente;
    private List<Item> itens;
    private Endereco entrega;

    // methods
    public Pedido(Cliente cliente){
        if(cliente == null)
            throw new IllegalArgumentException("Cliente Invalido.");
        if(cliente.getEndereco() == null)
            throw new ClienteSemEnderecoException(cliente.getNome());

        this.cliente = cliente;
        this.itens = new ArrayList<>();
        this.entrega = cliente.getEndereco();
    }

    public void adicionarItem(Item item){
        if(item == null)
            throw new IllegalArgumentException("Erro: item invalido.");

        itens.add(item);
    }

    public void removerItem(Item item){
        itens.remove(item);
    }

    public Cliente getCliente(){
        return cliente;
    }

    public Endereco getEnderecoEntrega(){
        return entrega;
    }

    public List<Item> getList(){
        return Collections.unmodifiableList(itens);
    }

    public double calcularSubtotal(){
        double subTotal = 0.0;
        for(Item i : itens)
            subTotal += i.getValor();
        return subTotal;
    }

    public double valorTotal(){
        return calcularSubtotal();
    }
}
