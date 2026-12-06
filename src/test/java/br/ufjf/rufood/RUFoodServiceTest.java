/*
 * RUFood - Trabalho Prático de Orientação a Objetos (DCC/UFJF)
 *
 * Autores (nome - matrícula):
 *   Rodrigo Mendonça Rizzo - 202665078A
 *   Ian Dolabela Mendonça - 202665237A
 *   Kaique Silveira da Silva - 202665043A
 *   Gabriel Paixão Troccoli - 202565143AB
 *   Arthur Von-Held - 202565006AB
 *   Guilherme Chicarelli Rodrigues - 202565037AB
 */
package br.ufjf.rufood;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.ufjf.rufood.exceptions.AutenticacaoException;
import br.ufjf.rufood.exceptions.CodigoEntregaInvalidoException;
import br.ufjf.rufood.exceptions.RegraNegocioException;
import br.ufjf.rufood.exceptions.SaldoInsuficienteException;
import br.ufjf.rufood.exceptions.TransicaoInvalidaException;
import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.Endereco;
import br.ufjf.rufood.model.ItemCardapio;
import br.ufjf.rufood.model.Motoboy;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.model.SituacaoPedido;
import br.ufjf.rufood.service.DadosIniciais;
import br.ufjf.rufood.service.RUFoodService;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


/** Testes das regras de negócio do serviço, sobre a base de demonstração. */
public class RUFoodServiceTest {
    private Path arquivo;
    private RUFoodService s;
    private Cliente ana;
    private Cliente bruno;
    private Restaurante pizzaria;
    private Motoboy carlos;
    private Motoboy dani;

    @BeforeEach
    public void preparar() throws Exception {
        arquivo = Files.createTempDirectory("rufood-teste").resolve("rufood.dat");
        RUFoodService inicial = new RUFoodService(arquivo);
        DadosIniciais.popular(inicial);
        s = new RUFoodService(arquivo); // recarrega do arquivo (testa a persistência)
        ana = (Cliente) s.autenticar("ana@rufood.com", "1234");
        bruno = (Cliente) s.autenticar("bruno@rufood.com", "1234");
        pizzaria = s.buscarRestaurantes("pizzaria").get(0);
        carlos = (Motoboy) s.autenticar("carlos@rufood.com", "1234");
        dani = (Motoboy) s.autenticar("dani@rufood.com", "1234");
    }

    private Map<ItemCardapio, Integer> carrinho(ItemCardapio item, int qtd) {
        Map<ItemCardapio, Integer> m = new LinkedHashMap<>();
        m.put(item, qtd);
        return m;
    }

    private ItemCardapio item(Restaurante r, boolean disponivel) {
        return r.getCardapio().stream().filter(i -> i.isDisponivel() == disponivel).findFirst().get();
    }

    private Pedido pedidoNaSituacao(SituacaoPedido situacao) {
        return s.listarPedidos(ana).stream().filter(p -> p.getSituacao() == situacao).findFirst().get();
    }

    // ---------- persistência e contas ----------

    @Test
    public void basePersistidaEhRecarregadaDoArquivo() {
        assertFalse(s.isBaseVazia());
        assertEquals(4, s.listarPedidos(ana).size());
    }

    @Test
    public void autenticacaoComSenhaErradaFalha() {
        assertThrows(AutenticacaoException.class, () -> s.autenticar("ana@rufood.com", "errada"));
        assertThrows(AutenticacaoException.class, () -> s.autenticar("nao@existe.com", "1234"));
    }

    @Test
    public void emailDuplicadoERecusadoEContaPodeSerEditadaERemovida() throws Exception {
        assertThrows(RegraNegocioException.class, () -> s.cadastrar(new Cliente("Outra Ana", "ana@rufood.com",
                "1234", "567.890.124-94", new Endereco("Rua", 1, 1))));
        s.editarConta(dani, "Daniela R.", "dani@rufood.com", "", "456.789.013-20", new Endereco("Rua Nova", 1, 2));
        assertEquals("Daniela R.", dani.getNome());
        assertThrows(RegraNegocioException.class,
                () -> s.editarConta(dani, "Daniela", "ana@rufood.com", "", "456.789.013-20", new Endereco("R", 1, 2)));
        assertEquals("Daniela R.", dani.getNome());
        s.removerConta(dani);
        assertFalse(s.buscarUsuario(dani.getId(), Motoboy.class).isPresent());
    }

    @Test
    public void naoRemoveContaComPedidosEmAndamento() {
        assertThrows(RegraNegocioException.class, () -> s.removerConta(carlos));
    }

