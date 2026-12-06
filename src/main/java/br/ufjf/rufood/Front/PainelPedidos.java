package br.ufjf.rufood.Front;

import br.ufjf.rufood.exceptions.RUFoodException;
import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Usuario;
import br.ufjf.rufood.servico.RUFoodService;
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
    
}
