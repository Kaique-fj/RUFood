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

package br.ufjf.rufood.model;

import br.ufjf.rufood.exceptions.SaldoInsuficienteException;
import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.util.Texto;
import br.ufjf.rufood.util.Validador;
import java.math.BigDecimal;

/** Usuário que compra a comida. Possui um saldo (crédito) usado como única forma de pagamento. */
public class Cliente extends Usuario {
    private static final long serialVersionUID = 1L;

    private BigDecimal saldo = BigDecimal.ZERO.setScale(2);

    public Cliente(String nome, String email, String senha, String cpf, Endereco endereco)
            throws ValidacaoException {
        super(nome, email, senha, Validador.cpf(cpf), endereco);
    }

    /** Recarga simulada de crédito (sem integração com meios de pagamento). */
    public void creditar(BigDecimal valor) throws ValidacaoException {
        saldo = saldo.add(Validador.positivo("Valor", valor));
    }

    /** Debita do saldo; se for insuficiente nada é alterado. */
    public void debitar(BigDecimal valor) throws SaldoInsuficienteException {
        if (saldo.compareTo(valor) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente: necessário " + Texto.moeda(valor)
                    + ", disponível " + Texto.moeda(saldo) + ".");
        }
        saldo = saldo.subtract(valor);
    }

    /** Devolução de valor (ex.: pedido recusado). Aceita zero. */
    public void estornar(BigDecimal valor) {
        saldo = saldo.add(valor);
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    @Override
    protected String validarDocumento(String documento) throws ValidacaoException {
        return Validador.cpf(documento);
    }

    @Override
    public String getPerfil() {
        return "Cliente";
    }

    @Override
    public String getRotuloDocumento() {
        return "CPF";
    }

    @Override
    public boolean participaDe(Pedido pedido) {
        return pedido.getClienteId() == getId();
    }

    /** Para o Cliente, aguardar ação é ter um pedido entregue ainda não avaliado. */
    @Override
    public boolean aguardaAcao(Pedido pedido) {
        return participaDe(pedido) && pedido.getSituacao() == SituacaoPedido.ENTREGUE && !pedido.isAvaliado();
    }
}

