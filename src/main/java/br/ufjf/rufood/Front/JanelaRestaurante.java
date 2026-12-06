package br.ufjf.rufood.Front;

import br.ufjf.rufood.model.Cupom;
import br.ufjf.rufood.model.CupomFixo;
import br.ufjf.rufood.model.CupomPercentual;
import br.ufjf.rufood.model.ItemCardapio;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.servico.RUFoodService;
import br.ufjf.rufood.util.Texto;
import br.ufjf.rufood.util.Validador;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class JanelaRestaurante extends JanelaUsuario {
    private static final long serialVersionUID = 1L;

    private final Restaurante restaurante;
    private PainelPedidos painelPedidos;

    private final DefaultTableModel modeloCardapio =
            Ui.modelo("Seção", "Item", "Descrição", "Preço", "Prato do dia", "Disponível");
    private final JTable tabelaCardapio = Ui.tabela(modeloCardapio);
    private final List<ItemCardapio> itens = new ArrayList<>();

    private final DefaultTableModel modeloCupons = Ui.modelo("Código", "Desconto", "Validade");
    private final JTable tabelaCupons = Ui.tabela(modeloCupons);

    private final JTextField tipoComida = new JTextField(20);
    private final JTextField horario = new JTextField(20);
    private final JTextField limite = new JTextField(6);
    private final JCheckBox aberto = new JCheckBox("Aberto para receber pedidos");
    private final JLabel andamento = new JLabel();
    
    public JanelaRestaurante(RUFoodService servico, Restaurante restaurante) {
        super(servico, restaurante);
        this.restaurante = restaurante;
    }

    @Override
    protected String titulo() {
        return "Restaurante: " + restaurante.getNomeExibicao();
    }

    @Override
    protected void montarAbas() {
        painelPedidos = new PainelPedidos(servico, restaurante, "Cliente", Pedido::getClienteNome,
                this::atualizarTudo);
        painelPedidos.adicionarAcao("Aceitar", p -> servico.aceitarPedido(restaurante, p));
        painelPedidos.adicionarAcao("Recusar", p -> {
            if (Ui.confirmar(this, "Recusar o pedido #" + p.getId() + "? O valor será devolvido ao Cliente.")) {
                servico.recusarPedido(restaurante, p);
            }
        });
        abas.addTab("Meus pedidos", painelPedidos);
        abas.addTab("Cardápio", criarAbaCardapio());
        abas.addTab("Funcionamento", criarAbaFuncionamento());
        abas.addTab("Cupons", criarAbaCupons());
    }
}
