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
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import br.ufjf.rufood.exceptions.RegraNegocioException;
import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.interfaces.Avaliavel;
import br.ufjf.rufood.util.Validador;

public class Restaurante extends Usuario implements Avaliavel {
    private static final long serialVersionUID = 1L;

    /** Nome da seção de destaque exibida primeiro ao Cliente. */
    public static final String SECAO_DESTAQUE = "★ Pratos do dia";

    private String tipoComida;
    private String horario = "Não informado";
    private boolean aberto;
    private int limitePedidos = 10;
    private int proximoIdItem = 1;
    private final List<ItemCardapio> cardapio = new ArrayList<>();
    private final List<Cupom> cupons = new ArrayList<>();
    private final List<Avaliacao> avaliacoes = new ArrayList<>();

    public Restaurante(String nome, String email, String senha, String cnpj, Endereco endereco, String tipoComida)
            throws ValidacaoException {
        super(nome, email, senha, Validador.cnpj(cnpj), endereco);
        this.tipoComida = Validador.nome("Tipo de comida", tipoComida);
    }

    // ---- funcionamento ----

    /** Altera tipo de comida, horário (apenas informativo) e limite de pedidos em andamento. */
    public void configurar(String tipoComida, String horario, int limitePedidos) throws ValidacaoException {
        String t = Validador.nome("Tipo de comida", tipoComida);
        String h = Validador.obrigatorio("Horário de funcionamento", horario);
        int l = Validador.inteiroPositivo("Limite de pedidos", limitePedidos);
        this.tipoComida = t;
        this.horario = h;
        this.limitePedidos = l;
    }

    public void setAberto(boolean aberto) {
        this.aberto = aberto;
    }

    // ---- cardápio ----

    public ItemCardapio adicionarItem(String nome, String descricao, BigDecimal preco, String secao,
                                      boolean pratoDoDia, boolean disponivel) throws ValidacaoException {
        ItemCardapio item = new ItemCardapio(proximoIdItem, nome, descricao, preco, secao, pratoDoDia, disponivel);
        proximoIdItem++;
        cardapio.add(item);
        return item;
    }

    public void removerItem(ItemCardapio item) {
        cardapio.remove(item);
    }

    /**
     * Cardápio agrupado por seção. Os pratos do dia aparecem primeiro em uma
     * seção de destaque; as demais seções seguem em ordem alfabética.
     */
    public Map<String, List<ItemCardapio>> getCardapioPorSecao() {
        Map<String, List<ItemCardapio>> resultado = new LinkedHashMap<>();
        List<ItemCardapio> destaque = new ArrayList<>();
        Map<String, List<ItemCardapio>> secoes = new TreeMap<>();
        for (ItemCardapio i : cardapio) {
            if (i.isPratoDoDia()) {
                destaque.add(i);
            }
            secoes.computeIfAbsent(i.getSecao(), k -> new ArrayList<>()).add(i);
        }
        if (!destaque.isEmpty()) {
            resultado.put(SECAO_DESTAQUE, destaque);
        }
        resultado.putAll(secoes);
        return resultado;
    }

    public List<ItemCardapio> getCardapio() {
        return Collections.unmodifiableList(cardapio);
    }

    // ---- cupons ----

    public void adicionarCupom(Cupom cupom) throws RegraNegocioException {
        if (buscarCupom(cupom.getCodigo()) != null) {
            throw new RegraNegocioException("Já existe um cupom com o código " + cupom.getCodigo() + ".");
        }
        cupons.add(cupom);
    }

    /** Retorna o cupom do restaurante com o código dado, ou null. */
    public Cupom buscarCupom(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (Cupom c : cupons) {
            if (c.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return c;
            }
        }
        return null;
    }

    public List<Cupom> getCupons() {
        return Collections.unmodifiableList(cupons);
    }

    // ---- avaliações ----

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

    // ---- polimorfismo (Usuario) ----

    @Override
    protected String validarDocumento(String documento) throws ValidacaoException {
        return Validador.cnpj(documento);
    }

    @Override
    public String getPerfil() {
        return "Restaurante";
    }

    @Override
    public String getRotuloDocumento() {
        return "CNPJ";
    }

    @Override
    public boolean participaDe(Pedido pedido) {
        return pedido.getRestauranteId() == getId();
    }

    /** Aguarda ação do Restaurante: aceitar ou recusar um novo pedido. */
    @Override
    public boolean aguardaAcao(Pedido pedido) {
        return participaDe(pedido) && pedido.getSituacao() == SituacaoPedido.AGUARDANDO_ACEITE;
    }

    public String getTipoComida() {
        return tipoComida;
    }

    public String getHorario() {
        return horario;
    }

    public boolean isAberto() {
        return aberto;
    }

    public int getLimitePedidos() {
        return limitePedidos;
    }
}
