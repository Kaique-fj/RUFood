package org.example.Controller;

import java.util.*;

import org.example.Exceptions.RestauranteSemEnderecoException;
import org.example.Model.Cliente;
import org.example.Model.Restaurante;
import org.example.Exceptions.ClienteSemEnderecoException;

public class Pedido {
    // attributes
    private final Cliente cliente; // o cliente associado ao pedido não pode ser alterado
    private final Restaurante restaurante;
    private final Endereco entrega;
    private final Map<Item, Integer> itensQuantidade;
    private final String codigoEntrega;
    private StatusPedido status;
    private double desconto;

    // methods
    public Pedido(Cliente cliente, Restaurante restaurante){
        if(cliente == null)
            throw new IllegalArgumentException("Cliente Invalido.");
        if(restaurante == null)
            throw new IllegalArgumentException("Restaurante Invalido.");
        if(cliente.getEndereco() == null)
            throw new ClienteSemEnderecoException(cliente.getNome());
        if(restaurante.getEndereco() == null)
            throw new RestauranteSemEnderecoException(restaurante.getNome());

        this.cliente = cliente;
        this.restaurante = restaurante;
        this.entrega = cliente.getEndereco();
        this.itensQuantidade = new HashMap<>();
        this.codigoEntrega = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        this.status = StatusPedido.Aguardando_Aceite;
        this.desconto = 0.0;
    }

    public void adicionarItem(Item item, int qtd){
        if(item == null)
            throw new IllegalArgumentException("Item invalido.");
        if(!item.isDisponivel())
            throw new IllegalArgumentException("Item indisponivel no cardapio.");
        if(qtd <= 0)
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");

        itensQuantidade.merge(item, qtd, Integer::sum);
    }

    public void removerItem(Item item){
        itensQuantidade.remove(item);
    }

    public Cliente getCliente(){
        return cliente;
    }

    public Restaurante getRestaurante(){return restaurante;}

    public Endereco getEnderecoEntrega(){
        return entrega;
    }

    public Map<Item, Integer> getMap(){
        return Collections.unmodifiableMap(itensQuantidade);
    }

    public StatusPedido getStatus(){return status;}

    public void setStatus(StatusPedido status){
        if(status == null)
            throw new IllegalArgumentException("Status Invalido.");
        this.status = status;
    }

    public String getCodigoEntrega(){return codigoEntrega;}

    public void aplicarDesconto(double desconto){
        if(desconto < 0.0)
            throw new IllegalArgumentException("Desconto Invalido.");
        this.desconto = desconto;
    }

    public double getDesconto(){return desconto;}

    public int getVolume(){
        int total = 0;
        for(int qtd : itensQuantidade.values())
            total += qtd;
        return total;
    }

    public double calcularDistancia(){
        Endereco origem = restaurante.getEndereco();
        double dx = Math.abs(origem.getX() -entrega.getX());
        double dy = Math.abs(origem.getY() -entrega.getY());
        return dx + dy;
    }

    public double calcularFrete(){
        return 5.0 + (1.5 * calcularDistancia());
    }

    public double calcularSubtotal(){
        double subTotal = 0.0;
        for(Item i : itensQuantidade.keySet()) {
            int qtd = itensQuantidade.get(i);
            subTotal += i.getValor() * qtd;
        }
        return subTotal;
    }

    public double valorTotal(){
        double subtotalComDesconto = Math.max(0.0, calcularSubtotal() - desconto);
        return subtotalComDesconto + calcularFrete();
    }
}
