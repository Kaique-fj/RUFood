package org.example.Controller;

public enum StatusPedido {
        Aguardando_Aceite("Aguardando confirmação"),
        Em_Preparo("Pedido sendo preparado"),
        Em_Entrega("Pedido está indo até você"),
        Entregue("Pedido entregue"),
        Recusado("Pedido recusado"),
        Cancelado("Pedido cancelado");

        private final String descricao;

        StatusPedido(String descricao) {
            this.descricao = descricao;
        }

        public String getDescricao() {
            return descricao;
        }
}
