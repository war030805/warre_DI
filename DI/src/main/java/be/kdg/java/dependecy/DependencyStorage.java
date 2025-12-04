package be.kdg.java.dependecy;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class DependencyStorage extends ConcurrentHashMap<String, List<ComponentMaker>> {

    public List<ComponentMaker> put(String key, ComponentMaker componentMaker) {
        var list= this.get(key);
        if (list == null) {
            list= new ArrayList<>();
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
        return list.getFirst();
    }

    public Iterable<ComponentMaker> getAllValues() {
        return values().stream()
                .flatMap(Collection::stream)
                .toList();

    }
}
