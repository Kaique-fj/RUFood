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

import br.ufjf.rufood.Front.PainelPedidos.AcaoPedido;
import br.ufjf.rufood.exceptions.RUFoodException;
import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Usuario;
import br.ufjf.rufood.service.RUFoodService;
import br.ufjf.rufood.util.Texto;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Aba "Meus pedidos", reutilizada pelos três perfis. A lista vem do serviço (com os
 * pedidos que aguardam ação do usuário primeiro) e cada perfil acrescenta seus botões
 * de ação por meio de {@link #adicionarAcao(String, AcaoPedido)}.
 */
public class PainelPedidos extends JPanel {
    private static final long serialVersionUID = 1L;

    @FunctionalInterface
    public interface AcaoPedido {
        void executar(Pedido pedido) throws RUFoodException;
    }
    
    private final RUFoodService servico;
    private final Usuario usuario;
    private final Function<Pedido, String> outraParte;
    private final Runnable aoAlterar;
    private final DefaultTableModel modelo;
    private final JTable tabela;
    private final List<Pedido> pedidos = new ArrayList<>();
    private final JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));

    public PainelPedidos(RUFoodService servico, Usuario usuario, String tituloOutraParte,
                         Function<Pedido, String> outraParte, Runnable aoAlterar) {
        super(new BorderLayout());
        this.servico = servico;
        this.usuario = usuario;
        this.outraParte = outraParte;
        this.aoAlterar = aoAlterar;
        modelo = Ui.modelo("Nº", tituloOutraParte, "Itens", "Total", "Situação", "Aguarda você?");
        tabela = Ui.tabela(modelo);
        tabela.getColumnModel().getColumn(0).setMaxWidth(50);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JButton detalhes = new JButton("Ver detalhes");
        detalhes.addActionListener(e -> {
            Pedido p = selecionado();
            if (p != null) {
                Ui.textoEmDialogo(this, "Pedido #" + p.getId(), p.detalhes(usuario instanceof Cliente));
            }
        });
        JButton atualizar = new JButton("Atualizar");
        atualizar.addActionListener(e -> aoAlterar.run());
        barra.add(detalhes);
        barra.add(atualizar);
        add(barra, BorderLayout.SOUTH);
    }

    public void adicionarAcao(String texto, AcaoPedido acao) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> {
            Pedido p = selecionado();
            if (p != null && Ui.tentar(this, () -> acao.executar(p))) {
                aoAlterar.run();
            }
        });
        barra.add(b);
    }

    private Pedido selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Ui.erro(this, "Selecione um pedido na lista.");
            return null;
        }
        return pedidos.get(linha);
    }

    public void atualizar() {
        pedidos.clear();
        pedidos.addAll(servico.listarPedidos(usuario));
        modelo.setRowCount(0);
        for (Pedido p : pedidos) {
            modelo.addRow(new Object[] {p.getId(), outraParte.apply(p), p.getVolume(), Texto.moeda(p.getTotal()),
                    p.getSituacao(), usuario.aguardaAcao(p) ? "▶ Sim" : ""});
        }
    }
}
