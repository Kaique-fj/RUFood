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

import br.ufjf.rufood.model.Usuario;
import br.ufjf.rufood.service.RUFoodService;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JTabbedPane;

public abstract class JanelaUsuario extends JFrame {
    private static final long serialVersionUID = 1L;

    protected final RUFoodService servico;
    protected final Usuario usuario;
    protected final JTabbedPane abas = new JTabbedPane();

    protected JanelaUsuario(RUFoodService servico, Usuario usuario) {
        this.servico = servico;
        this.usuario = usuario;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 620);
        setLocationRelativeTo(null);
        setJMenuBar(criarMenu());
        setContentPane(abas);
        abas.addChangeListener(e -> atualizarTudo());
    }

    /** Cria as abas do perfil (chamado uma vez, por {@link #iniciar()}). */
    protected abstract void montarAbas();

    protected abstract void atualizar();

    protected abstract String titulo();

    public final void iniciar() {
        montarAbas();
        atualizarTudo();
        setVisible(true);
        int pendentes = servico.contarAguardandoAcao(usuario);
        if (pendentes > 0) {
            Ui.info(this, "Você tem " + pendentes + " pedido(s) aguardando uma ação sua.\n"
                    + "Eles aparecem primeiro na aba \"Meus pedidos\".");
        }
    }

    protected final void atualizarTudo() {
        setTitle("RUFood — " + titulo());
        atualizar();
    }

    private JMenuBar criarMenu() {
        JMenu conta = new JMenu("Conta");
        JMenuItem editar = new JMenuItem("Editar meus dados");
        JMenuItem remover = new JMenuItem("Remover minha conta");
        JMenuItem sair = new JMenuItem("Sair");
        editar.addActionListener(e -> {
            if (FormularioConta.abrir(this, servico, usuario) != null) {
                atualizarTudo();
            }
        });
        remover.addActionListener(e -> {
            if (Ui.confirmar(this, "Remover definitivamente a sua conta? Esta ação não pode ser desfeita.")
                    && Ui.tentar(this, () -> servico.removerConta(usuario))) {
                Ui.info(this, "Conta removida.");
                voltarAoLogin();
            }
        });
        sair.addActionListener(e -> voltarAoLogin());
        conta.add(editar);
        conta.add(remover);
        conta.addSeparator();
        conta.add(sair);
        JMenuBar barra = new JMenuBar();
        barra.add(conta);
        return barra;
    }

    private void voltarAoLogin() {
        dispose();
        new JanelaLogin(servico).setVisible(true);
    }
}
