package be.kdg.java.dependency;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredMethodInfo;
import be.kdg.java.dependency.exceptions.UnambiguousInjectionException;
import be.kdg.java.dependency.interfaces.InterfaceDependencyCreator;
import be.kdg.java.dependency.interfaces.InterfaceDependencyRelations;
import be.kdg.java.dependency.lion.LionDependencyRelations;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
                .filter(c -> c instanceof LionDependencyRelations)
                .map(c -> (LionDependencyRelations) c)
                .anyMatch(lc ->
                        lc.configuration().getClassInfo().equals(configurationInfo) && lc.methodInfo().equals(methodInfo));
    }

    public boolean containsByInterfaceAndClass(AutoWarredClassInfo interfaceClassInfo, AutoWarredClassInfo classInfo) {
        return getAllValues().stream()
                .filter(c -> c instanceof InterfaceDependencyRelations)
                .map(c -> (InterfaceDependencyRelations) c)
                .anyMatch(ic ->
                        ic.interfaceClassInfo().equals(interfaceClassInfo) && ic.parent().getClassInfo().equals(classInfo));
    }
}
