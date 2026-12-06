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
<<<<<<< HEAD
=======

>>>>>>> b352b8162c64ef56a76d7a27ffabdbfefbcdb209
package br.ufjf.rufood.service;

import br.ufjf.rufood.exceptions.RUFoodException;
import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.CupomFixo;
import br.ufjf.rufood.model.CupomPercentual;
import br.ufjf.rufood.model.Endereco;
import br.ufjf.rufood.model.ItemCardapio;
import br.ufjf.rufood.model.Motoboy;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Restaurante;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gera a base de demonstração: usuários dos três perfis, restaurantes com cardápio e
 * cupons e pedidos em todas as situações. Tudo é criado pelos mesmos métodos do
 * serviço usados pela interface, portanto respeita as regras de negócio.
 * Senha de todos os usuários de exemplo: 1234.
 */
public final class DadosIniciais {
    private DadosIniciais() {
    }

    private static BigDecimal v(String valor) {
        return new BigDecimal(valor);
    }

    public static void popular(RUFoodService s) throws RUFoodException {
        LocalDate validade = LocalDate.now().plusYears(1);

        // ---- clientes ----
        Cliente ana = (Cliente) s.cadastrar(new Cliente("Ana Souza", "ana@rufood.com", "1234", "123.456.780-62",
                new Endereco("Rua das Flores, 100", 3, 4)));
        Cliente bruno = (Cliente) s.cadastrar(new Cliente("Bruno Lima", "bruno@rufood.com", "1234",
                "234.567.891-73", new Endereco("Av. Brasil, 250", 8, 2)));
        s.adicionarCredito(ana, v("500.00"));
        s.adicionarCredito(bruno, v("400.00"));

        // ---- restaurantes ----
        Restaurante pizzaria = (Restaurante) s.cadastrar(new Restaurante("Pizzaria Bella Massa",
                "pizzaria@rufood.com", "1234", "11.222.333/0001-81", new Endereco("Rua Itália, 10", 2, 3),
                "Pizza"));
        pizzaria.configurar("Pizza", "18:00 às 23:30", 5);
        pizzaria.setAberto(true);
        ItemCardapio margherita = pizzaria.adicionarItem("Pizza Margherita", "Molho, mussarela e manjericão",
                v("42.00"), "Pizzas", true, true);
        ItemCardapio calabresa = pizzaria.adicionarItem("Pizza Calabresa", "Calabresa e cebola", v("45.00"),
                "Pizzas", false, true);
        pizzaria.adicionarItem("Pizza Quatro Queijos", "Mussarela, provolone, gorgonzola e parmesão",
                v("52.00"), "Pizzas", false, false);
        pizzaria.adicionarItem("Refrigerante 2L", "Cola, guaraná ou laranja", v("12.00"), "Bebidas", false, true);
        pizzaria.adicionarItem("Combo Casal", "1 pizza grande + refrigerante 2L", v("65.00"), "Combos", true, true);
        pizzaria.adicionarCupom(new CupomPercentual("BELLA10", v("10"), validade));
        pizzaria.adicionarCupom(new CupomFixo("PIZZA5", v("5.00"), validade));
        // cupom já vencido: serve para demonstrar a recusa de cupom fora da validade
        pizzaria.adicionarCupom(new CupomPercentual("NATAL20", v("20"), LocalDate.now().minusDays(1)));

        Restaurante sushi = (Restaurante) s.cadastrar(new Restaurante("Sushi Kyoto", "sushi@rufood.com", "1234",
                "22.333.444/0001-81", new Endereco("Rua Tóquio, 77", 10, 10), "Japonesa"));
        sushi.configurar("Japonesa", "11:30 às 15:00 e 18:00 às 23:00", 5);
        sushi.setAberto(true);
        ItemCardapio combo = sushi.adicionarItem("Combo 20 peças", "Sushis e sashimis variados", v("78.90"),
                "Combos", true, true);
        ItemCardapio temaki = sushi.adicionarItem("Temaki de salmão", "Salmão, cream cheese e cebolinha",
                v("29.90"), "Temakis", false, true);
        sushi.adicionarItem("Hot roll", "8 unidades empanadas", v("32.00"), "Entradas", false, true);
        sushi.adicionarCupom(new CupomPercentual("KYOTO15", v("15"), validade));

        Restaurante lanches = (Restaurante) s.cadastrar(new Restaurante("Lanchonete do Zé", "lanches@rufood.com",
                "1234", "33.444.555/0001-81", new Endereco("Praça Central, 1", 1, 1), "Lanches"));
        lanches.configurar("Lanches", "10:00 às 22:00", 8);
        lanches.adicionarItem("X-Burger", "Hambúrguer, queijo e salada", v("22.00"), "Lanches", false, true);
        lanches.setAberto(false); // exemplo de restaurante fechado

        // ---- motoboys ----
        Motoboy carlos = (Motoboy) s.cadastrar(new Motoboy("Carlos Mendes", "carlos@rufood.com", "1234",
                "345.678.902-56", new Endereco("Rua do Motor, 5", 5, 5)));
        carlos.configurar(true, v("5.00"), 10);
        Motoboy dani = (Motoboy) s.cadastrar(new Motoboy("Daniela Rocha", "dani@rufood.com", "1234",
                "456.789.013-20", new Endereco("Rua da Moto, 9", 6, 1)));
        dani.configurar(true, v("15.00"), 4);
        s.persistir();

        // ---- pedidos em diferentes situações ----
        // 1) Entregue e avaliado (com gorjeta) — Ana
        Pedido p1 = s.realizarPedido(ana, pizzaria, qtd(margherita, 1, calabresa, 1), "BELLA10");
        s.aceitarPedido(pizzaria, p1);
        s.assumirPedido(carlos, p1);
        s.confirmarRetirada(carlos, p1);
        s.encerrarEntrega(carlos, p1, p1.getCodigoEntrega());
        s.avaliarPedido(ana, p1, 5, 4, v("3.00"));

        // 2) Entregue e ainda NÃO avaliado — Ana (fica aguardando ação do Cliente)
        Pedido p2 = s.realizarPedido(ana, sushi, qtd(temaki, 2), null);
        s.aceitarPedido(sushi, p2);
        s.assumirPedido(carlos, p2);
        s.confirmarRetirada(carlos, p2);
        s.encerrarEntrega(carlos, p2, p2.getCodigoEntrega());

        // 3) Em entrega com o Carlos — Bruno (código aparece para o Cliente)
        Pedido p3 = s.realizarPedido(bruno, pizzaria, qtd(calabresa, 2), "PIZZA5");
        s.aceitarPedido(pizzaria, p3);
        s.assumirPedido(carlos, p3);
        s.confirmarRetirada(carlos, p3);

        // 4) Em preparo e já com motoboy (aguarda retirada) — Bruno
        Pedido p4 = s.realizarPedido(bruno, sushi, qtd(combo, 1), null);
        s.aceitarPedido(sushi, p4);
        s.assumirPedido(carlos, p4);

        // 5) Em preparo, sem motoboy (disponível para escolha) — Ana
        Pedido p5 = s.realizarPedido(ana, pizzaria, qtd(margherita, 1), null);
        s.aceitarPedido(pizzaria, p5);

        // 6) Aguardando aceite — Ana
        s.realizarPedido(ana, sushi, qtd(combo, 1, temaki, 1), "KYOTO15");

        // 6b) Aguardando aceite na pizzaria (restaurante vê a ação pendente) — Bruno
        s.realizarPedido(bruno, pizzaria, qtd(margherita, 1, calabresa, 1), null);

        // 7) Recusado (valor devolvido ao saldo) — Bruno
        Pedido p7 = s.realizarPedido(bruno, pizzaria, qtd(calabresa, 1), null);
        s.recusarPedido(pizzaria, p7);
        s.persistir();
    }

    /** Monta o mapa item → quantidade a partir de pares (item, quantidade). */
    private static Map<ItemCardapio, Integer> qtd(Object... pares) {
        Map<ItemCardapio, Integer> mapa = new LinkedHashMap<>();
        for (int i = 0; i < pares.length; i += 2) {
            mapa.put((ItemCardapio) pares[i], (Integer) pares[i + 1]);
        }
        return mapa;
    }
}