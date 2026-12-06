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

import br.ufjf.rufood.exceptions.RegraNegocioException;
import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.ItemCardapio;
import br.ufjf.rufood.model.Orcamento;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.service.RUFoodService;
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

    private void montar() {
        // topo: informações do restaurante e do frete
        int km = restaurante.getEndereco().distanciaPara(cliente.getEndereco());
        String situacao = servico.situacaoOperacional(restaurante);
        JLabel info = new JLabel("<html><b>" + restaurante.getNomeExibicao() + "</b> — "
                + restaurante.getTipoComida() + " — Horário: " + restaurante.getHorario()
                + "<br>Situação: <b>" + situacao + "</b> — Distância até você: " + km + " km (frete "
                + Texto.moeda(new br.ufjf.rufood.model.FreteSimples().calcular(km)) + ")</html>");
        info.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        if (!servico.aceitaPedidos(restaurante)) {
            info.setForeground(new Color(180, 0, 0));
            adicionar.setEnabled(false);
            confirmar.setEnabled(false);
        }
        add(info, BorderLayout.NORTH);

        // centro: cardápio (esquerda) e carrinho (direita)
        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.add(new JScrollPane(tabelaCardapio), BorderLayout.CENTER);
        JPanel add = new JPanel(new FlowLayout(FlowLayout.LEFT));
        add.add(new JLabel("Quantidade:"));
        add.add(quantidade);
        add.add(adicionar);
        esquerda.add(add, BorderLayout.SOUTH);
        tabelaCardapio.getColumnModel().getColumn(2).setPreferredWidth(220);

        JPanel direita = new JPanel(new BorderLayout());
        direita.add(new JLabel("  Seu pedido"), BorderLayout.NORTH);
        direita.add(new JScrollPane(tabelaCarrinho), BorderLayout.CENTER);
        JButton remover = new JButton("Remover item");
        direita.add(Ui.botoes(remover), BorderLayout.SOUTH);
        add(new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, esquerda, direita), BorderLayout.CENTER);

        // rodapé: cupom, resumo, botões
        resumo.setEditable(false);
        JPanel cupomPainel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cupomPainel.add(new JLabel("Cupom:"));
        cupomPainel.add(cupom);
        JButton calcular = new JButton("Calcular total");
        JButton fechar = new JButton("Fechar");
        cupomPainel.add(calcular);
        cupomPainel.add(confirmar);
        cupomPainel.add(fechar);
        cupomPainel.add(new JLabel("Seu saldo: " + Texto.moeda(cliente.getSaldo())));
        JPanel sul = new JPanel(new GridLayout(2, 1));
        sul.add(cupomPainel);
        sul.add(new JScrollPane(resumo));
        add(sul, BorderLayout.SOUTH);

        adicionar.addActionListener(e -> adicionarItem());
        remover.addActionListener(e -> removerItem());
        calcular.addActionListener(e -> calcular());
        confirmar.addActionListener(e -> confirmarPedido());
        fechar.addActionListener(e -> dispose());
    }

    private void carregarCardapio() {
        modeloCardapio.setRowCount(0);
        linhasCardapio.clear();
        for (Map.Entry<String, List<ItemCardapio>> secao : restaurante.getCardapioPorSecao().entrySet()) {
            for (ItemCardapio i : secao.getValue()) {
                linhasCardapio.add(i);
                modeloCardapio.addRow(new Object[] {secao.getKey(), i.getNome(), i.getDescricao(),
                        Texto.moeda(i.getPreco()), i.isDisponivel() ? "Disponível" : "Indisponível"});
            }
        }
    }

    private void adicionarItem() {
        int linha = tabelaCardapio.getSelectedRow();
        if (linha < 0) {
            Ui.erro(this, "Selecione um item do cardápio.");
            return;
        }
        ItemCardapio item = linhasCardapio.get(linha);
        Ui.tentar(this, () -> {
            if (!item.isDisponivel()) {
                throw new RegraNegocioException("O item \"" + item.getNome() + "\" não está disponível para compra.");
            }
            carrinho.merge(item, (Integer) quantidade.getValue(), Integer::sum);
            atualizarCarrinho();
        });
    }

    private void removerItem() {
        int linha = tabelaCarrinho.getSelectedRow();
        if (linha >= 0) {
            carrinho.remove(new ArrayList<>(carrinho.keySet()).get(linha));
            atualizarCarrinho();
        }
    }

    private void atualizarCarrinho() {
        modeloCarrinho.setRowCount(0);
        for (Map.Entry<ItemCardapio, Integer> e : carrinho.entrySet()) {
            modeloCarrinho.addRow(new Object[] {e.getKey().getNome(), e.getValue(),
                    Texto.moeda(e.getKey().getPreco().multiply(java.math.BigDecimal.valueOf(e.getValue())))});
        }
        resumo.setText("");
    }

    private void calcular() {
        Ui.tentar(this, () -> resumo.setText(servico.orcar(cliente, restaurante, carrinho, cupom.getText()).resumo()));
    }

    private void confirmarPedido() {
        Orcamento[] orcamento = new Orcamento[1];
        if (!Ui.tentar(this, () -> orcamento[0] = servico.orcar(cliente, restaurante, carrinho, cupom.getText()))) {
            return;
        }
        resumo.setText(orcamento[0].resumo());
        if (!Ui.confirmar(this, orcamento[0].resumo() + "\n\nSeu saldo: " + Texto.moeda(cliente.getSaldo())
                + "\nConfirmar a compra e debitar o total do saldo?")) {
            return;
        }
        Pedido[] pedido = new Pedido[1];
        boolean ok = Ui.tentar(this,
                () -> pedido[0] = servico.realizarPedido(cliente, restaurante, carrinho, cupom.getText()));
        if (ok) {
            Ui.info(this, "Pedido #" + pedido[0].getId() + " realizado! Acompanhe a situação em \"Meus pedidos\".\n"
                    + "O código de entrega aparece nos detalhes quando o restaurante aceitar o pedido.");
            aoConcluir.run();
            dispose();
        }
    }
}
