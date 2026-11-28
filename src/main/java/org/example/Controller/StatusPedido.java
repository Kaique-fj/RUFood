package org.example.Controller;

public enum StatusPedido {
    Aguardando_Aceite("Agaradando comfirmacao"),
    Em_Preparo("Pedido sendo preparado"),
    Em_Entrega("Pedido esta indo ate voce"),
    Entregue("Pedido entregue"),
    Recusado("Pedido recusado");

    private final String descricao;

    StatusPedido(String descricao){
        this.descricao = descricao;
    }

    public String getDescricao(){
        return descricao;
    }
}
