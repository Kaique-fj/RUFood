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
import br.ufjf.rufood.model.Motoboy;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.model.Usuario;
import br.ufjf.rufood.service.RUFoodService;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class JanelaLogin extends JFrame {
    private static final long serialVersionUID = 1L;

    private final RUFoodService servico;
    private final JTextField email = new JTextField(20);
    private final JPasswordField senha = new JPasswordField(20);

    public JanelaLogin(RUFoodService servico) {
        super("RUFood — Entrar");
        this.servico = servico;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel titulo = new JLabel("RUFood", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 28f));
        JLabel sub = new JLabel("Sistema de venda de comidas", SwingConstants.CENTER);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(titulo, BorderLayout.CENTER);
        topo.add(sub, BorderLayout.SOUTH);

        JPanel form = Ui.formulario(new String[] {"E-mail", "Senha"}, new javax.swing.JComponent[] {email, senha});
        JButton entrar = new JButton("Entrar");
        JButton criar = new JButton("Criar conta");
        entrar.addActionListener(e -> entrar());
        criar.addActionListener(e -> criarConta());
        getRootPane().setDefaultButton(entrar);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        centro.add(topo, BorderLayout.NORTH);
        centro.add(form, BorderLayout.CENTER);
        centro.add(Ui.botoes(entrar, criar), BorderLayout.SOUTH);
        setContentPane(centro);
        pack();
        setLocationRelativeTo(null);
    }

    private void entrar() {
        Usuario[] usuario = new Usuario[1];
        if (Ui.tentar(this, () -> usuario[0] = servico.autenticar(email.getText(), new String(senha.getPassword())))) {
            abrirJanela(usuario[0]);
        }
    }

    private void criarConta() {
        Usuario novo = FormularioConta.abrir(this, servico, null);
        if (novo != null) {
            Ui.info(this, "Conta criada com sucesso! Você já está conectado.");
            abrirJanela(novo);
        }
    }

    private void abrirJanela(Usuario usuario) {
        JanelaUsuario janela;
        if (usuario instanceof Cliente) {
            janela = new JanelaCliente(servico, (Cliente) usuario);
        } else if (usuario instanceof Restaurante) {
            janela = new JanelaRestaurante(servico, (Restaurante) usuario);
        } else {
            janela = new JanelaMotoboy(servico, (Motoboy) usuario);
        }
        dispose();
        janela.iniciar();
    }
}
