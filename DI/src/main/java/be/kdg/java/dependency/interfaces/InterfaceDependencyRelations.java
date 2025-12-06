package be.kdg.java.dependency.interfaces;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.dependency.ComponentMaker;

public record InterfaceDependencyRelations(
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
