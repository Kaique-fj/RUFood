package br.ufjf.rufood.Persistencia;

import br.ufjf.rufood.interfaces.Entidade;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

@link Map // Coleção //
@link Entidade 
@param <T> // Tipo de entidade guardada //
 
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

