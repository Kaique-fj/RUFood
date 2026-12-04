/*
 * RUFood - Trabalho Prático de Orientação a Objetos (DCC/UFJF)
 *
 * Autores (nome - matrícula):
 *   Rodrigo Mendonça Rizzo - 202665078A
 *   Ian Dolabela Mendonça - 202665237A
 *   Kaique Silveira da Silva - 202665043A
 *   Gabriel Paixão Troccoli - 202565143AB
 *   Arthur Von-Held - 202565006AB
 *   Guilherme Chicarelli Rodrigues - 202565037AB
 */
package br.ufjf.rufood.modelo;

import br.ufjf.rufood.contrato.Entidade;
import br.ufjf.rufood.excecao.ValidacaoException;
import br.ufjf.rufood.util.SenhaSegura;
import br.ufjf.rufood.util.Validador;
import java.io.Serializable;

/**
 * Classe abstrata que reúne o que é comum aos três perfis do sistema
 * (Cliente, Restaurante e Motoboy). O que varia entre os perfis — validação do
 * documento, quais pedidos lhe pertencem e quais aguardam ação sua — é declarado
 * como método abstrato e resolvido por polimorfismo nas subclasses.
 */
public abstract class Usuario implements Entidade, Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String nome;
    private String email;
    private byte[] sal;
    private byte[] hashSenha;
    private String documento;
    private Endereco endereco;

    /**
     * @param documentoValidado CPF/CNPJ já validado pela subclasse
     */
    protected Usuario(String nome, String email, String senha, String documentoValidado, Endereco endereco)
            throws ValidacaoException {
        this.nome = Validador.nome("Nome", nome);
        this.email = Validador.email(email);
        this.sal = SenhaSegura.novoSal();
        this.hashSenha = SenhaSegura.hash(Validador.senha(senha), sal);
        this.documento = documentoValidado;
        if (endereco == null) {
            throw new ValidacaoException("O endereço é obrigatório.");
        }
        this.endereco = endereco;
    }

    /**
     * Edita os dados da conta. Valida tudo antes de alterar (nada muda se houver erro).
     * O documento é validado pela regra específica de cada perfil (CPF ou CNPJ).
     * Senha em branco (ou nula) significa "manter a senha atual".
     */
    public final void editar(String nome, String email, String senha, String documento, Endereco endereco)
            throws ValidacaoException {
        String n = Validador.nome("Nome", nome);
        String e = Validador.email(email);
        boolean trocaSenha = senha != null && !senha.isEmpty();
        byte[] novoSal = trocaSenha ? SenhaSegura.novoSal() : null;
        byte[] novoHash = trocaSenha ? SenhaSegura.hash(Validador.senha(senha), novoSal) : null;
        String d = validarDocumento(documento);
        if (endereco == null) {
            throw new ValidacaoException("O endereço é obrigatório.");
        }
        this.nome = n;
        this.email = e;
        if (trocaSenha) {
            this.sal = novoSal;
            this.hashSenha = novoHash;
        }
        this.documento = d;
        this.endereco = endereco;
    }

    /** Valida o documento conforme o perfil (CPF para Cliente/Motoboy, CNPJ para Restaurante). */
    protected abstract String validarDocumento(String documento) throws ValidacaoException;

    /** Nome do perfil, ex.: "Cliente". */
    public abstract String getPerfil();

    /** Rótulo do documento, ex.: "CPF". */
    public abstract String getRotuloDocumento();

    /** O pedido pertence à lista de pedidos deste usuário? */
    public abstract boolean participaDe(Pedido pedido);

    /** O pedido está esperando uma ação deste usuário? */
    public abstract boolean aguardaAcao(Pedido pedido);

    /** Nome mostrado nas telas; Restaurante e Motoboy acrescentam a média de avaliações. */
    public String getNomeExibicao() {
        return nome;
    }

    public boolean autentica(String email, String senha) {
        return this.email.equalsIgnoreCase(email == null ? "" : email.trim())
                && SenhaSegura.confere(senha, sal, hashSenha);
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getDocumento() {
        return documento;
    }

    public Endereco getEndereco() {
        return endereco;
    }
}
