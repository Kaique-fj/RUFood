package org.example.Controller;

import java.time.LocalDate;
import java.util.*;

import org.example.Exceptions.CupomInvalidoException;
import org.example.Exceptions.RestauranteSemEnderecoException;
import org.example.Interfaces.Cupom;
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
    private Cupom cupom; // o desconto e calculado a partir dele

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
        this.itensQuantidade = new LinkedHashMap<>();
        this.codigoEntrega = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        this.status = StatusPedido.Aguardando_Aceite;
    }

    public void adicionarItem(Item item, int qtd){
        if(item == null)
            throw new IllegalArgumentException("Item invalido.");
        if(!item.isDisponivel())
            throw new IllegalArgumentException("Item indisponivel no cardapio.");
        if(qtd <= 0)
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        if(item.getRestaurante() != restaurante)
            throw new IllegalArgumentException("Item pertence a outro restaurante.");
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

    public void avancaStatus(){
        if(status == null)
            throw new IllegalStateException("Status do pedido invalido.");
        if(status == StatusPedido.Entregue || status == StatusPedido.Recusado || status == StatusPedido.Cancelado)
            throw new IllegalStateException("Status do pedido nao pode ser alterado.");
        switch (status){
            case Em_Entrega -> status = StatusPedido.Entregue;
            case Em_Preparo -> status = StatusPedido.Em_Entrega;
            case Aguardando_Aceite -> status = StatusPedido.Em_Preparo;
            default -> throw new IllegalStateException("Pedido em estado invalido.");
        }
    }

    public void recusaPedido(){
        switch (status){
            case Aguardando_Aceite -> status = StatusPedido.Recusado;
            case Em_Preparo, Em_Entrega -> status = StatusPedido.Cancelado;
            default -> throw new IllegalStateException("Pedido já foi concluído, recusado ou cancelado");
        }
    }

    public String getCodigoEntrega(){return codigoEntrega;}

    public void aplicarCupom(String codigo){
        aplicarCupom(restaurante.buscarCupom(codigo));
    }

    public void aplicarCupom(Cupom cupom){
        if(cupom == null)
            throw new IllegalArgumentException("Cupom invalido.");
        if(!cupom.valeParaRestaurante(restaurante))
            throw new CupomInvalidoException("pertence a outro restaurante.");
        if(!cupom.estaValido(LocalDate.now()))
            throw new CupomInvalidoException("vencido em " + cupom.getDataValidade() + ".");
        this.cupom = cupom;
    }

    public void removerCupom(){
        this.cupom = null;
    }

    public Cupom getCupom(){return cupom;}

    // recalculado a cada chamada: acompanha mudancas nos itens do pedido
    public double getDesconto(){
        double subtotal = calcularSubtotal();
        if(cupom == null || subtotal <= 0.0)
            return 0.0;
        return cupom.calcularDesconto(subtotal);
    }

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
        return Math.max(0.0, calcularSubtotal() - getDesconto()) + calcularFrete();
    }
}