    // ---------- pedido ----------

    @Test
    public void buscaDeRestaurantesPorNomeOuTipoSemAcento() {
        assertEquals(1, s.buscarRestaurantes("japon").size());
        assertEquals(1, s.buscarRestaurantes("KYOTO").size());
        assertEquals(3, s.buscarRestaurantes("").size());
    }

    @Test
    public void naoPedeItemIndisponivelNemEmRestauranteFechado() {
        assertThrows(RegraNegocioException.class, () -> s.orcar(ana, pizzaria, carrinho(item(pizzaria, false), 1), null));
        Restaurante ze = s.buscarRestaurantes("zé").get(0);
        assertFalse(ze.isAberto());
        assertEquals("Fechado", s.situacaoOperacional(ze));
        assertThrows(RegraNegocioException.class, () -> s.orcar(ana, ze, carrinho(ze.getCardapio().get(0), 1), null));
    }

    @Test
    public void quantidadeDeveSerPositiva() {
        assertThrows(ValidacaoException.class, () -> s.orcar(ana, pizzaria, carrinho(item(pizzaria, true), 0), null));
        assertThrows(ValidacaoException.class, () -> s.orcar(ana, pizzaria, new LinkedHashMap<>(), null));
    }

    @Test
    public void cupomSoValeNoRestauranteDeOrigemEDentroDaValidade() throws Exception {
        ItemCardapio it = item(pizzaria, true);
        assertThrows(RegraNegocioException.class, () -> s.orcar(ana, pizzaria, carrinho(it, 1), "KYOTO15"));
        assertThrows(RegraNegocioException.class, () -> s.orcar(ana, pizzaria, carrinho(it, 1), "NATAL20")); // vencido
        assertThrows(RegraNegocioException.class, () -> s.orcar(ana, pizzaria, carrinho(it, 1), "NAOEXISTE"));
        assertTrue(s.orcar(ana, pizzaria, carrinho(it, 1), "BELLA10").getDesconto().signum() > 0);
    }

    @Test
    public void orcamentoDiscriminaItensDescontoEFrete() throws Exception {
        ItemCardapio it = item(pizzaria, true);
        var o = s.orcar(ana, pizzaria, carrinho(it, 2), "PIZZA5");
        BigDecimal esperado = it.getPreco().multiply(new BigDecimal(2)).subtract(new BigDecimal("5.00")).add(o.getFrete());
        assertEquals(0, o.getTotal().compareTo(esperado));
        assertEquals(0, o.getFrete().compareTo(new BigDecimal("8.00"))); // 2 km: 5,00 + 2 x 1,50
    }

    @Test
    public void saldoInsuficienteNaoCriaPedidoNemAlteraSaldo() {
        BigDecimal antes = ana.getSaldo();
        int pedidosAntes = s.listarPedidos(ana).size();
        assertThrows(SaldoInsuficienteException.class,
                () -> s.realizarPedido(ana, pizzaria, carrinho(item(pizzaria, true), 1000), null));
        assertEquals(0, ana.getSaldo().compareTo(antes));
        assertEquals(pedidosAntes, s.listarPedidos(ana).size());
    }

    @Test
    public void limiteDePedidosBloqueiaNovosPedidos() throws Exception {
        ItemCardapio it = item(pizzaria, true);
        s.adicionarCredito(ana, new BigDecimal("1000"));
        while (s.aceitaPedidos(pizzaria)) {
            s.realizarPedido(ana, pizzaria, carrinho(it, 1), null);
        }
        assertEquals(pizzaria.getLimitePedidos(), s.contarEmAndamento(pizzaria));
        assertEquals("Limite de pedidos atingido", s.situacaoOperacional(pizzaria));
        assertThrows(RegraNegocioException.class, () -> s.orcar(ana, pizzaria, carrinho(it, 1), null));
    }

    @Test
    public void recusaDevolveOValorAoSaldo() throws Exception {
        BigDecimal antes = ana.getSaldo();
        Pedido p = s.realizarPedido(ana, pizzaria, carrinho(item(pizzaria, true), 1), null);
        assertTrue(ana.getSaldo().compareTo(antes) < 0);
        s.recusarPedido(pizzaria, p);
        assertEquals(SituacaoPedido.RECUSADO, p.getSituacao());
        assertEquals(0, ana.getSaldo().compareTo(antes));
        assertThrows(TransicaoInvalidaException.class, () -> s.aceitarPedido(pizzaria, p));
    }

    // ---------- situações, motoboy e entrega ----------

