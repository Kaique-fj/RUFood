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

package br.ufjf.rufood.interfaces;

import java.util.List;
import br.ufjf.rufood.model.Avaliacao;

/**
 * Contrato de quem pode ser avaliado com 1 a 5 estrelas (Restaurante e Motoboy).
 * Os métodos {@code default} calculam a média a partir da lista de avaliações,
 * evitando duplicar o cálculo nas classes implementadoras.
 */
public interface Avaliavel {

    List<Avaliacao> getAvaliacoes();

    void adicionarAvaliacao(Avaliacao avaliacao);

    /** Média das notas; 0 quando ainda não há avaliações. */
    default double getMedia() {
        List<Avaliacao> lista = getAvaliacoes();
        if (lista.isEmpty()) {
            return 0;
        }
        double soma = 0;
        for (Avaliacao a : lista) {
            soma += a.getNota();
        }
        return soma / lista.size();
    }

    /** Texto exibido junto ao nome, ex.: "4,5 ★ (2)". */
    default String getMediaFormatada() {
        if (getAvaliacoes().isEmpty()) {
            return "sem avaliações";
        }
        return String.format("%.1f ★ (%d)", getMedia(), getAvaliacoes().size()).replace('.', ',');
    }
}
