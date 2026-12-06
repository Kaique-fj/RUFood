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

import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.Endereco;
import br.ufjf.rufood.model.Motoboy;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.model.Usuario;
import br.ufjf.rufood.service.RUFoodService;
import br.ufjf.rufood.util.Validador;
import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public final class FormularioConta {
    private FormularioConta() {
    }

    /**
     * Abre o formulário.
     *
     * @param existente conta a editar, ou null para criar uma nova
     * @return a conta criada/editada, ou null se o usuário cancelou
     */
    public static Usuario abrir(Component pai, RUFoodService servico, Usuario existente) {
        JComboBox<String> perfil = new JComboBox<>(new String[] {"Cliente", "Restaurante", "Motoboy"});
        JTextField nome = new JTextField(22);
        JTextField email = new JTextField();
        JPasswordField senha = new JPasswordField();
        JLabel rotuloDoc = new JLabel("CPF");
        JTextField documento = new JTextField();
        JTextField logradouro = new JTextField();
        JTextField x = new JTextField("0");
        JTextField y = new JTextField("0");
        JLabel rotuloTipo = new JLabel("Tipo de comida");
        JTextField tipoComida = new JTextField();

        if (existente != null) {
            perfil.setSelectedItem(existente.getPerfil());
            perfil.setEnabled(false);
            nome.setText(existente.getNome());
            email.setText(existente.getEmail());
            documento.setText(existente.getDocumento());
            logradouro.setText(existente.getEndereco().getLogradouro());
            x.setText(String.valueOf(existente.getEndereco().getX()));
            y.setText(String.valueOf(existente.getEndereco().getY()));
        }
        Runnable ajustar = () -> {
            boolean rest = "Restaurante".equals(perfil.getSelectedItem());
            rotuloDoc.setText(rest ? "CNPJ" : "CPF");
            tipoComida.setVisible(rest && existente == null);
            rotuloTipo.setVisible(rest && existente == null);
        };
        perfil.addActionListener(e -> ajustar.run());
        ajustar.run();

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints c = new java.awt.GridBagConstraints();
        c.insets = new java.awt.Insets(3, 4, 3, 4);
        c.anchor = java.awt.GridBagConstraints.WEST;
        Object[][] linhas = {
            {new JLabel("Perfil"), perfil}, {new JLabel("Nome"), nome}, {new JLabel("E-mail (login)"), email},
            {new JLabel(existente == null ? "Senha" : "Nova senha (vazio = manter)"), senha}, {rotuloDoc, documento}, {new JLabel("Endereço"), logradouro},
            {new JLabel("Coordenada x (km)"), x}, {new JLabel("Coordenada y (km)"), y},
            {rotuloTipo, tipoComida}
        };
        for (int i = 0; i < linhas.length; i++) {
            c.gridy = i;
            c.gridx = 0;
            c.fill = java.awt.GridBagConstraints.NONE;
            c.weightx = 0;
            form.add((java.awt.Component) linhas[i][0], c);
            c.gridx = 1;
            c.fill = java.awt.GridBagConstraints.HORIZONTAL;
            c.weightx = 1;
            form.add((java.awt.Component) linhas[i][1], c);
        }

        Usuario[] resultado = new Usuario[1];
        boolean ok = Ui.dialogoFormulario(pai, existente == null ? "Criar conta" : "Editar meus dados", form, () -> {
            Endereco end = new Endereco(logradouro.getText(), Validador.lerInteiro("Coordenada x", x.getText()),
                    Validador.lerInteiro("Coordenada y", y.getText()));
            String pass = new String(senha.getPassword());
            if (existente != null) {
                servico.editarConta(existente, nome.getText(), email.getText(), pass, documento.getText(), end);
                resultado[0] = existente;
                return;
            }
            Usuario novo;
            switch ((String) perfil.getSelectedItem()) {
                case "Restaurante":
                    novo = new Restaurante(nome.getText(), email.getText(), pass, documento.getText(), end,
                            tipoComida.getText());
                    break;
                case "Motoboy":
                    novo = new Motoboy(nome.getText(), email.getText(), pass, documento.getText(), end);
                    break;
                default:
                    novo = new Cliente(nome.getText(), email.getText(), pass, documento.getText(), end);
            }
            resultado[0] = servico.cadastrar(novo);
        });
        return ok ? resultado[0] : null;
    }
}
