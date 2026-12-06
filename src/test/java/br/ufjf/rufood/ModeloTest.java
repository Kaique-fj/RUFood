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

package br.ufjf.rufood;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.ufjf.rufood.exceptions.SaldoInsuficienteException;
import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Testes das regras próprias das entidades do modelo. */
public class ModeloTest {

    private Cliente cliente() throws Exception {
        return new Cliente("Ana Souza", "ana@x.com", "1234", "529.982.247-25", new Endereco("Rua A", 1, 1));
    }

    @Test
    public void freteDoExemploDoEnunciado() throws Exception {
        Endereco restaurante = new Endereco("Restaurante", 2, 3);
        Endereco entrega = new Endereco("Entrega", 5, 1);
        int km = restaurante.distanciaPara(entrega);
        assertEquals(5, km);
        assertEquals(0, new FreteSimples().calcular(km).compareTo(new BigDecimal("12.50")));
    }

    @Test
    public void transicoesDeSituacaoValidasEInvalidas() {
        assertTrue(SituacaoPedido.AGUARDANDO_ACEITE.podeIrPara(SituacaoPedido.EM_PREPARO));
        assertTrue(SituacaoPedido.AGUARDANDO_ACEITE.podeIrPara(SituacaoPedido.RECUSADO));
        assertTrue(SituacaoPedido.EM_PREPARO.podeIrPara(SituacaoPedido.EM_ENTREGA));
        assertTrue(SituacaoPedido.EM_ENTREGA.podeIrPara(SituacaoPedido.ENTREGUE));
        assertFalse(SituacaoPedido.AGUARDANDO_ACEITE.podeIrPara(SituacaoPedido.ENTREGUE));
        assertFalse(SituacaoPedido.EM_PREPARO.podeIrPara(SituacaoPedido.ENTREGUE));
        assertFalse(SituacaoPedido.EM_PREPARO.podeIrPara(SituacaoPedido.RECUSADO));
        assertFalse(SituacaoPedido.ENTREGUE.podeIrPara(SituacaoPedido.EM_PREPARO));
        assertFalse(SituacaoPedido.RECUSADO.podeIrPara(SituacaoPedido.EM_PREPARO));
        assertTrue(SituacaoPedido.EM_PREPARO.isEmAndamento());
        assertFalse(SituacaoPedido.ENTREGUE.isEmAndamento());
        assertFalse(SituacaoPedido.RECUSADO.isEmAndamento());
    }

    @Test
    public void cupomFixoEPercentual() throws Exception {
        LocalDate amanha = LocalDate.now().plusDays(1);
        CupomPercentual dez = new CupomPercentual("dez", new BigDecimal("10"), amanha);
        assertEquals("DEZ", dez.getCodigo());
        assertEquals(0, dez.calcularDesconto(new BigDecimal("80.00")).compareTo(new BigDecimal("8.00")));
        CupomFixo cinco = new CupomFixo("CINCO", new BigDecimal("5.00"), amanha);
        assertEquals(0, cinco.calcularDesconto(new BigDecimal("80.00")).compareTo(new BigDecimal("5.00")));
        // o desconto nunca passa do valor dos itens
        assertEquals(0, cinco.calcularDesconto(new BigDecimal("3.00")).compareTo(new BigDecimal("3.00")));
        assertThrows(ValidacaoException.class, () -> new CupomPercentual("X", new BigDecimal("101"), amanha));
        assertThrows(ValidacaoException.class, () -> new CupomFixo("X", BigDecimal.ZERO, amanha));
        assertThrows(ValidacaoException.class, () -> new CupomFixo("COM ESPACO", BigDecimal.ONE, amanha));
    }

    @Test
    public void cupomVencidoPodeSerCadastradoMasNaoEhValido() throws Exception {
        CupomFixo vencido = new CupomFixo("VELHO", new BigDecimal("5"), LocalDate.now().minusDays(1));
        assertFalse(vencido.estaValido(LocalDate.now()));
        assertTrue(vencido.estaValido(LocalDate.now().minusDays(1)));
    }

