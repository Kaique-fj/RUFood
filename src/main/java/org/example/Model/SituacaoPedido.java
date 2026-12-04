package org.example.Model;

public enum SituacaoPedido {
    AGUARDANDO_ACEITE("Aguardando aceite"),
    EM_PREPARO("Em preparo"),
    EM_ENTREGA("Em entrega"),
    ENTREGUE("Entregue"),
    RECUSADO("Recusado");

    private final String rotulo;

    SituacaoPedido(String rotulo){
        this.rotulo = rotulo;
    }
    
    public boolean podeIrPara(SituacaoPedido destino){
         
        if (this == destino) {
            return false;
        }

      
        if (this == ENTREGUE || this == RECUSADO) {
            return false;
        }

       
        if (this == AGUARDANDO_ACEITE) {
            return destino == EM_PREPARO || destino == RECUSADO;
        }

        if (this == EM_PREPARO) {
            return destino == EM_ENTREGA;
        }

        if (this == EM_ENTREGA) {
            return destino == ENTREGUE;
        }


        return false;
    }

    public boolean emAndamento(){
        return this != ENTREGUE && this != RECUSADO;
    }

    @Override
    public String toString() {
        return rotulo;
    }

    } 


