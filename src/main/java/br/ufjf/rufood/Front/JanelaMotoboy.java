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

import br.ufjf.rufood.exceptions.RUFoodException;
import br.ufjf.rufood.model.Motoboy;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.service.RUFoodService;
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

    // ---------------- entregas disponíveis ----------------

    private JPanel criarAbaDisponiveis() {
        JButton assumir = new JButton("Assumir entrega");
        JButton atualizar = new JButton("Atualizar");
        assumir.addActionListener(e -> {
            int linha = tabelaDisponiveis.getSelectedRow();
            if (linha < 0) {
                Ui.erro(this, "Selecione uma entrega.");
                return;
            }
            Pedido p = disponiveis.get(linha);
            if (Ui.tentar(this, () -> servico.assumirPedido(motoboy, p))) {
                Ui.info(this, "Entrega #" + p.getId() + " assumida. Retire o pedido no restaurante.");
            }
            atualizarTudo();
        });
        atualizar.addActionListener(e -> atualizarTudo());
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(tabelaDisponiveis), BorderLayout.CENTER);
        p.add(Ui.botoes(assumir, atualizar), BorderLayout.SOUTH);
        return p;
    }

    // ---------------- preferências ----------------

    private JPanel criarAbaPreferencias() {
        JButton salvar = new JButton("Salvar preferências");
        salvar.addActionListener(e -> {
            if (Ui.tentar(this, () -> {
                motoboy.configurar(disponivel.isSelected(), Validador.lerDecimal("Frete mínimo", freteMinimo.getText()),
                        Validador.lerInteiro("Volume máximo", volumeMaximo.getText()));
                servico.persistir();
            })) {
                Ui.info(this, "Preferências salvas.");
                atualizarTudo();
            }
        });
        JPanel form = Ui.formulario(new String[] {"", "Frete mínimo aceito (R$)", "Volume máximo (itens)"},
                new JComponent[] {disponivel, freteMinimo, volumeMaximo});
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        p.add(form, BorderLayout.NORTH);
        p.add(Ui.botoes(salvar), BorderLayout.CENTER);
        return p;
    }

    // ---------------- extrato ----------------

    private JPanel criarAbaExtrato() {
        ganhoDiario.setEditable(false);
        JButton exportar = new JButton("Exportar extrato (.txt)");
        exportar.addActionListener(e -> {
            JFileChooser escolha = new JFileChooser();
            escolha.setSelectedFile(new File("extrato_" + motoboy.getNome().replace(' ', '_') + ".txt"));
            if (escolha.showSaveDialog(this) == JFileChooser.APPROVE_OPTION
                    && Ui.tentar(this, () -> servico.exportarExtrato(motoboy, escolha.getSelectedFile().toPath()))) {
                Ui.info(this, "Extrato salvo em " + escolha.getSelectedFile().getAbsolutePath());
            }
        });
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(tabelaExtrato), BorderLayout.CENTER);
        JPanel sul = new JPanel(new BorderLayout());
        sul.add(new JScrollPane(ganhoDiario), BorderLayout.CENTER);
        sul.add(Ui.botoes(exportar), BorderLayout.SOUTH);
        p.add(sul, BorderLayout.SOUTH);
        return p;
    }

    // ---------------- atualização ----------------

    @Override
    protected void atualizar() {
        painelPedidos.atualizar();

        disponiveis.clear();
        disponiveis.addAll(servico.pedidosDisponiveis(motoboy));
        modeloDisponiveis.setRowCount(0);
        for (Pedido p : disponiveis) {
            modeloDisponiveis.addRow(new Object[] {p.getId(),
                    p.getRestauranteNome() + " — " + p.getEnderecoRetirada(), p.getEnderecoEntrega(),
                    p.getDistanciaKm() + " km", Texto.moeda(p.getFrete()), p.getVolume()});
        }

        disponivel.setSelected(motoboy.isDisponivel());
        freteMinimo.setText(motoboy.getFreteMinimo().toPlainString().replace('.', ','));
        volumeMaximo.setText(String.valueOf(motoboy.getVolumeMaximo()));

        modeloExtrato.setRowCount(0);
        for (Pedido p : servico.extrato(motoboy)) {
            modeloExtrato.addRow(new Object[] {"#" + p.getId(), p.getEntregueEm().format(Texto.DATA_HORA),
                    Texto.moeda(p.getFrete()), Texto.moeda(p.getGorjeta()), Texto.moeda(p.getFrete().add(p.getGorjeta()))});
        }
        StringBuilder sb = new StringBuilder("GANHO POR DIA (frete + gorjeta)\n");
        servico.ganhoPorDia(motoboy).forEach((dia, valor) ->
                sb.append(dia.format(Texto.DATA)).append(": ").append(Texto.moeda(valor)).append('\n'));
        ganhoDiario.setText(sb.toString());
    }
}
