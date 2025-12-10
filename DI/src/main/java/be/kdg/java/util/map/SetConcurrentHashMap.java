package be.kdg.java.util.map;

import java.security.InvalidParameterException;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class SetConcurrentHashMap<K,V> extends ConcurrentHashMap<K, Set<V>> {

    public Set<V> putOne(K key, V v) {
        var list= this.get(key);
        if (list == null) {
            list= new HashSet<>();
        }
        list.add(v);
        this.put(key, list);
        return list;
    }

    public List<V> getAllValues() {
        return values().stream()
                .flatMap(Collection::stream)
                .toList();
    }

    public V getOne(K key) {
        var list= this.get(key);
        if (list == null || list.isEmpty()) {
            return null;
        }
        if (list.size() > 1) {
            throw new InvalidParameterException("there are more than one for key " + key);
        }
        return list.stream()
                .toList()
                .getFirst();
    }
}
