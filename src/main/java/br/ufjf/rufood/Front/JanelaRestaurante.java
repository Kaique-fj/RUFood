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

import br.ufjf.rufood.model.Cupom;
import br.ufjf.rufood.model.CupomFixo;
import br.ufjf.rufood.model.CupomPercentual;
import br.ufjf.rufood.model.ItemCardapio;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.service.RUFoodService;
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

     // ---------------- funcionamento ----------------

    private JPanel criarAbaFuncionamento() {
        JButton salvar = new JButton("Salvar configurações");
        salvar.addActionListener(e -> {
            if (Ui.tentar(this, () -> {
                restaurante.configurar(tipoComida.getText(), horario.getText(),
                        Validador.lerInteiro("Limite de pedidos", limite.getText()));
                restaurante.setAberto(aberto.isSelected());
                servico.persistir();
            })) {
                Ui.info(this, "Configurações salvas.");
                atualizarTudo();
            }
        });
        JPanel form = Ui.formulario(
                new String[] {"Tipo de comida", "Horário (informativo)", "Limite de pedidos em andamento", "",
                    "Pedidos em andamento"},
                new JComponent[] {tipoComida, horario, limite, aberto, andamento});
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        p.add(form, BorderLayout.NORTH);
        p.add(Ui.botoes(salvar), BorderLayout.CENTER);
        return p;
    }

    // ---------------- cupons ----------------

    private JPanel criarAbaCupons() {
        JButton novo = new JButton("Novo cupom");
        novo.addActionListener(e -> formularioCupom());
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(tabelaCupons), BorderLayout.CENTER);
        p.add(Ui.botoes(novo), BorderLayout.SOUTH);
        return p;
    }

    private void formularioCupom() {
        JTextField codigo = new JTextField(16);
        JComboBox<String> tipo = new JComboBox<>(new String[] {"Percentual (%)", "Valor fixo (R$)"});
        JTextField valor = new JTextField();
        JTextField validade = new JTextField(java.time.LocalDate.now().plusMonths(1).format(Texto.DATA));
        JPanel form = Ui.formulario(new String[] {"Código", "Tipo de desconto", "Valor", "Validade (dd/mm/aaaa)"},
                new JComponent[] {codigo, tipo, valor, validade});
        boolean ok = Ui.dialogoFormulario(this, "Novo cupom", form, () -> {
            java.math.BigDecimal v = Validador.lerDecimal("Valor", valor.getText());
            java.time.LocalDate data = Validador.lerData("Validade", validade.getText());
            Cupom cupom = tipo.getSelectedIndex() == 0
                    ? new CupomPercentual(codigo.getText(), v, data)
                    : new CupomFixo(codigo.getText(), v, data);
            restaurante.adicionarCupom(cupom);
            servico.persistir();
        });
        if (ok) {
            atualizarTudo();
        }
    }

    // ---------------- atualização ----------------

    @Override
    protected void atualizar() {
        painelPedidos.atualizar();

        itens.clear();
        modeloCardapio.setRowCount(0);
        for (ItemCardapio i : restaurante.getCardapio()) {
            itens.add(i);
            modeloCardapio.addRow(new Object[] {i.getSecao(), i.getNome(), i.getDescricao(),
                    Texto.moeda(i.getPreco()), i.isPratoDoDia() ? "Sim" : "", i.isDisponivel() ? "Sim" : "Não"});
        }

        modeloCupons.setRowCount(0);
        for (Cupom c : restaurante.getCupons()) {
            modeloCupons.addRow(new Object[] {c.getCodigo(), c.getDescricao(), c.getValidade().format(Texto.DATA)});
        }

        tipoComida.setText(restaurante.getTipoComida());
        horario.setText(restaurante.getHorario());
        limite.setText(String.valueOf(restaurante.getLimitePedidos()));
        aberto.setSelected(restaurante.isAberto());
        andamento.setText(servico.contarEmAndamento(restaurante) + " de " + restaurante.getLimitePedidos());
    }
}
