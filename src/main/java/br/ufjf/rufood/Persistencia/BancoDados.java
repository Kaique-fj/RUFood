package br.ufjf.rufood.persistencia;

import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Usuario;
import java.io.Serializable;

/**
  {@link Usuario}/{@link Pedido}
 */
public class BancoDados implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Repositorio<Usuario> usuarios = new Repositorio<>();
    private final Repositorio<Pedido> pedidos = new Repositorio<>();

    public Repositorio<Usuario> getUsuarios() {
        return usuarios;
    }

    public Repositorio<Pedido> getPedidos() {
        return pedidos;
    }
}
