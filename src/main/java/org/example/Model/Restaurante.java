package org.example.Model;

import java.util.*;
import java.time.LocalDate;
import org.example.Controller.*;
import org.example.Interfaces.Avaliacoes;
import org.example.Validacao.ValidadorCpfCnpj;

public class Restaurante extends UsuarioComEndereco implements Avaliacoes {
    public static class Cupom{
        private final String codigo;
        private final double valorDesconto;
        private final LocalDate validade;

        public Cupom(String codigo, double valorDesconto, LocalDate validade){
            if(codigo == null || codigo.isBlank())
                throw new IllegalArgumentException("Codigo de cupom invalido.");
            if(valorDesconto <= 0.0)
                throw new IllegalArgumentException("Valor desconto invalido.");
            if(validade == null)
                throw new IllegalArgumentException("Validade invalida.");

            this.codigo = codigo.trim().toUpperCase();
            this.valorDesconto = valorDesconto;
            this.validade = validade;
        }

        public String getCodigo(){return codigo;}
        public double  getValorDesconto(){return valorDesconto;}
        public LocalDate getValidade(){return validade;}
        public boolean estaValido(){return !LocalDate.now().isAfter(validade);}
    }

    // attributes
    private String tipoComida;
    private String horarioFuncionamento;
    private boolean aberto; // estado do restaurante
    private int limitePedidos; // limite de pedidos que podem ser recebidos
    private final List<Item> cardapio; // itens vendidos
    private final List<Pedido> pedidosRecebidos; // pedidos recebidos a serem preparados e enviados
    private final Map<String, Cupom> cupons; // cupons de descontos
    private final List<Integer> avaliacoes; // avaliações dos clientes

    // methods
    public Restaurante(String nome, String email, String id, String senha, String tipoComida, ValidadorCpfCnpj  validadorId) {
        super(nome, email, id, senha, validadorId);
        this.aberto = false;
        this.horarioFuncionamento = "Não informado.";
        this.limitePedidos = Integer.MAX_VALUE;
        this.cardapio = new ArrayList<>();
        this.pedidosRecebidos = new ArrayList<>();
        this.cupons = new HashMap<>();
        this.avaliacoes = new ArrayList<>();
        setTipoComida(tipoComida);
    }

    public void setTipoComida(String tipoComida) {
        exibirTexto(tipoComida);
        this.tipoComida = tipoComida.trim();
    }

    public String getTipoComida() {
        return tipoComida;
    }

    public String getHorarioFuncionamento() {return horarioFuncionamento;}

    public void  setHorarioFuncionamento(String horarioFuncionamento) {
        exibirTexto(horarioFuncionamento);
        this.horarioFuncionamento = horarioFuncionamento.trim();
    }

    public boolean estaAberto() {
        return aberto;
    }

    public void abrir() {
        this.aberto = true;
    }

    public void fechar() {
        this.aberto = false;
    }

    public int getLimitePedidos() {return limitePedidos;}

    public void setLimitePedidos(int limitePedidos) {
        if(limitePedidos <= 0) throw  new IllegalArgumentException("Limite de pedidos invalido.");
        this.limitePedidos = limitePedidos;
    }

    public int contarPedidosEmAndamento(){
        int ativos = 0;
        for(Pedido pedido : pedidosRecebidos){
            StatusPedido s = pedido.getStatus();
            if (s == StatusPedido.Aguardando_Aceite || s == StatusPedido.Em_Preparo || s == StatusPedido.Em_Entrega)  ativos++;
        }
        return ativos;
    }

    public boolean podeReceberPedido(){
        return aberto && contarPedidosEmAndamento() < limitePedidos;
    }

    public void adicionarItemCardapio(Item item){
        if(item == null || item.getRestaurante() != this) throw new IllegalArgumentException("Item invalido para esse restaurante.");
        cardapio.add(item);
    }

    public boolean removerItemCardapio(Item item){
        return cardapio.remove(item);
    }

    public List<Item> getCardapio(){return Collections.unmodifiableList(cardapio);}

    public List<Item> pratosDoDia(){
        List<Item> destaques = new ArrayList<>();
        for(Item item : cardapio)
            if(item.isPratoDia()) destaques.add(item);
        return Collections.unmodifiableList(destaques);
    }

    // pedidos
    public void receberPedido(Pedido p){
        if(p == null )  throw new IllegalArgumentException("Pedido invalido.");
        if(p.getRestaurante() != this) throw new IllegalArgumentException("Pedido nao pertence ao restaurante.");
        if(!podeReceberPedido()) throw new IllegalStateException("Restaurante no momento não pode receber pedidos.");
        pedidosRecebidos.add(p);
    }

    public void aceitarPedido(Pedido p){
        validarPedido(p);
        if(p.getStatus() != StatusPedido.Aguardando_Aceite) throw new IllegalStateException("So pedidos aguardando o aceite podem ser aceitos.");
        p.setStatus(StatusPedido.Em_Preparo);
    }

    public void recusarPedido(Pedido p){
        validarPedido(p);
        if(p.getStatus() != StatusPedido.Aguardando_Aceite) throw new IllegalStateException("So pedidos aguardando o aceite podem ser aceitos.");
        p.setStatus(StatusPedido.Recusado);
        p.getCliente().estornar(p.valorTotal());
    }

    public List<Pedido> getPedidosRecebidos(){
        return Collections.unmodifiableList(pedidosRecebidos);
    }

    // cupons
    public void cadastrarCupom(String codigo, double val, LocalDate validade){
        Cupom c = new Cupom(codigo, val, validade);
        cupons.put(c.getCodigo(), c);
    }

    public double validarCupon(String codigo){
        if(codigo == null || codigo.isBlank()) throw new IllegalArgumentException("Cupom invalido.");

        Cupom c = cupons.get(codigo.trim().toUpperCase());
        if(c == null) throw new IllegalArgumentException("Cupom invalido.");
        if(!c.estaValido()) throw new IllegalStateException("Cupom fora da validade.");

        return c.getValorDesconto();
    }

    // Avaliação
    @Override
    public void adicionarAvaliacao(int estrelas){
        if(estrelas < 1 || estrelas > 5) throw new IllegalArgumentException("Avaliacao entre 1 e 5 estrelas.");
        avaliacoes.add(estrelas);
    }

    @Override
    public double getMediaAvaliacoes(){
        if(avaliacoes.isEmpty()) return 0.0;
        int soma = 0;
        for(int e : avaliacoes)
            soma += e;
        return (double) soma / avaliacoes.size();
    }

    // auxiliares
    private static void exibirTexto(String txt) {
        if (txt == null || txt.isBlank())
            throw new IllegalArgumentException("Tipo de comida invalida.");
    }

    private void validarPedido(Pedido p){
        if(p == null) throw new IllegalArgumentException("Pedido invalido.");
        if(!pedidosRecebidos.contains(p)) throw new IllegalArgumentException("Pedido não pertence ao restaurante.");
    }
}