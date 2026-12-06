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

package br.ufjf.rufood.Front;

import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.service.RUFoodService;
import br.ufjf.rufood.util.Texto;
import br.ufjf.rufood.util.Validador;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class JanelaCliente extends JanelaUsuario {
    private static final long serialVersionUID = 1L;

    private final Cliente cliente;
    private PainelPedidos painelPedidos;
    private final JTextField busca = new JTextField(20);
    private final DefaultTableModel modeloRestaurantes =
            Ui.modelo("Restaurante", "Tipo de comida", "Avaliação", "Horário", "Situação");
    private final JTable tabelaRestaurantes = Ui.tabela(modeloRestaurantes);
    private final List<Restaurante> restaurantes = new ArrayList<>();
    private final JLabel saldo = new JLabel();
    private final JTextField valorCredito = new JTextField(10);

    public JanelaCliente(RUFoodService servico, Cliente cliente) {
        super(servico, cliente);
        this.cliente = cliente;
    }

    @Override
    protected String titulo() {
        return "Cliente: " + cliente.getNome() + " — saldo " + Texto.moeda(cliente.getSaldo());
    }

    @Override
    protected void montarAbas() {
        painelPedidos = new PainelPedidos(servico, cliente, "Restaurante", Pedido::getRestauranteNome,
                this::atualizarTudo);
        painelPedidos.adicionarAcao("Avaliar / gorjeta", this::avaliar);
        abas.addTab("Meus pedidos", painelPedidos);
        abas.addTab("Restaurantes", criarAbaRestaurantes());
        abas.addTab("Carteira", criarAbaCarteira());
    }

    private JPanel criarAbaRestaurantes() {
        JButton buscar = new JButton("Buscar");
        JButton pedir = new JButton("Ver cardápio e fazer pedido");
        buscar.addActionListener(e -> carregarRestaurantes());
        busca.addActionListener(e -> carregarRestaurantes());
        pedir.addActionListener(e -> {
            int linha = tabelaRestaurantes.getSelectedRow();
            if (linha < 0) {
                Ui.erro(this, "Selecione um restaurante.");
                return;
            }
            new DialogoPedido(this, servico, cliente, restaurantes.get(linha), this::atualizarTudo).setVisible(true);
        });
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Nome ou tipo de comida:"));
        topo.add(busca);
        topo.add(buscar);
        JPanel p = new JPanel(new BorderLayout());
        p.add(topo, BorderLayout.NORTH);
        p.add(new JScrollPane(tabelaRestaurantes), BorderLayout.CENTER);
        p.add(Ui.botoes(pedir), BorderLayout.SOUTH);
        return p;
    }

    private JPanel criarAbaCarteira() {
        saldo.setFont(saldo.getFont().deriveFont(Font.BOLD, 22f));
        JButton adicionar = new JButton("Adicionar crédito");
        adicionar.addActionListener(e -> {
            if (Ui.tentar(this, () -> servico.adicionarCredito(cliente,
                    Validador.lerDecimal("Valor", valorCredito.getText())))) {
                valorCredito.setText("");
                Ui.info(this, "Crédito adicionado (recarga simulada).");
                atualizarTudo();
            }
        });
        JPanel linha = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linha.add(new JLabel("Valor a adicionar (R$):"));
        linha.add(valorCredito);
        linha.add(adicionar);
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        p.add(saldo, BorderLayout.NORTH);
        p.add(linha, BorderLayout.CENTER);
        return p;
    }

    private void carregarRestaurantes() {
        restaurantes.clear();
        restaurantes.addAll(servico.buscarRestaurantes(busca.getText()));
        modeloRestaurantes.setRowCount(0);
        for (Restaurante r : restaurantes) {
            modeloRestaurantes.addRow(new Object[] {r.getNome(), r.getTipoComida(), r.getMediaFormatada(),
                    r.getHorario(), servico.situacaoOperacional(r)});
        }
    }

    private void avaliar(Pedido pedido) {
        JSpinner notaRestaurante = new JSpinner(new SpinnerNumberModel(5, 1, 5, 1));
        JSpinner notaMotoboy = new JSpinner(new SpinnerNumberModel(5, 1, 5, 1));
        JTextField gorjeta = new JTextField("0,00");
        JPanel form = Ui.formulario(
                new String[] {"Restaurante (1 a 5 ★)", "Motoboy (1 a 5 ★)", "Gorjeta ao Motoboy (R$, opcional)"},
                new javax.swing.JComponent[] {notaRestaurante, notaMotoboy, gorjeta});
        if (Ui.dialogoFormulario(this, "Avaliar pedido #" + pedido.getId(), form, () -> servico.avaliarPedido(
                cliente, pedido, (Integer) notaRestaurante.getValue(), (Integer) notaMotoboy.getValue(),
                Validador.lerDecimal("Gorjeta", gorjeta.getText())))) {
            Ui.info(this, "Obrigado pela avaliação!");
        }
    }

    @Override
    protected void atualizar() {
        painelPedidos.atualizar();
        carregarRestaurantes();
        saldo.setText("Saldo: " + Texto.moeda(cliente.getSaldo()));
    }
}
