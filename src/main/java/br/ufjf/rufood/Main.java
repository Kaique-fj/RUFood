package br.ufjf.rufood;

import br.ufjf.rufood.exceptions.RUFoodException;
import br.ufjf.rufood.Front.JanelaLogin;
import br.ufjf.rufood.servico.DadosIniciais;
import br.ufjf.rufood.servico.RUFoodService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        Path arquivo = Paths.get("dados", "rufood.dat");
        try {
            boolean gerar = args.length > 0 && "--gerar".equals(args[0]);
            boolean resetar = gerar || (args.length > 0 && "--resetar".equals(args[0]));
            if (resetar) {
                Files.deleteIfExists(arquivo);
            }
            RUFoodService servico = new RUFoodService(arquivo);
            if (servico.isBaseVazia()) {
                DadosIniciais.popular(servico);
            }
            if (gerar) {
                System.out.println("Base de demonstração gerada em " + arquivo.toAbsolutePath());
                return;
            }
            SwingUtilities.invokeLater(() -> {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                    // mantém o visual padrão do Swing
                }
                new JanelaLogin(servico).setVisible(true);
            });
        } catch (RUFoodException | java.io.IOException e) {
            JOptionPane.showMessageDialog(null, "Erro ao iniciar o RUFood: " + e.getMessage(), "RUFood",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}