    @Test
    public void clienteDebitaEEstornaSaldo() throws Exception {
        Cliente c = cliente();
        c.creditar(new BigDecimal("50.00"));
        c.debitar(new BigDecimal("20.00"));
        assertEquals(0, c.getSaldo().compareTo(new BigDecimal("30.00")));
        assertThrows(SaldoInsuficienteException.class, () -> c.debitar(new BigDecimal("30.01")));
        assertEquals(0, c.getSaldo().compareTo(new BigDecimal("30.00")));
        c.estornar(new BigDecimal("20.00"));
        assertEquals(0, c.getSaldo().compareTo(new BigDecimal("50.00")));
        assertThrows(ValidacaoException.class, () -> c.creditar(BigDecimal.ZERO));
    }

    @Test
    public void senhaEhGuardadaComHashEAutenticaCorretamente() throws Exception {
        Cliente c = cliente();
        assertTrue(c.autentica("ana@x.com", "1234"));
        assertTrue(c.autentica(" ANA@x.com ", "1234"));
        assertFalse(c.autentica("ana@x.com", "12345"));
        assertFalse(c.autentica("outra@x.com", "1234"));
        assertFalse(c.autentica("ana@x.com", null));
    }

    @Test
    public void editarContaValidaTudoAntesDeAlterarEMantemSenhaEmBranco() throws Exception {
        Cliente c = cliente();
        Endereco novo = new Endereco("Rua B", 4, 4);
        // erro de validação (CPF inválido): nada pode mudar
        assertThrows(ValidacaoException.class, () -> c.editar("Novo Nome", "novo@x.com", "9999", "111.111.111-11", novo));
        assertEquals("Ana Souza", c.getNome());
        assertTrue(c.autentica("ana@x.com", "1234"));
        // sucesso com senha em branco: mantém a senha atual
        c.editar("Novo Nome", "novo@x.com", "", "529.982.247-25", novo);
        assertEquals("Novo Nome", c.getNome());
        assertTrue(c.autentica("novo@x.com", "1234"));
        // sucesso trocando a senha
        c.editar("Novo Nome", "novo@x.com", "abcd", "529.982.247-25", novo);
        assertTrue(c.autentica("novo@x.com", "abcd"));
        assertFalse(c.autentica("novo@x.com", "1234"));
    }

    @Test
    public void restauranteValidaItensEAgrupaPorSecao() throws Exception {
        Restaurante r = new Restaurante("Pizzaria", "p@x.com", "1234", "11.222.333/0001-81",
                new Endereco("Rua P", 0, 0), "Pizza");
        r.adicionarItem("Margherita", "Molho e queijo", new BigDecimal("40"), "Pizzas", true, true);
        r.adicionarItem("Coca", "Lata", new BigDecimal("6"), "Bebidas", false, true);
        assertThrows(ValidacaoException.class,
                () -> r.adicionarItem("X", "desc", new BigDecimal("1"), "Pizzas", false, true)); // nome curto
        assertThrows(ValidacaoException.class,
                () -> r.adicionarItem("Item", "desc", BigDecimal.ZERO, "Pizzas", false, true)); // preço zero
        assertThrows(ValidacaoException.class,
                () -> r.adicionarItem("Item", "", new BigDecimal("1"), "Pizzas", false, true)); // descrição vazia
        assertEquals(2, r.getCardapio().size());
        String primeira = r.getCardapioPorSecao().keySet().iterator().next();
        assertEquals(Restaurante.SECAO_DESTAQUE, primeira); // pratos do dia primeiro
    }

    @Test
    public void mediaDeAvaliacoes() throws Exception {
        Restaurante r = new Restaurante("Pizzaria", "p@x.com", "1234", "11.222.333/0001-81",
                new Endereco("Rua P", 0, 0), "Pizza");
        assertEquals(0.0, r.getMedia(), 0.0001);
        r.adicionarAvaliacao(new Avaliacao(1, 5));
        r.adicionarAvaliacao(new Avaliacao(2, 4));
        assertEquals(4.5, r.getMedia(), 0.0001);
        assertThrows(ValidacaoException.class, () -> new Avaliacao(3, 6));
    }
}
