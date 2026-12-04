package org.example.Front;

import org.example.Exceptions.RUFoodException; 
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
     /** Ação da interface que pode falhar com uma exceção de negócio. */
    @FunctionalInterface
    public interface AcaoGui {
        void executar() throws RUFoodException;
    }

    /**
     * Executa a ação capturando as exceções do sistema e mostrando a mensagem ao usuário.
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

}
