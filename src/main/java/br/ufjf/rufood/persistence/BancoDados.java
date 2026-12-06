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

package br.ufjf.rufood.persistence;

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
