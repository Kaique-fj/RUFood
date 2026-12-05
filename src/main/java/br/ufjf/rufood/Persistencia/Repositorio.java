package br.ufjf.rufood.Persistencia;

import br.ufjf.rufood.interfaces.Entidade;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Repositório genérico em memória (coleção {@link Map}) para qualquer {@link Entidade}.
 * @param <T> tipo da entidade guardada
 */
 
public class Repositorio<T extends Entidade> implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<Integer, T> dados = new LinkedHashMap<>();
    private int proximoId = 1;

    
    public T salvar(T entidade) {
        if (entidade.getId() == 0) {
            entidade.setId(proximoId++);
        }
        dados.put(entidade.getId(), entidade);
        return entidade;
    }

public void remover(int id) {
        dados.remove(id);
    }

    public Optional<T> buscar(int id) {
        return Optional.ofNullable(dados.get(id));
    }

    public List<T> listar() {
        return new ArrayList<>(dados.values());
    }

    public List<T> filtrar(Predicate<T> criterio) {
        List<T> resultado = new ArrayList<>();
        for (T t : dados.values()) {
            if (criterio.test(t)) {
                resultado.add(t);
            }
        }
        return resultado;
    }
}