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

import java.math.BigDecimal;
import java.util.*;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.interfaces.Avaliavel;
import br.ufjf.rufood.util.Validador;

/** Usuário que realiza as entregas. Define disponibilidade, frete mínimo e volume máximo aceitos. */
public class Motoboy extends Usuario implements Avaliavel {
    private static final long serialVersionUID = 1L;

    private boolean disponivel;
    private BigDecimal freteMinimo = new BigDecimal("0.00");
    private int volumeMaximo = 10;
    private final List<Avaliacao> avaliacoes = new ArrayList<>();

    public Motoboy(String nome, String email, String senha, String cpf, Endereco endereco)
            throws ValidacaoException {
        super(nome, email, senha, Validador.cpf(cpf), endereco);
    }

    /** Define as preferências validando antes de alterar. */
    public void configurar(boolean disponivel, BigDecimal freteMinimo, int volumeMaximo) throws ValidacaoException {
        BigDecimal f = Validador.naoNegativo("Frete mínimo", freteMinimo);
        int v = Validador.inteiroPositivo("Volume máximo", volumeMaximo);
        this.disponivel = disponivel;
        this.freteMinimo = f;
        this.volumeMaximo = v;
    }

    /** O pedido é compatível com as preferências deste motoboy? */
    public boolean aceita(Pedido pedido) {
        return disponivel
                && pedido.getFrete().compareTo(freteMinimo) >= 0
                && pedido.getVolume() <= volumeMaximo;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public BigDecimal getFreteMinimo() {
        return freteMinimo;
    }

    public int getVolumeMaximo() {
        return volumeMaximo;
    }

    @Override
    public List<Avaliacao> getAvaliacoes() {
        return Collections.unmodifiableList(avaliacoes);
    }

    @Override
    public void adicionarAvaliacao(Avaliacao avaliacao) {
        avaliacoes.add(avaliacao);
    }

    @Override
    public String getNomeExibicao() {
        return getNome() + " — " + getMediaFormatada();
    }

    @Override
    protected String validarDocumento(String documento) throws ValidacaoException {
        return Validador.cpf(documento);
    }

    @Override
    public String getPerfil() {
        return "Motoboy";
    }

    @Override
    public String getRotuloDocumento() {
        return "CPF";
    }

    @Override
    public boolean participaDe(Pedido pedido) {
        return Objects.equals(pedido.getMotoboyId(), getId());
    }

    /** Aguarda ação do Motoboy: retirar (Em preparo) ou encerrar (Em entrega) um pedido seu. */
    @Override
    public boolean aguardaAcao(Pedido pedido) {
        return participaDe(pedido) && (pedido.getSituacao() == SituacaoPedido.EM_PREPARO
                || pedido.getSituacao() == SituacaoPedido.EM_ENTREGA);
    }
}
