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

package br.ufjf.rufood.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import br.ufjf.rufood.exceptions.ValidacaoException;

/**
 * Validações de dados de entrada. Cada método retorna o valor já normalizado
 * (sem espaços sobrando, apenas dígitos no CPF/CNPJ) ou lança
 * {@link ValidacaoException} com uma mensagem clara para o usuário.
 */
public final class Validador {
    private Validador() {
    }

    /** Campo de texto obrigatório (não nulo e não vazio). */
    public static String obrigatorio(String campo, String valor) throws ValidacaoException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacaoException("O campo \"" + campo + "\" é obrigatório.");
        }
        return valor.trim();
    }

    /** Nomes devem ter mais de um caractere. */
    public static String nome(String campo, String valor) throws ValidacaoException {
        String v = obrigatorio(campo, valor);
        if (v.length() < 2) {
            throw new ValidacaoException("O campo \"" + campo + "\" deve ter mais de um caractere.");
        }
        return v;
    }

    public static String email(String valor) throws ValidacaoException {
        String v = obrigatorio("E-mail", valor);
        if (!v.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new ValidacaoException("E-mail inválido.");
        }
        return v.toLowerCase();
    }

    public static String senha(String valor) throws ValidacaoException {
        if (valor == null || valor.length() < 4) {
            throw new ValidacaoException("A senha deve ter pelo menos 4 caracteres.");
        }
        return valor;
    }

    /** Valida o CPF (dígitos verificadores) e devolve apenas os 11 dígitos. */
    public static String cpf(String valor) throws ValidacaoException {
        String d = apenasDigitos("CPF", valor);
        if (d.length() != 11 || d.chars().distinct().count() == 1) {
            throw new ValidacaoException("CPF inválido.");
        }
        int d1 = digitoCpf(d, 9);
        int d2 = digitoCpf(d, 10);
        if (d1 != d.charAt(9) - '0' || d2 != d.charAt(10) - '0') {
            throw new ValidacaoException("CPF inválido.");
        }
        return d;
    }

    /** Aceita somente dígitos e a pontuação usual (. - / e espaços); devolve só os dígitos. */
    private static String apenasDigitos(String campo, String valor) throws ValidacaoException {
        String v = obrigatorio(campo, valor);
        if (!v.matches("[0-9.\\-/\\s]+")) {
            throw new ValidacaoException(campo + " inválido: use apenas números.");
        }
        return v.replaceAll("\\D", "");
    }

    private static int digitoCpf(String d, int tamanho) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            soma += (d.charAt(i) - '0') * (tamanho + 1 - i);
        }
        int r = (soma * 10) % 11;
        return r == 10 ? 0 : r;
    }

    /** Valida o CNPJ (dígitos verificadores) e devolve apenas os 14 dígitos. */
    public static String cnpj(String valor) throws ValidacaoException {
        String d = apenasDigitos("CNPJ", valor);
        if (d.length() != 14 || d.chars().distinct().count() == 1) {
            throw new ValidacaoException("CNPJ inválido.");
        }
        int[] p1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] p2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        if (digitoCnpj(d, p1) != d.charAt(12) - '0' || digitoCnpj(d, p2) != d.charAt(13) - '0') {
            throw new ValidacaoException("CNPJ inválido.");
        }
        return d;
    }

    private static int digitoCnpj(String d, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (d.charAt(i) - '0') * pesos[i];
        }
        int r = soma % 11;
        return r < 2 ? 0 : 11 - r;
    }

    /** Valor monetário estritamente positivo, com 2 casas decimais. */
    public static BigDecimal positivo(String campo, BigDecimal valor) throws ValidacaoException {
        if (valor == null || valor.signum() <= 0) {
            throw new ValidacaoException("O campo \"" + campo + "\" deve ser maior que zero.");
        }
        return valor.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    public static BigDecimal naoNegativo(String campo, BigDecimal valor) throws ValidacaoException {
        if (valor == null || valor.signum() < 0) {
            throw new ValidacaoException("O campo \"" + campo + "\" não pode ser negativo.");
        }
        return valor.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    public static int inteiroPositivo(String campo, int valor) throws ValidacaoException {
        if (valor <= 0) {
            throw new ValidacaoException("O campo \"" + campo + "\" deve ser maior que zero.");
        }
        return valor;
    }

    public static int nota(int nota) throws ValidacaoException {
        if (nota < 1 || nota > 5) {
            throw new ValidacaoException("A avaliação deve ser de 1 a 5 estrelas.");
        }
        return nota;
    }

    /** Converte texto digitado em inteiro. */
    public static int lerInteiro(String campo, String texto) throws ValidacaoException {
        try {
            return Integer.parseInt(obrigatorio(campo, texto));
        } catch (NumberFormatException e) {
            throw new ValidacaoException("O campo \"" + campo + "\" deve ser um número inteiro.");
        }
    }

    /** Converte texto digitado (aceita vírgula) em valor decimal. */
    public static BigDecimal lerDecimal(String campo, String texto) throws ValidacaoException {
        try {
            return new BigDecimal(obrigatorio(campo, texto).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidacaoException("O campo \"" + campo + "\" deve ser um número (ex.: 12,50).");
        }
    }

    /** Converte "dd/MM/aaaa" em {@link LocalDate}. */
    public static LocalDate lerData(String campo, String texto) throws ValidacaoException {
        try {
            return LocalDate.parse(obrigatorio(campo, texto), Texto.DATA);
        } catch (DateTimeParseException e) {
            throw new ValidacaoException("O campo \"" + campo + "\" deve estar no formato dd/mm/aaaa.");
        }
    }
}
