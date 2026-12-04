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

import org.example.Interfaces.validadorSenha;
import org.example.Validacao.ValidadorCpfCnpj;

public abstract class Usuario implements validadorSenha{
    // attributes
    private String nome;
    private String email;
    private String identificacao; // CPF OU CNPJ
    private String senha;
    private final ValidadorCpfCnpj validadorId;

    // methods
    public Usuario(String nome, String email, String id, String senha, ValidadorCpfCnpj validadorId) {
        exibirTexto(nome, "Nome invalido.");
        exibirTexto(email, "Email invalido.");
        exibirTexto(id, "Identificacao invalida.");
        if(!senhaValida(senha))
            throw new IllegalArgumentException("Senha Invalida.");
        if(validadorId != null && validadorId.validarIdentificador(id))
            throw new IllegalArgumentException("Identificador invalido.");

        this.validadorId = validadorId;
        this.nome = nome.trim();
        this.email = email.trim().toLowerCase();
        this.identificacao = id.trim();
        this.senha = senha;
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

    public ValidadorCpfCnpj getValidadorId() {return validadorId;}

    @Override
    public boolean senhaValida(String senha) {
        return senha!= null && !senha.isBlank() && senha.length() >= 4;
    }

    @Override
    public boolean senhaCorreta(String senha) {
        return senha != null && this.senha.equals(senha);
    }

    public void setNome(String nome) {
        exibirTexto(nome, "Nome invalido.");
        this.nome = nome.trim();
    }

    public void setSenha(String senha) {
        if(!senhaValida(senha))
            throw new IllegalArgumentException("Senha invalida.");
        this.senha = senha;
    }

    public void setEmail(String email) {
        exibirTexto(email, "Email invalido.");
        this.email = email.trim().toLowerCase();
    }

    private static void exibirTexto(String valor, String msg) {
        if (valor == null || valor.isBlank())
            throw new IllegalArgumentException(msg);
    }
}
