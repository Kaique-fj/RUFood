/*
 * RUFood - Trabalho Prático de Orientação a Objetos (DCC/UFJF)
 *
 * Autores (nome - matrícula):
 *   Arthur Von-Held - 202565006AB
 *   Gabriel Paixão Troccoli - 202565143AB
 *   Guilherme Chicarelli Rodrigues - 202565037AB
 *   Ian Dolabela Mendonça - 202665237A
 *   Kaique Silveira da Silva - 202665043A
 *   Rodrigo Mendonça Rizzo - 202665078A
 */

package br.ufjf.rufood.model;

import br.ufjf.rufood.interfaces.Entidade;
import br.ufjf.rufood.exceptions.CodigoEntregaInvalidoException;
import br.ufjf.rufood.exceptions.TransicaoInvalidaException;
import br.ufjf.rufood.util.Texto;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pedido feito por um Cliente a um Restaurante.
 * As mudanças de situação só ocorrem pelos métodos {@link #aceitar()},
 * {@link #recusar()}, {@link #iniciarEntrega()} e {@link #concluir(String)}.
 */

public class Pedido implements Entidade, Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private final int clienteId;
    private final String clienteNome;
    private final int restauranteId;
    private final String restauranteNome;
    private Integer motoboyId;
    private String motoboyNome;
    private final List<ItemPedido> itens;
    private final BigDecimal subtotal;
    private final BigDecimal desconto;
    private final BigDecimal frete;
    private final String codigoCupom;
    private final int distanciaKm;
    private final Endereco enderecoRetirada;
    private final Endereco enderecoEntrega;
    private final String codigoEntrega;
    private final LocalDateTime criadoEm;
    private LocalDateTime entregueEm;
    private SituacaoPedido situacao = SituacaoPedido.AGUARDANDO_ACEITE;
    private boolean avaliado;
    private BigDecimal gorjeta = BigDecimal.ZERO;
    private int notaRestaurante;
    private int notaMotoboy;


public Pedido(Cliente cliente, Restaurante restaurante, Orcamento orcamento, String codigoEntrega) {
        this.clienteId = cliente.getId();
        this.clienteNome = cliente.getNome();
        this.restauranteId = restaurante.getId();
        this.restauranteNome = restaurante.getNome();
        this.itens = new ArrayList<>(orcamento.getItens());
        this.subtotal = orcamento.getSubtotal();
        this.desconto = orcamento.getDesconto();
        this.frete = orcamento.getFrete();
        this.codigoCupom = orcamento.getCodigoCupom();
        this.distanciaKm = orcamento.getDistanciaKm();
        this.enderecoRetirada = restaurante.getEndereco();
        this.enderecoEntrega = cliente.getEndereco();
        this.codigoEntrega = codigoEntrega;
        this.criadoEm = LocalDateTime.now();
    }

    private void mudarPara(SituacaoPedido destino) throws TransicaoInvalidaException {
        if (!situacao.podeIrPara(destino)) {
            throw new TransicaoInvalidaException("Mudança inválida: o pedido está \"" + situacao
                    + "\" e não pode ir para \"" + destino + "\".");
        }
        situacao = destino;
    }

    public void aceitar() throws TransicaoInvalidaException {
        mudarPara(SituacaoPedido.EM_PREPARO);
    }

    public void recusar() throws TransicaoInvalidaException {
        mudarPara(SituacaoPedido.RECUSADO);
    }

    /** O Motoboy retirou o pedido no restaurante. Exige entregador definido. */
    public void iniciarEntrega() throws TransicaoInvalidaException {
        if (motoboyId == null) {
            throw new TransicaoInvalidaException("O pedido ainda não tem Motoboy.");
        }
        mudarPara(SituacaoPedido.EM_ENTREGA);
    }

    /** Encerra a entrega se o código informado for o do pedido. */
    public void concluir(String codigoInformado) throws TransicaoInvalidaException, CodigoEntregaInvalidoException {
        if (!situacao.podeIrPara(SituacaoPedido.ENTREGUE)) {
            throw new TransicaoInvalidaException("Só é possível encerrar a entrega de um pedido \"Em entrega\""
                    + " (situação atual: \"" + situacao + "\").");
        }
        if (codigoInformado == null || !codigoEntrega.equals(codigoInformado.trim())) {
            throw new CodigoEntregaInvalidoException("Código de entrega incorreto. A entrega não foi encerrada.");
        }
        situacao = SituacaoPedido.ENTREGUE;
        entregueEm = LocalDateTime.now();
    }

    public void atribuirMotoboy(Motoboy motoboy) {
        this.motoboyId = motoboy.getId();
        this.motoboyNome = motoboy.getNome();
    }

    public void registrarAvaliacao(int notaRestaurante, int notaMotoboy, BigDecimal gorjeta) {
        this.notaRestaurante = notaRestaurante;
        this.notaMotoboy = notaMotoboy;
        this.gorjeta = gorjeta;
        this.avaliado = true;
    }

    public BigDecimal getTotal() {
        return subtotal.subtract(desconto).add(frete);
    }

    public int getVolume() {
        int v = 0;
        for (ItemPedido i : itens) {
            v += i.getQuantidade();
        }
        return v;
    }

    public String detalhes(boolean mostrarCodigo) {
        StringBuilder sb = new StringBuilder();
        sb.append("Pedido #").append(id).append(" — ").append(situacao).append('\n');
        sb.append("Feito em: ").append(criadoEm.format(Texto.DATA_HORA)).append('\n');
        sb.append("Cliente: ").append(clienteNome).append('\n');
        sb.append("Restaurante: ").append(restauranteNome).append('\n');
        sb.append("Motoboy: ").append(motoboyNome == null ? "(ainda sem entregador)" : motoboyNome).append("\n\n");
        for (ItemPedido i : itens) {
            sb.append(i.getQuantidade()).append("x ").append(i.getNome()).append(" — ")
                    .append(Texto.moeda(i.getSubtotal())).append('\n');
        }
        sb.append("\nItens: ").append(Texto.moeda(subtotal));
        sb.append("\nDesconto").append(codigoCupom == null ? "" : " (" + codigoCupom + ")")
                .append(": -").append(Texto.moeda(desconto));
        sb.append("\nFrete: ").append(Texto.moeda(frete));
        sb.append("\nTOTAL: ").append(Texto.moeda(getTotal()));
        sb.append("\n\nRetirada: ").append(enderecoRetirada);
        sb.append("\nEntrega: ").append(enderecoEntrega);
        sb.append("\nDistância: ").append(distanciaKm).append(" km — Volume: ").append(getVolume()).append(" item(ns)");
        if (mostrarCodigo && situacao.isEmAndamento() && situacao != SituacaoPedido.AGUARDANDO_ACEITE) {
            sb.append("\n\nCódigo de entrega (informe ao Motoboy): ").append(codigoEntrega);
        }
        if (avaliado) {
            sb.append("\n\nAvaliação: restaurante ").append(notaRestaurante).append("★, motoboy ")
                    .append(notaMotoboy).append("★, gorjeta ").append(Texto.moeda(gorjeta));
        }
        return sb.toString();
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getClienteId() {
        return clienteId;
    }

    public String getClienteNome() {
        return clienteNome;
    }

    public int getRestauranteId() {
        return restauranteId;
    }

    public String getRestauranteNome() {
        return restauranteNome;
    }

    public Integer getMotoboyId() {
        return motoboyId;
    }

    public String getMotoboyNome() {
        return motoboyNome;
    }

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }

    public BigDecimal getFrete() {
        return frete;
    }

    public int getDistanciaKm() {
        return distanciaKm;
    }

    public Endereco getEnderecoRetirada() {
        return enderecoRetirada;
    }

    public Endereco getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public String getCodigoEntrega() {
        return codigoEntrega;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getEntregueEm() {
        return entregueEm;
    }

    public SituacaoPedido getSituacao() {
        return situacao;
    }

    public boolean isAvaliado() {
        return avaliado;
    }

    public BigDecimal getGorjeta() {
        return gorjeta;
    }
}