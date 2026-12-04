// Autor: Ian - Matricula: 202665043A
package org.example.Validacao;

import org.example.Interfaces.validadorIdentificacao;

/**
 * Valida CPF (11 digitos) e CNPJ (14 digitos) pelos digitos verificadores.
 * Implementa a interface validadorIdentificacao (polimorfismo: quem usa a
 * interface nao precisa saber como a validacao e feita).
 */
public class ValidadorCpfCnpj implements validadorIdentificacao {

    // pesos usados no calculo dos digitos verificadores do CNPJ
    private static final int[] PESOS_CNPJ_1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_CNPJ_2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2}; // 13 pesos: inclui o 1o digito verificador

    /** Aceita com ou sem mascara (ex.: 123.456.789-09 ou 12345678909). */
    @Override
    public boolean validarIdentificador(String identificador) {
        if (identificador == null)
            return false;

        // so pontuacao comum de mascara e permitida; letras tornam invalido
        if (!identificador.matches("[0-9.\\-/]+"))
            return false;

        String digitos = identificador.replaceAll("[^0-9]", "");

        if (todosDigitosIguais(digitos))
            return false; // ex.: 111.111.111-11 passa na conta mas e invalido

        if (digitos.length() == 11)
            return cpfValido(digitos);
        if (digitos.length() == 14)
            return cnpjValido(digitos);
        return false;
    }

    public boolean ehCpf(String identificador) {
        return validarIdentificador(identificador)
                && identificador.replaceAll("[^0-9]", "").length() == 11;
    }

    public boolean ehCnpj(String identificador) {
        return validarIdentificador(identificador)
                && identificador.replaceAll("[^0-9]", "").length() == 14;
    }

    // ---------- CPF ----------
    private boolean cpfValido(String cpf) {
        int d1 = digitoCpf(cpf, 9);   // usa os 9 primeiros digitos
        int d2 = digitoCpf(cpf, 10);  // usa os 9 primeiros + d1
        return d1 == numero(cpf, 9) && d2 == numero(cpf, 10);
    }

    // pesos: de (n+1) ate 2, onde n e a quantidade de digitos considerados
    private int digitoCpf(String cpf, int quantidade) {
        int soma = 0;
        for (int i = 0; i < quantidade; i++)
            soma += numero(cpf, i) * (quantidade + 1 - i);
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    // ---------- CNPJ ----------
    private boolean cnpjValido(String cnpj) {
        int d1 = digitoCnpj(cnpj, PESOS_CNPJ_1);
        int d2 = digitoCnpj(cnpj, PESOS_CNPJ_2);
        return d1 == numero(cnpj, 12) && d2 == numero(cnpj, 13);
    }

    private int digitoCnpj(String cnpj, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++)
            soma += numero(cnpj, i) * pesos[i];
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    // ---------- auxiliares ----------
    private int numero(String s, int posicao) {
        return s.charAt(posicao) - '0';
    }

    private boolean todosDigitosIguais(String s) {
        for (int i = 1; i < s.length(); i++)
            if (s.charAt(i) != s.charAt(0))
                return false;
        return true;
    }
}
