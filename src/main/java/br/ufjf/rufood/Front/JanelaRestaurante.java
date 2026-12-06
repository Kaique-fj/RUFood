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

    // ---------------- cardápio ----------------

    private JPanel criarAbaCardapio() {
        JButton novo = new JButton("Novo item");
        JButton editar = new JButton("Editar item");
        JButton remover = new JButton("Remover item");
        novo.addActionListener(e -> formularioItem(null));
        editar.addActionListener(e -> {
            ItemCardapio i = itemSelecionado();
            if (i != null) {
                formularioItem(i);
            }
        });
        remover.addActionListener(e -> {
            ItemCardapio i = itemSelecionado();
            if (i != null && Ui.confirmar(this, "Remover \"" + i.getNome() + "\" do cardápio?")
                    && Ui.tentar(this, () -> {
                        restaurante.removerItem(i);
                        servico.persistir();
                    })) {
                atualizarTudo();
            }
        });
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(tabelaCardapio), BorderLayout.CENTER);
        p.add(Ui.botoes(novo, editar, remover), BorderLayout.SOUTH);
        return p;
    }

    private ItemCardapio itemSelecionado() {
        int linha = tabelaCardapio.getSelectedRow();
        if (linha < 0) {
            Ui.erro(this, "Selecione um item do cardápio.");
            return null;
        }
        return itens.get(linha);
    }

    /** Formulário de cadastro (item == null) ou edição de um item do cardápio. */
    private void formularioItem(ItemCardapio item) {
        JTextField nome = new JTextField(item == null ? "" : item.getNome(), 22);
        JTextField descricao = new JTextField(item == null ? "" : item.getDescricao());
        JTextField preco = new JTextField(item == null ? "" : item.getPreco().toPlainString().replace('.', ','));
        JComboBox<String> secao = new JComboBox<>();
        secao.setEditable(true);
        for (String s : restaurante.getCardapioPorSecao().keySet()) {
            if (!Restaurante.SECAO_DESTAQUE.equals(s)) {
                secao.addItem(s);
            }
        }
        secao.setSelectedItem(item == null ? "Pratos principais" : item.getSecao());
        JCheckBox pratoDoDia = new JCheckBox("Prato do dia (destaque)", item != null && item.isPratoDoDia());
        JCheckBox disponivel = new JCheckBox("Disponível para compra", item == null || item.isDisponivel());
        JPanel form = Ui.formulario(new String[] {"Nome", "Descrição", "Preço (R$)", "Seção", "", ""},
                new JComponent[] {nome, descricao, preco, secao, pratoDoDia, disponivel});
        boolean ok = Ui.dialogoFormulario(this, item == null ? "Novo item" : "Editar item", form, () -> {
            java.math.BigDecimal valor = Validador.lerDecimal("Preço", preco.getText());
            String sec = String.valueOf(secao.getSelectedItem());
            if (item == null) {
                restaurante.adicionarItem(nome.getText(), descricao.getText(), valor, sec,
                        pratoDoDia.isSelected(), disponivel.isSelected());
            } else {
                item.editar(nome.getText(), descricao.getText(), valor, sec, pratoDoDia.isSelected(),
                        disponivel.isSelected());
            }
            servico.persistir();
        });
        if (ok) {
            atualizarTudo();
        }
    }

}
