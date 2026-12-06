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

import br.ufjf.rufood.exceptions.RUFoodException;
import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.CupomFixo;
import br.ufjf.rufood.model.CupomPercentual;
import br.ufjf.rufood.model.Endereco;
import br.ufjf.rufood.model.ItemCardapio;
import br.ufjf.rufood.model.Motoboy;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Restaurante;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gera a base de demonstração: usuários dos três perfis, restaurantes com cardápio e
 * cupons e pedidos em todas as situações. Tudo é criado pelos mesmos métodos do
 * serviço usados pela interface, portanto respeita as regras de negócio.
 * Senha de todos os usuários de exemplo: 1234.
 */
public final class DadosIniciais {
    private DadosIniciais() {
    }