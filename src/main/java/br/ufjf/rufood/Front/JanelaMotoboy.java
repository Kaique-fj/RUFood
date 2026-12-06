package br.ufjf.rufood.Front;

import br.ufjf.rufood.exceptions.RUFoodException;
import br.ufjf.rufood.model.Motoboy;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.servico.RUFoodService;
import br.ufjf.rufood.util.Texto;
import br.ufjf.rufood.util.Validador;
import java.awt.BorderLayout;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class JanelaMotoboy extends JanelaUsuario {
    private static final long serialVersionUID = 1L;

    private final Motoboy motoboy;
    private PainelPedidos painelPedidos;

    private final DefaultTableModel modeloDisponiveis =
            Ui.modelo("Nº", "Retirada", "Entrega", "Distância", "Frete", "Volume");
    private final JTable tabelaDisponiveis = Ui.tabela(modeloDisponiveis);
    private final List<Pedido> disponiveis = new ArrayList<>();

    private final JCheckBox disponivel = new JCheckBox("Disponível para realizar entregas");
    private final JTextField freteMinimo = new JTextField(10);
    private final JTextField volumeMaximo = new JTextField(10);

    private final DefaultTableModel modeloExtrato = Ui.modelo("Pedido", "Entregue em", "Frete", "Gorjeta", "Total");
    private final JTable tabelaExtrato = Ui.tabela(modeloExtrato);
    private final JTextArea ganhoDiario = new JTextArea(6, 40);

    public JanelaMotoboy(RUFoodService servico, Motoboy motoboy) {
        super(servico, motoboy);
        this.motoboy = motoboy;
    }

    @Override
    protected String titulo() {
        return "Motoboy: " + motoboy.getNomeExibicao() + (motoboy.isDisponivel() ? " (disponível)" : " (indisponível)");
    }

    @Override
    protected void montarAbas() {
        painelPedidos = new PainelPedidos(servico, motoboy, "Restaurante → Cliente",
                p -> p.getRestauranteNome() + " → " + p.getClienteNome(), this::atualizarTudo);
        painelPedidos.adicionarAcao("Confirmar retirada", p -> servico.confirmarRetirada(motoboy, p));
        painelPedidos.adicionarAcao("Encerrar entrega", this::encerrar);
        abas.addTab("Meus pedidos", painelPedidos);
        abas.addTab("Entregas disponíveis", criarAbaDisponiveis());
        abas.addTab("Preferências", criarAbaPreferencias());
        abas.addTab("Extrato", criarAbaExtrato());
    }

    private void encerrar(Pedido pedido) throws RUFoodException {
        String codigo = JOptionPane.showInputDialog(this, "Informe o código de entrega fornecido pelo Cliente:",
                "Encerrar entrega #" + pedido.getId(), JOptionPane.QUESTION_MESSAGE);
        if (codigo != null) {
            servico.encerrarEntrega(motoboy, pedido, codigo);
            Ui.info(this, "Entrega encerrada com sucesso!");
        }
    }
}
