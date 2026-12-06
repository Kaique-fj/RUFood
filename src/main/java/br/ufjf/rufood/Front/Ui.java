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
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public final class Ui {
    private Ui() {
    }

    @FunctionalInterface
    public interface AcaoGui {
        void executar() throws RUFoodException;
    }

    /**
     * Executa a ação capturando as exceções do sistema e mostrando a mensagem ao usuário.
     *
     * @return true se a ação terminou sem erro
     */
    public static boolean tentar(Component pai, AcaoGui acao) {
        try {
            acao.executar();
            return true;
        } catch (RUFoodException e) {
            erro(pai, e.getMessage());
        } catch (RuntimeException e) {
            erro(pai, "Erro inesperado: " + e);
        }
        return false;
    }

    public static void erro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "RUFood", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component pai, String mensagem) {
        return JOptionPane.showConfirmDialog(pai, mensagem, "Confirmação", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

     public static DefaultTableModel modelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    public static JTable tabela(DefaultTableModel modelo) {
        JTable t = new JTable(modelo);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(24);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    public static JPanel botoes(JButton... botoes) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        for (JButton b : botoes) {
            p.add(b);
        }
        return p;
    }

     public static JPanel formulario(String[] rotulos, JComponent[] campos) {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 4, 3, 4);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < rotulos.length; i++) {
            c.gridy = i;
            c.gridx = 0;
            c.fill = GridBagConstraints.NONE;
            c.weightx = 0;
            p.add(new JLabel(rotulos[i]), c);
            c.gridx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1;
            p.add(campos[i], c);
        }
        return p;
    }

    /**
     * Mostra um formulário em diálogo e só fecha quando a ação de confirmação der certo
     * ou o usuário cancelar; em caso de erro a mensagem aparece e o formulário reabre
     * com os dados digitados.
     *
     * @return true se confirmado com sucesso
     */
    public static boolean dialogoFormulario(Component pai, String titulo, JPanel formulario, AcaoGui aoConfirmar) {
        while (true) {
            int r = JOptionPane.showConfirmDialog(pai, formulario, titulo, JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) {
                return false;
            }
            if (tentar(pai, aoConfirmar)) {
                return true;
            }
        }
    }

    /** Janela de texto com rolagem. */
    public static void textoEmDialogo(Component pai, String titulo, String texto) {
        JTextArea area = new JTextArea(texto, 18, 46);
        area.setEditable(false);
        area.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 12));
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(area));
        JOptionPane.showMessageDialog(pai, p, titulo, JOptionPane.PLAIN_MESSAGE);
    }
}