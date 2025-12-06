package be.kdg.java.dependecy;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredMethodInfo;
import be.kdg.java.dependecy.exceptions.UnambiguousInjectionException;
import be.kdg.java.dependecy.lion.LionComponentDependencyRelations;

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
            throw new UnambiguousInjectionException("there are more than one maker for key " + key);
        }
        return list.stream()
                .toList()
                .getFirst();
    }

    public List<ComponentMaker> getAllValues() {
        return values().stream()
                .flatMap(Collection::stream)
                .toList();

    }

    public boolean containsByMethodAndConfiguration(AutoWarredMethodInfo methodInfo, AutoWarredClassInfo configurationInfo) {
        return getAllValues().stream()
                .filter(c -> c instanceof LionComponentDependencyRelations)
                .map(c -> (LionComponentDependencyRelations) c)
                .anyMatch(lc ->
                        lc.configuration().getClassInfo().equals(configurationInfo) && lc.methodInfo().equals(methodInfo));
    }
}
