package be.kdg.java.dependency;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredMethodInfo;
import be.kdg.java.dependency.exceptions.UnambiguousInjectionException;
import be.kdg.java.dependency.interfaces.InterfaceDependencyRelations;
import be.kdg.java.dependency.lion.LionDependencyRelations;
import be.kdg.java.util.map.SetConcurrentHashMap;

import java.security.InvalidParameterException;
import java.util.Set;

public class DependencyStorage extends SetConcurrentHashMap<String, ComponentMaker> {

    public Set<ComponentMaker> put(String key, ComponentMaker componentMaker) {
        return this.putOne(key,componentMaker);
    }

    @Override
    public ComponentMaker getOne(String key) {
        try {
            return super.getOne(key);
        } catch (InvalidParameterException e) {
            throw new UnambiguousInjectionException(e.getMessage());
        }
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