    @Test
    public void naoEncerraEntregaDePedidoQueNaoSaiuDoRestaurante() throws Exception {
        Pedido p = s.realizarPedido(ana, pizzaria, carrinho(item(pizzaria, true), 1), null);
        assertThrows(TransicaoInvalidaException.class, () -> p.concluir(p.getCodigoEntrega()));
        s.aceitarPedido(pizzaria, p);
        assertThrows(TransicaoInvalidaException.class, () -> p.concluir(p.getCodigoEntrega())); // ainda em preparo
        assertThrows(TransicaoInvalidaException.class, () -> p.iniciarEntrega()); // sem motoboy
    }

    @Test
    public void codigoDeEntregaErradoNaoEncerraACerto() throws Exception {
        Pedido p = s.listarPedidos(carlos).stream()
                .filter(x -> x.getSituacao() == SituacaoPedido.EM_ENTREGA).findFirst().get();
        String errado = p.getCodigoEntrega().equals("0000") ? "1111" : "0000";
        assertThrows(CodigoEntregaInvalidoException.class, () -> s.encerrarEntrega(carlos, p, errado));
        assertEquals(SituacaoPedido.EM_ENTREGA, p.getSituacao());
        s.encerrarEntrega(carlos, p, p.getCodigoEntrega());
        assertEquals(SituacaoPedido.ENTREGUE, p.getSituacao());
        assertNotNull(p.getEntregueEm());
    }

    @Test
    public void pedidoSoPodeSerAssumidoPorUmMotoboyEPreferenciasFiltram() throws Exception {
        List<Pedido> disponiveis = s.pedidosDisponiveis(carlos);
        assertEquals(1, disponiveis.size());
        assertTrue(s.pedidosDisponiveis(dani).isEmpty()); // frete mínimo de Dani (R$ 15) é maior
        Pedido p = disponiveis.get(0);
        s.assumirPedido(carlos, p);
        assertThrows(RegraNegocioException.class, () -> s.assumirPedido(carlos, p));
        assertThrows(RegraNegocioException.class, () -> s.assumirPedido(dani, p));
        assertTrue(s.pedidosDisponiveis(carlos).isEmpty());
    }

    // ---------- avaliação, gorjeta e extrato ----------

    @Test
    public void avaliaUmaVezComGorjetaEAtualizaMedias() throws Exception {
        Pedido p = s.listarPedidos(ana).stream()
                .filter(x -> x.getSituacao() == SituacaoPedido.ENTREGUE && !x.isAvaliado()).findFirst().get();
        final Pedido pedido = p;
        assertTrue(ana.aguardaAcao(pedido));
        assertThrows(ValidacaoException.class, () -> s.avaliarPedido(ana, pedido, 6, 5, null));
        BigDecimal antes = ana.getSaldo();
        s.avaliarPedido(ana, pedido, 4, 5, new BigDecimal("2.00"));
        assertEquals(0, ana.getSaldo().compareTo(antes.subtract(new BigDecimal("2.00"))));
        assertFalse(ana.aguardaAcao(pedido));
        assertThrows(RegraNegocioException.class, () -> s.avaliarPedido(ana, pedido, 4, 5, null));
        assertTrue(carlos.getMedia() > 0);
    }

    @Test
    public void naoAvaliaPedidoQueNaoFoiEntregue() {
        Pedido emPreparo = pedidoNaSituacao(SituacaoPedido.EM_PREPARO);
        assertThrows(RegraNegocioException.class, () -> s.avaliarPedido(ana, emPreparo, 5, 5, null));
    }

    @Test
    public void extratoSomaFreteEGorjetaPorDia() {
        assertFalse(s.extrato(carlos).isEmpty());
        BigDecimal total = BigDecimal.ZERO;
        for (Pedido p : s.extrato(carlos)) {
            total = total.add(p.getFrete()).add(p.getGorjeta());
        }
        BigDecimal somaDias = BigDecimal.ZERO;
        for (BigDecimal v : s.ganhoPorDia(carlos).values()) {
            somaDias = somaDias.add(v);
        }
        assertEquals(0, total.compareTo(somaDias));
    }

    // ---------- ordem da lista ----------

    @Test
    public void pedidosQueAguardamAcaoApareceremPrimeiro() {
        List<Pedido> lista = s.listarPedidos(ana);
        assertTrue(ana.aguardaAcao(lista.get(0)));
        assertTrue(s.contarAguardandoAcao(ana) >= 1);
        assertEquals(1, s.contarAguardandoAcao(s.buscarRestaurantes("kyoto").get(0)));
    }
}

