package br.ufjf.rufood.Front;

import br.ufjf.rufood.exceptions.RegraNegocioException;
import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.ItemCardapio;
import br.ufjf.rufood.model.Orcamento;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.servico.RUFoodService;
import br.ufjf.rufood.util.Texto;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class DialogoPedido extends JDialog {
    private static final long serialVersionUID = 1L;

    private final RUFoodService servico;
    private final Cliente cliente;
    private final Restaurante restaurante;
    private final Runnable aoConcluir;

    private final List<ItemCardapio> linhasCardapio = new ArrayList<>();
    private final DefaultTableModel modeloCardapio = Ui.modelo("Seção", "Item", "Descrição", "Preço", "Situação");
    private final JTable tabelaCardapio = Ui.tabela(modeloCardapio);
    private final Map<ItemCardapio, Integer> carrinho = new LinkedHashMap<>();
    private final DefaultTableModel modeloCarrinho = Ui.modelo("Item", "Qtd", "Subtotal");
    private final JTable tabelaCarrinho = Ui.tabela(modeloCarrinho);
    private final JSpinner quantidade = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final JTextField cupom = new JTextField(10);
    private final JTextArea resumo = new JTextArea(5, 28);
    private final JButton adicionar = new JButton("Adicionar ao pedido ▶");
    private final JButton confirmar = new JButton("Confirmar pedido");

    public DialogoPedido(JFrame pai, RUFoodService servico, Cliente cliente, Restaurante restaurante,
                         Runnable aoConcluir) {
        super(pai, "Pedido — " + restaurante.getNome(), true);
        this.servico = servico;
        this.cliente = cliente;
        this.restaurante = restaurante;
        this.aoConcluir = aoConcluir;
        montar();
        carregarCardapio();
        setSize(980, 600);
        setLocationRelativeTo(pai);
    }
}
