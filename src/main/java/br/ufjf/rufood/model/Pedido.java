package br.ufjf.rufood.model;

import br.ufjf.rufood.interfaces.Entidade;
import br.ufjf.rufood.exceptions.CodigoEntregaInvalidoException;
import br.ufjf.rufood.exceptions.TransicaoInvalidaException;
import br.ufjf.rufood.util.Texto;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pedido feito por um Cliente a um Restaurante.
 * As mudanças de situação só ocorrem pelos métodos {@link #aceitar()},
 * {@link #recusar()}, {@link #iniciarEntrega()} e {@link #concluir(String)}.
 */


public class Pedido implements Entidade, Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private final int clienteId;
    private final String clienteNome;
    private final int restauranteId;
    private final String restauranteNome;
    private Integer motoboyId;
    private String motoboyNome;
    private final List<ItemPedido> itens;
    private final BigDecimal subtotal;
    private final BigDecimal desconto;
    private final BigDecimal frete;
    private final String codigoCupom;
    private final int distanciaKm;
    private final Endereco enderecoRetirada;
    private final Endereco enderecoEntrega;
    private final String codigoEntrega;
    private final LocalDateTime criadoEm;
    private LocalDateTime entregueEm;
    private SituacaoPedido situacao = SituacaoPedido.AGUARDANDO_ACEITE;
    private boolean avaliado;
    private BigDecimal gorjeta = BigDecimal.ZERO;
    private int notaRestaurante;
    private int notaMotoboy;
}
