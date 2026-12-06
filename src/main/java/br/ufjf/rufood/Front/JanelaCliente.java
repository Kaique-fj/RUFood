package br.ufjf.rufood.Front;

import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.servico.RUFoodService;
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
}
