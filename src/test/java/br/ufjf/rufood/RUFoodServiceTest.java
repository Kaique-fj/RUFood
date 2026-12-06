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
package br.ufjf.rufood;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.ufjf.rufood.excecao.AutenticacaoException;
import br.ufjf.rufood.excecao.CodigoEntregaInvalidoException;
import br.ufjf.rufood.excecao.RegraNegocioException;
import br.ufjf.rufood.excecao.SaldoInsuficienteException;
import br.ufjf.rufood.excecao.TransicaoInvalidaException;
import br.ufjf.rufood.excecao.ValidacaoException;
import br.ufjf.rufood.modelo.Cliente;
import br.ufjf.rufood.modelo.Endereco;
import br.ufjf.rufood.modelo.ItemCardapio;
import br.ufjf.rufood.modelo.Motoboy;
import br.ufjf.rufood.modelo.Pedido;
import br.ufjf.rufood.modelo.Restaurante;
import br.ufjf.rufood.modelo.SituacaoPedido;
import br.ufjf.rufood.servico.DadosIniciais;
import br.ufjf.rufood.servico.RUFoodService;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
public class RUFoodServiceTest {
    
}
