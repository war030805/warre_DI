package be.kdg.java.dependecy;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DependencyStorage extends ConcurrentHashMap<String, Set<ComponentMaker>> {

    public Set<ComponentMaker> put(String key, ComponentMaker componentMaker) {
        var list= this.get(key);
        if (list == null) {
            list= new HashSet<>();
        }
        list.add(componentMaker);
        this.put(key, list);
        return list;
    }

    public ComponentMaker getOne(String key) {
        var list= this.get(key);
        if (list == null || list.isEmpty()) {
            return null;
        }
        if (list.size() > 1) {
            throw new IllegalStateException();
        }
        return list.stream()
                .toList()
                .getFirst();
    }

    public Iterable<ComponentMaker> getAllValues() {
        return values().stream()
                .flatMap(Collection::stream)
                .toList();

    }
}
