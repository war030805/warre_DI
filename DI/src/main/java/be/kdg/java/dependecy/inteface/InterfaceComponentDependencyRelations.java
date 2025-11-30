package be.kdg.java.dependecy.inteface;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.dependecy.ComponentMaker;
import be.kdg.java.scope.Scopes;

public record InterfaceComponentDependencyRelations(
        ComponentMaker parent,
        AutoWarredClassInfo interfaceClassInfo) implements ComponentMaker {

    @Override
    public Object makeObject() {
        return parent.makeObject();
    }

    @Override
    public String getName() {
        return interfaceClassInfo.name();
    }

    @Override
    public Class<?> loadClass() {
        return interfaceClassInfo.loadClass();
    }

    @Override
    public AutoWarredClassInfo getClassInfo() {
        return interfaceClassInfo;
    }
}
