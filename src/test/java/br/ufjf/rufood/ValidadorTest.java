/*
 * RUFood - Trabalho Prático de Orientação a Objetos (DCC/UFJF)
 *
 * Autores (nome - matrícula):
 *   Arthur Von-Held - 202565006AB
 *   Gabriel Paixão Troccoli - 202565143AB
 *   Guilherme Chicarelli Rodrigues - 202565037AB
 *   Ian Dolabela Mendonça - 202665237A
 *   Kaique Silveira da Silva - 202665043A
 *   Rodrigo Mendonça Rizzo - 202665078A
 */

package br.ufjf.rufood;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.util.Validador;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Testes das validações de entrada (CPF, CNPJ, nome, valores etc.). */
public class ValidadorTest {

    @Test
    public void aceitaCpfsValidosComOuSemPontuacao() throws Exception {
        assertEquals("52998224725", Validador.cpf("529.982.247-25"));
        assertEquals("52998224725", Validador.cpf("52998224725"));
        assertEquals("11144477735", Validador.cpf("111.444.777-35"));
        assertEquals("12345678062", Validador.cpf("123.456.780-62"));
    }

    @Test
    public void recusaCpfsInvalidos() {
        String[] invalidos = {"111.111.111-11", "000.000.000-00", "123.456.789-00", "529.982.247-26",
            "529.982.247-2", "5299822472555", "529.982.247-2a", "abc", "", "   "};
        for (String cpf : invalidos) {
            assertThrows(ValidacaoException.class, () -> Validador.cpf(cpf), "CPF deveria ser inválido: " + cpf);
        }
    }

    @Test
    public void cpfComDigitoVerificadorAlteradoEInvalido() throws Exception {
        String valido = "52998224725";
        for (int pos = 9; pos <= 10; pos++) {
            for (char c = '0'; c <= '9'; c++) {
                if (c == valido.charAt(pos)) {
                    continue;
                }
                String alterado = valido.substring(0, pos) + c + valido.substring(pos + 1);
                assertThrows(ValidacaoException.class, () -> Validador.cpf(alterado));
            }
        }
    }

    @Test
    public void aceitaCnpjsValidos() throws Exception {
        assertEquals("11222333000181", Validador.cnpj("11.222.333/0001-81"));
        assertEquals("11222333000181", Validador.cnpj("11222333000181"));
        assertEquals("22333444000181", Validador.cnpj("22.333.444/0001-81"));
        assertEquals("33444555000181", Validador.cnpj("33.444.555/0001-81"));
    }

    @Test
    public void recusaCnpjsInvalidos() {
        String[] invalidos = {"11.222.333/0001-82", "11.222.333/0001-91", "00.000.000/0000-00",
            "11.222.333/0001-8", "11.222.333/0001-8a", "112223330001811", "", "xx"};
        for (String cnpj : invalidos) {
            assertThrows(ValidacaoException.class, () -> Validador.cnpj(cnpj), "CNPJ deveria ser inválido: " + cnpj);
        }
    }

    @Test
    public void cnpjComDigitoVerificadorAlteradoEInvalido() {
        String valido = "11222333000181";
        for (int pos = 12; pos <= 13; pos++) {
            for (char c = '0'; c <= '9'; c++) {
                if (c == valido.charAt(pos)) {
                    continue;
                }
                String alterado = valido.substring(0, pos) + c + valido.substring(pos + 1);
                assertThrows(ValidacaoException.class, () -> Validador.cnpj(alterado));
            }
        }
    }

    @Test
    public void nomeDeveTerMaisDeUmCaractere() throws Exception {
        assertEquals("Ana", Validador.nome("Nome", "  Ana "));
        assertThrows(ValidacaoException.class, () -> Validador.nome("Nome", "A"));
        assertThrows(ValidacaoException.class, () -> Validador.nome("Nome", " "));
        assertThrows(ValidacaoException.class, () -> Validador.nome("Nome", null));
    }

    @Test
    public void precosEQuantidadesDevemSerPositivos() throws Exception {
        assertEquals(new BigDecimal("10.50"), Validador.positivo("Preço", new BigDecimal("10.5")));
        assertThrows(ValidacaoException.class, () -> Validador.positivo("Preço", BigDecimal.ZERO));
        assertThrows(ValidacaoException.class, () -> Validador.positivo("Preço", new BigDecimal("-1")));
        assertThrows(ValidacaoException.class, () -> Validador.positivo("Preço", null));
        assertEquals(3, Validador.inteiroPositivo("Quantidade", 3));
        assertThrows(ValidacaoException.class, () -> Validador.inteiroPositivo("Quantidade", 0));
        assertThrows(ValidacaoException.class, () -> Validador.inteiroPositivo("Quantidade", -2));
    }

    @Test
    public void camposObrigatoriosNaoPodemFicarVazios() {
        assertThrows(ValidacaoException.class, () -> Validador.obrigatorio("Descrição", ""));
        assertThrows(ValidacaoException.class, () -> Validador.obrigatorio("Descrição", "   "));
        assertThrows(ValidacaoException.class, () -> Validador.obrigatorio("Descrição", null));
    }

    @Test
    public void emailSenhaENota() throws Exception {
        assertEquals("a@b.com", Validador.email(" A@B.com "));
        assertThrows(ValidacaoException.class, () -> Validador.email("sem-arroba"));
        assertThrows(ValidacaoException.class, () -> Validador.senha("123"));
        assertEquals(1, Validador.nota(1));
        assertEquals(5, Validador.nota(5));
        assertThrows(ValidacaoException.class, () -> Validador.nota(0));
        assertThrows(ValidacaoException.class, () -> Validador.nota(6));
    }

    @Test
    public void convertePrecoComVirgulaEData() throws Exception {
        assertEquals(new BigDecimal("12.50"), Validador.lerDecimal("Preço", "12,50"));
        assertThrows(ValidacaoException.class, () -> Validador.lerDecimal("Preço", "doze"));
        assertEquals(2026, Validador.lerData("Data", "31/12/2026").getYear());
        assertThrows(ValidacaoException.class, () -> Validador.lerData("Data", "2026-12-31"));
    }
}
