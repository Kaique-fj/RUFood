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

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.util.Validador;
import java.io.Serializable;
import java.math.BigDecimal;

/** Item do cardápio de um restaurante, pertencente a uma seção e opcionalmente "prato do dia". */
public class ItemCardapio implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private String nome;
    private String descricao;
    private BigDecimal preco;
    private String secao;
    private boolean pratoDoDia;
    private boolean disponivel;

    public ItemCardapio(int id, String nome, String descricao, BigDecimal preco, String secao,
                        boolean pratoDoDia, boolean disponivel) throws ValidacaoException {
        this.id = id;
        editar(nome, descricao, preco, secao, pratoDoDia, disponivel);
    }

    /** Valida todos os campos antes de alterar qualquer um (evita estado parcial). */
    public final void editar(String nome, String descricao, BigDecimal preco, String secao,
                             boolean pratoDoDia, boolean disponivel) throws ValidacaoException {
        String n = Validador.nome("Nome do item", nome);
        String d = Validador.obrigatorio("Descrição", descricao);
        BigDecimal p = Validador.positivo("Preço", preco);
        String s = Validador.obrigatorio("Seção", secao);
        this.nome = n;
        this.descricao = d;
        this.preco = p;
        this.secao = s;
        this.pratoDoDia = pratoDoDia;
        this.disponivel = disponivel;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public String getSecao() {
        return secao;
    }

    public boolean isPratoDoDia() {
        return pratoDoDia;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    @Override
    public String toString() {
        return nome;
    }
}

