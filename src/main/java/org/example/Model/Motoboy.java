// Autor: Ian - Matricula: 202665043A
package org.example.Model;

import java.util.*;

import org.example.Interfaces.Avaliacoes;
import org.example.Validacao.ValidadorCpfCnpj;

/**
 * Usuario que faz as entregas. Herda de Usuario (nome, email, id, senha).
 * Nao estende UsuarioComEndereco porque o enunciado nao pede endereco
 * para o motoboy. Implementa Avaliacoes, assim como o Restaurante.
 */
public class Motoboy extends Usuario implements Avaliacoes {
    // attributes
    private boolean disponivel;
    private double freteMinimo;   // menor frete que ele aceita (R$)
    private int volumeMaximo;     // maior volume (qtd. de itens) que ele carrega
    private final List<RegistroEntrega> extrato;
    private final List<Integer> avaliacoes; // estrelas dadas pelos clientes

    // methods
    public Motoboy(String nome, String email, String id, String senha, ValidadorCpfCnpj validadorId) {
        super(nome, email, id, senha, validadorId);
        this.disponivel = false;     // comeca indisponivel
        this.freteMinimo = 0.0;
        this.volumeMaximo = Integer.MAX_VALUE; // sem limite ate configurar
        this.extrato = new ArrayList<>();
        this.avaliacoes = new ArrayList<>();
    }

    // ----- disponibilidade e preferencias -----
    public boolean estaDisponivel() {
        return disponivel;
    }

    public void ficarDisponivel() {
        this.disponivel = true;
    }

    public void ficarIndisponivel() {
        this.disponivel = false;
    }

    public double getFreteMinimo() {
        return freteMinimo;
    }

    public void setFreteMinimo(double freteMinimo) {
        if (freteMinimo < 0.0)
            throw new IllegalArgumentException("Frete minimo invalido.");
        this.freteMinimo = freteMinimo;
    }

    public int getVolumeMaximo() {
        return volumeMaximo;
    }

    public void setVolumeMaximo(int volumeMaximo) {
        if (volumeMaximo <= 0)
            throw new IllegalArgumentException("Volume maximo deve ser positivo.");
        this.volumeMaximo = volumeMaximo;
    }

    /**
     * Um pedido e compativel se o motoboy esta disponivel, o frete atinge o
     * minimo dele e o volume do pedido cabe no maximo que ele aceita.
     */
    public boolean aceitaEntrega(double frete, int volume) {
        return disponivel && frete >= freteMinimo && volume <= volumeMaximo;
    }

    // ----- extrato -----
    public void registrarEntrega(RegistroEntrega registro) {
        if (registro == null)
            throw new IllegalArgumentException("Registro invalido.");
        extrato.add(registro);
    }

    /** Acrescenta a gorjeta a uma entrega ja registrada no extrato. */
    public void registrarGorjeta(String codigoPedido, double gorjeta) {
        for (RegistroEntrega r : extrato) {
            if (r.getCodigoPedido().equals(codigoPedido)) {
                r.adicionarGorjeta(gorjeta);
                return;
            }
        }
        throw new IllegalArgumentException("Entrega nao encontrada no extrato: " + codigoPedido);
    }

    /** Lista somente leitura: quem recebe nao consegue alterar o historico. */
    public List<RegistroEntrega> getExtrato() {
        return Collections.unmodifiableList(extrato);
    }

    public double calcularGanhoTotal() {
        double total = 0.0;
        for (RegistroEntrega r : extrato)
            total += r.getTotal();
        return total;
    }

    // ----- avaliacoes (interface Avaliacoes) -----
    @Override
    public void adicionarAvaliacao(int estrelas) {
        if (estrelas < 1 || estrelas > 5)
            throw new IllegalArgumentException("Avaliacao entre 1 e 5 estrelas.");
        avaliacoes.add(estrelas);
    }

    @Override
    public double getMediaAvaliacoes() {
        if (avaliacoes.isEmpty())
            return 0.0;
        int soma = 0;
        for (int e : avaliacoes)
            soma += e;
        return (double) soma / avaliacoes.size();
    }
}
