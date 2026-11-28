package org.example.Model;

public class Restaurante extends UsuarioComEndereco{
    // attributes
    private String tipoComida;
    private boolean aberto;

    // methods
    public Restaurante(String nome, String email, String id, String senha, String tipoComida) {
        super(nome, email, id, senha);
        this.aberto = false;
        setTipoComida(tipoComida);
    }

    public void setTipoComida(String tipoComida) {
        exibirTexto(tipoComida);
        this.tipoComida = tipoComida.trim();
    }

    public String getTipoComida() {
        return tipoComida;
    }

    public boolean estaAberto() {
        return aberto;
    }

    public void abrir() {
        this.aberto = true;
    }

    public void fechar() {
        this.aberto = false;
    }

    private static void exibirTexto(String txt) {
        if (txt == null || txt.isBlank())
            throw new IllegalArgumentException("Tipo de comida invalida.");
    }
}
