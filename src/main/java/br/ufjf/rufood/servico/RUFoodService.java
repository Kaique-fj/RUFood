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
package br.ufjf.rufood.servico;

import br.ufjf.rufood.contrato.CalculadoraFrete;
import br.ufjf.rufood.excecao.AutenticacaoException;
import br.ufjf.rufood.excecao.CodigoEntregaInvalidoException;
import br.ufjf.rufood.excecao.PersistenciaException;
import br.ufjf.rufood.excecao.RegraNegocioException;
import br.ufjf.rufood.excecao.SaldoInsuficienteException;
import br.ufjf.rufood.excecao.TransicaoInvalidaException;
import br.ufjf.rufood.excecao.ValidacaoException;
import br.ufjf.rufood.modelo.Avaliacao;
import br.ufjf.rufood.modelo.Cliente;
import br.ufjf.rufood.modelo.Cupom;
import br.ufjf.rufood.modelo.FreteSimples;
import br.ufjf.rufood.modelo.ItemCardapio;
import br.ufjf.rufood.modelo.ItemPedido;
import br.ufjf.rufood.modelo.Motoboy;
import br.ufjf.rufood.modelo.Orcamento;
import br.ufjf.rufood.modelo.Pedido;
import br.ufjf.rufood.modelo.Restaurante;
import br.ufjf.rufood.modelo.SituacaoPedido;
import br.ufjf.rufood.modelo.Usuario;
import br.ufjf.rufood.persistencia.ArmazenamentoArquivo;
import br.ufjf.rufood.persistencia.BancoDados;
import br.ufjf.rufood.util.Texto;
import br.ufjf.rufood.util.Validador;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Fachada com todas as regras de negócio que envolvem mais de uma entidade
 * (autenticação, pedidos, pagamento, entregas, extrato). A interface gráfica só
 * conversa com esta classe; ela aplica as regras e persiste os dados em arquivo
 * após cada operação que altera o estado.
 */
public class RUFoodService {
    private final Path arquivo;
    private final BancoDados banco;
    private final CalculadoraFrete calculadoraFrete = new FreteSimples();
    private final SecureRandom aleatorio = new SecureRandom();