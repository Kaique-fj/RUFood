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

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Proteção de senhas: o sistema nunca guarda a senha digitada, apenas um hash PBKDF2
 * (HMAC-SHA256) com sal aleatório. Para conferir um login, calcula-se o hash da senha
 * informada com o mesmo sal e compara-se com o guardado.
 */
public final class SenhaSegura {
    private static final int ITERACOES = 65536;
    private static final int BITS = 256;
    private static final int BYTES_SAL = 16;

    private SenhaSegura() {
    }

    /** Gera um sal aleatório. */
    public static byte[] novoSal() {
        byte[] sal = new byte[BYTES_SAL];
        new SecureRandom().nextBytes(sal);
        return sal;
    }

    /** Calcula o hash PBKDF2 da senha com o sal informado. */
    public static byte[] hash(String senha, byte[] sal) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), sal, ITERACOES, BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Algoritmo de hash indisponível", e);
        }
    }

    /** Confere a senha digitada contra o hash guardado (comparação em tempo constante). */
    public static boolean confere(String senha, byte[] sal, byte[] hashGuardado) {
        return senha != null && MessageDigest.isEqual(hash(senha, sal), hashGuardado);
    }
}
